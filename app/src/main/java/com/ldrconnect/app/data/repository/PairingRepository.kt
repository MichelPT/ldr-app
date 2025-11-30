package com.ldrconnect.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ldrconnect.app.domain.model.Couple
import com.ldrconnect.app.domain.model.PairingCode
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class PairingRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    suspend fun generatePairingCode(): Result<String> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Get current user data
            val userDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(currentUser.uid)
                .get()
                .await()
            
            val userName = userDoc.getString("name") ?: "Unknown"
            
            // Generate unique 6-digit code
            var code: String
            var isUnique = false
            
            do {
                code = Random.nextInt(100000, 999999).toString()
                val existingCode = firestore.collection(Constants.PAIRING_CODES_COLLECTION)
                    .document(code)
                    .get()
                    .await()
                
                isUnique = !existingCode.exists()
            } while (!isUnique)
            
            val pairingCode = PairingCode(
                code = code,
                userId = currentUser.uid,
                userName = userName,
                createdAt = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(Constants.PAIRING_CODE_EXPIRY_HOURS)
            )
            
            firestore.collection(Constants.PAIRING_CODES_COLLECTION)
                .document(code)
                .set(pairingCode)
                .await()
            
            Result.Success(code)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun pairWithCode(code: String): Result<String> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Check if code exists
            val codeDoc = firestore.collection(Constants.PAIRING_CODES_COLLECTION)
                .document(code)
                .get()
                .await()
            
            if (!codeDoc.exists()) {
                throw Exception("Invalid pairing code")
            }
            
            val pairingCode = codeDoc.toObject(PairingCode::class.java)
                ?: throw Exception("Invalid pairing code")
            
            // Check if code is expired
            if (System.currentTimeMillis() > pairingCode.expiresAt) {
                // Delete expired code
                firestore.collection(Constants.PAIRING_CODES_COLLECTION)
                    .document(code)
                    .delete()
                    .await()
                throw Exception("Pairing code has expired")
            }
            
            // Check if trying to pair with self
            if (pairingCode.userId == currentUser.uid) {
                throw Exception("Cannot pair with yourself")
            }
            
            // Check if user is already paired
            val currentUserDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(currentUser.uid)
                .get()
                .await()
            
            val existingPairId = currentUserDoc.getString("pairedWith")
            if (existingPairId != null) {
                throw Exception("You are already paired with someone")
            }
            
            // Check if the code creator is already paired
            val codeCreatorDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(pairingCode.userId)
                .get()
                .await()
            
            val codeCreatorPairId = codeCreatorDoc.getString("pairedWith")
            if (codeCreatorPairId != null) {
                throw Exception("This code has already been used")
            }
            
            // Create couple document
            val coupleId = firestore.collection(Constants.COUPLES_COLLECTION).document().id
            
            val couple = Couple(
                id = coupleId,
                userA = pairingCode.userId,
                userB = currentUser.uid,
                createdAt = System.currentTimeMillis()
            )
            
            // Perform atomic operation
            firestore.runBatch { batch ->
                // Create couple document
                batch.set(
                    firestore.collection(Constants.COUPLES_COLLECTION).document(coupleId),
                    couple
                )
                
                // Update both users
                batch.update(
                    firestore.collection(Constants.USERS_COLLECTION).document(pairingCode.userId),
                    "pairedWith",
                    coupleId
                )
                batch.update(
                    firestore.collection(Constants.USERS_COLLECTION).document(currentUser.uid),
                    "pairedWith",
                    coupleId
                )
                
                // Delete pairing code
                batch.delete(
                    firestore.collection(Constants.PAIRING_CODES_COLLECTION).document(code)
                )
            }.await()
            
            Result.Success(coupleId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun getCurrentPairId(): String? {
        return try {
            val currentUser = auth.currentUser ?: return null
            
            val userDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(currentUser.uid)
                .get()
                .await()
            
            userDoc.getString("pairedWith")
        } catch (e: Exception) {
            null
        }
    }
}
