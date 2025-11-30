package com.ldrconnect.app.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.ldrconnect.app.domain.model.Moment
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MomentsRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) {
    
    fun getMoments(pairId: String): Flow<List<Moment>> = callbackFlow {
        val listenerRegistration = firestore
            .collection(Constants.COUPLES_COLLECTION)
            .document(pairId)
            .collection(Constants.MOMENTS_SUBCOLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val moments = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Moment::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                trySend(moments)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
    
    suspend fun uploadMoment(
        pairId: String,
        imageUri: Uri,
        caption: String
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Upload image to Storage
            val imageRef = storage.reference
                .child("${Constants.MOMENTS_IMAGES_PATH}/$pairId/${UUID.randomUUID()}.jpg")
            
            imageRef.putFile(imageUri).await()
            val imageUrl = imageRef.downloadUrl.await().toString()
            
            val moment = Moment(
                imageUrl = imageUrl,
                caption = caption,
                uploadedBy = currentUser.uid,
                timestamp = System.currentTimeMillis()
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.MOMENTS_SUBCOLLECTION)
                .add(moment)
                .await()
            
            // Update latestPhoto in couple document
            updateLatestPhoto(pairId, imageUrl)
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun deleteMoment(pairId: String, momentId: String, imageUrl: String): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Delete from Firestore
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.MOMENTS_SUBCOLLECTION)
                .document(momentId)
                .delete()
                .await()
            
            // Delete from Storage
            try {
                storage.getReferenceFromUrl(imageUrl).delete().await()
            } catch (e: Exception) {
                // Log but don't fail if storage deletion fails
                e.printStackTrace()
            }
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    private suspend fun updateLatestPhoto(pairId: String, imageUrl: String) {
        try {
            val currentUser = auth.currentUser ?: return
            
            val latestPhotoData = mapOf(
                "latestPhoto" to mapOf(
                    "url" to imageUrl,
                    "sender" to currentUser.uid,
                    "timestamp" to System.currentTimeMillis()
                )
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .update(latestPhotoData)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
