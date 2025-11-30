package com.ldrconnect.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ldrconnect.app.domain.model.Event
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.DateTimeUtils
import com.ldrconnect.app.utils.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    fun getEvents(pairId: String): Flow<List<Event>> = callbackFlow {
        val listenerRegistration = firestore
            .collection(Constants.COUPLES_COLLECTION)
            .document(pairId)
            .collection(Constants.EVENTS_SUBCOLLECTION)
            .orderBy("date", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val events = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Event::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                trySend(events)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
    
    suspend fun addEvent(
        pairId: String,
        title: String,
        date: Long,
        description: String
    ): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            val event = Event(
                title = title,
                date = date,
                timezone = DateTimeUtils.getSystemTimezone(),
                createdBy = currentUser.uid,
                description = description
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.EVENTS_SUBCOLLECTION)
                .add(event)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun deleteEvent(pairId: String, eventId: String): Result<Unit> {
        return try {
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.EVENTS_SUBCOLLECTION)
                .document(eventId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
