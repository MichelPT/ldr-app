package com.ldrconnect.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ldrconnect.app.domain.model.LatestPhoto
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    suspend fun getLatestPhoto(): Result<LatestPhoto?> {
        return try {
            val currentUser = auth.currentUser ?: throw Exception("User not authenticated")
            
            // Get user's pairId
            val userDoc = firestore.collection(Constants.USERS_COLLECTION)
                .document(currentUser.uid)
                .get()
                .await()
            
            val pairId = userDoc.getString("pairedWith") 
                ?: return Result.Success(null)
            
            // Get couple's latestPhoto
            val coupleDoc = firestore.collection(Constants.COUPLES_COLLECTION)
                .document(pairId)
                .get()
                .await()
            
            val latestPhotoMap = coupleDoc.get("latestPhoto") as? Map<*, *>
            
            if (latestPhotoMap == null) {
                return Result.Success(null)
            }
            
            val latestPhoto = LatestPhoto(
                url = latestPhotoMap["url"] as? String ?: "",
                sender = latestPhotoMap["sender"] as? String ?: "",
                timestamp = (latestPhotoMap["timestamp"] as? Long) ?: 0L
            )
            
            // Only show if sent by partner, not by current user
            if (latestPhoto.sender == currentUser.uid) {
                return Result.Success(null)
            }
            
            Result.Success(latestPhoto)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    suspend fun downloadAndCacheImage(imageUrl: String): Result<File> {
        return try {
            val cacheDir = File(context.cacheDir, Constants.WIDGET_IMAGE_CACHE_DIR)
            if (!cacheDir.exists()) {
                cacheDir.mkdirs()
            }
            
            val imageFile = File(cacheDir, "latest_photo.jpg")
            
            // Download image
            val url = URL(imageUrl)
            val connection = url.openConnection()
            connection.connect()
            
            val inputStream = connection.getInputStream()
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            
            // Save to cache
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            
            Result.Success(imageFile)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    fun getCachedImage(): File? {
        val cacheDir = File(context.cacheDir, Constants.WIDGET_IMAGE_CACHE_DIR)
        val imageFile = File(cacheDir, "latest_photo.jpg")
        return if (imageFile.exists()) imageFile else null
    }
}
