package com.ldrconnect.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.ldrconnect.app.domain.model.User
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    
    suspend fun getUser(uid: String): Result<User> {
        return try {
            val document = firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .get()
                .await()
            
            val user = document.toObject(User::class.java) 
                ?: throw Exception("User not found")
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun updateUser(user: User): Result<Unit> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(user.uid)
                .set(user)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun updatePairedWith(uid: String, pairId: String?): Result<Unit> {
        return try {
            firestore.collection(Constants.USERS_COLLECTION)
                .document(uid)
                .update("pairedWith", pairId)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun getPartner(currentUserId: String): Result<User?> {
        return try {
            // Get current user to find their pairedWith
            val currentUserDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(currentUserId)
                .get()
                .await()
            
            val currentUser = currentUserDoc.toObject(User::class.java)
            val pairId = currentUser?.pairedWith
            
            if (pairId == null) {
                return Result.Success(null)
            }
            
            // Get the couple document
            val coupleDoc = firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .get()
                .await()
            
            if (!coupleDoc.exists()) {
                return Result.Success(null)
            }
            
            val userA = coupleDoc.getString("userA")
            val userB = coupleDoc.getString("userB")
            
            val partnerId = if (userA == currentUserId) userB else userA
            
            if (partnerId == null) {
                return Result.Success(null)
            }
            
            val partnerDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(partnerId)
                .get()
                .await()
            
            val partner = partnerDoc.toObject(User::class.java)
            Result.Success(partner)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
