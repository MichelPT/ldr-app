package com.ldrconnect.app.widgets

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ldrconnect.app.data.repository.WidgetRepository
import com.ldrconnect.app.utils.Result
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class LatestPhotoWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val widgetRepository: WidgetRepository
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        return try {
            // Fetch latest photo
            when (val result = widgetRepository.getLatestPhoto()) {
                is com.ldrconnect.app.utils.Result.Success -> {
                    val latestPhoto = result.data
                    if (latestPhoto != null) {
                        // Download and cache image
                        widgetRepository.downloadAndCacheImage(latestPhoto.url)
                    }
                    
                    // Trigger widget update
                    LatestPhotoWidgetProvider.updateWidgets(applicationContext)
                    
                    Result.success()
                }
                else -> {
                    Result.retry()
                }
            }
        } catch (e: Exception) {
            Result.retry()
        }
    }
    
    companion object {
        const val WORK_NAME = "LatestPhotoWorker"
    }
}
