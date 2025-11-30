package com.ldrconnect.app.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.ldrconnect.app.domain.model.AffectionMessage
import com.ldrconnect.app.domain.model.Message
import com.ldrconnect.app.domain.model.MessageType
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
class ChatRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth
) {
    
    fun getMessages(pairId: String): Flow<List<Message>> = callbackFlow {
        val listenerRegistration = firestore
            .collection(Constants.COUPLES_COLLECTION)
            .document(pairId)
            .collection(Constants.MESSAGES_SUBCOLLECTION)
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Message::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                trySend(messages)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
    
    suspend fun sendTextMessage(pairId: String, text: String): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            val message = Message(
                senderId = currentUser.uid,
                text = text,
                timestamp = System.currentTimeMillis(),
                type = MessageType.TEXT
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.MESSAGES_SUBCOLLECTION)
                .add(message)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun sendImageMessage(pairId: String, imageUri: Uri): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Upload image to Storage
            val imageRef = storage.reference
                .child("${Constants.CHAT_IMAGES_PATH}/$pairId/${UUID.randomUUID()}.jpg")
            
            imageRef.putFile(imageUri).await()
            val imageUrl = imageRef.downloadUrl.await().toString()
            
            val message = Message(
                senderId = currentUser.uid,
                text = "",
                imageUrl = imageUrl,
                timestamp = System.currentTimeMillis(),
                type = MessageType.IMAGE
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.MESSAGES_SUBCOLLECTION)
                .add(message)
                .await()
            
            // Update latestPhoto in couple document
            updateLatestPhoto(pairId, imageUrl)
            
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
            // Log error but don't fail the message send
            e.printStackTrace()
        }
    }
    
    suspend fun sendAffectionMessage(pairId: String, affection: AffectionMessage): Result<Unit> {
        return try {
            val message = Message(
                senderId = affection.senderId,
                text = affection.type.name,
                timestamp = affection.timestamp,
                type = MessageType.AFFECTION
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.MESSAGES_SUBCOLLECTION)
                .add(message)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
