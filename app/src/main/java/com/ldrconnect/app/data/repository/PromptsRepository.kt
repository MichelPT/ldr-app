package com.ldrconnect.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ldrconnect.app.domain.model.DailyPrompt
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
class PromptsRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    fun getTodayPrompt(pairId: String): Flow<DailyPrompt?> = callbackFlow {
        val today = DateTimeUtils.getTodayDateString()
        
        val listenerRegistration = firestore
            .collection(Constants.COUPLES_COLLECTION)
            .document(pairId)
            .collection(Constants.PROMPTS_SUBCOLLECTION)
            .document(today)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val prompt = snapshot?.toObject(DailyPrompt::class.java)?.copy(id = snapshot.id)
                trySend(prompt)
            }
        
        awaitClose { listenerRegistration.remove() }
    }
    
    suspend fun answerPrompt(pairId: String, answer: String): Result<Unit> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            val today = DateTimeUtils.getTodayDateString()
            
            val promptDoc = firestore
                .collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .collection(Constants.PROMPTS_SUBCOLLECTION)
                .document(today)
            
            val snapshot = promptDoc.get().await()
            
            if (!snapshot.exists()) {
                // Create prompt if doesn't exist
                val prompt = DailyPrompt(
                    id = today,
                    question = getQuestionForDate(today),
                    date = today
                )
                promptDoc.set(prompt).await()
            }
            
            // Get couple to determine if user is A or B
            val coupleDoc = firestore
                .collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .get()
                .await()
            
            val userA = coupleDoc.getString("userA")
            val isUserA = userA == currentUser.uid
            
            // Update answer
            val updates = if (isUserA) {
                mapOf(
                    "userAAnswer" to answer,
                    "userAAnsweredAt" to System.currentTimeMillis()
                )
            } else {
                mapOf(
                    "userBAnswer" to answer,
                    "userBAnsweredAt" to System.currentTimeMillis()
                )
            }
            
            promptDoc.update(updates).await()
            
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    private fun getQuestionForDate(date: String): String {
        // Simple question rotation based on date
        val questions = listOf(
            "What made you smile today?",
            "What's your favorite memory of us?",
            "If you could travel anywhere with me, where would it be?",
            "What's one thing you're grateful for today?",
            "What's your dream date with me?",
            "What song reminds you of us?",
            "What's something new you'd like to try together?",
            "What do you love most about our relationship?",
            "What's your favorite thing I do for you?",
            "If we had a whole day together, how would you want to spend it?"
        )
        
        val dayOfYear = date.replace("-", "").toIntOrNull() ?: 0
        return questions[dayOfYear % questions.size]
    }
}
