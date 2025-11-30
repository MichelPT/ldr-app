package com.ldrconnect.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.ldrconnect.app.domain.model.Task
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasksRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    fun getTasks(pairId: String): Flow<List<Task>> = callbackFlow {
        val listenerRegistration = firestore
            .collection(Constants.COUPLES_COLLECTION)
            .document(pairId)
            .collection(Constants.TASKS_SUBCOLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Task::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                
                trySend(tasks)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
    
    suspend fun addTask(pairId: String, text: String, assignedTo: String?): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            val task = Task(
                text = text,
                done = false,
                assignedTo = assignedTo,
                createdBy = currentUser.uid,
                createdAt = System.currentTimeMillis()
            )
            
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.TASKS_SUBCOLLECTION)
                .add(task)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun toggleTaskDone(pairId: String, taskId: String, done: Boolean): Result<Unit> {
        return try {
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.TASKS_SUBCOLLECTION)
                .document(taskId)
                .update("done", done)
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun deleteTask(pairId: String, taskId: String): Result<Unit> {
        return try {
            firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.TASKS_SUBCOLLECTION)
                .document(taskId)
                .delete()
                .await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
