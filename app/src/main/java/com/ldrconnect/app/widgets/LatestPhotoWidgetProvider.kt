package com.ldrconnect.app.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import com.ldrconnect.app.MainActivity
import com.ldrconnect.app.R
import com.ldrconnect.app.data.repository.WidgetRepository
import com.ldrconnect.app.utils.Constants
import com.ldrconnect.app.utils.Result
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LatestPhotoWidgetProvider : AppWidgetProvider() {
    
    @Inject
    lateinit var widgetRepository: WidgetRepository
    
    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        if (intent.action == Constants.WIDGET_UPDATE_ACTION) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val widgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, LatestPhotoWidgetProvider::class.java)
            )
            onUpdate(context, appWidgetManager, widgetIds)
        }
    }
    
    private fun updateWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int
    ) {
        scope.launch {
            val views = RemoteViews(context.packageName, R.layout.widget_latest_photo)
            
            // Set up click intent to open Moments screen
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra("openScreen", "moments")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_image, pendingIntent)
            
            // Try to load cached image first
            val cachedImage = widgetRepository.getCachedImage()
            if (cachedImage != null && cachedImage.exists()) {
                val bitmap = BitmapFactory.decodeFile(cachedImage.absolutePath)
                views.setImageViewBitmap(R.id.widget_image, bitmap)
                views.setViewVisibility(R.id.widget_text, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_image, android.view.View.VISIBLE)
            } else {
                // Fetch latest photo
                when (val result = widgetRepository.getLatestPhoto()) {
                    is Result.Success -> {
                        val latestPhoto = result.data
                        if (latestPhoto != null) {
                            // Download and cache image
                            when (val downloadResult = widgetRepository.downloadAndCacheImage(latestPhoto.url)) {
                                is Result.Success -> {
                                    val bitmap = BitmapFactory.decodeFile(downloadResult.data.absolutePath)
                                    views.setImageViewBitmap(R.id.widget_image, bitmap)
                                    views.setViewVisibility(R.id.widget_text, android.view.View.GONE)
                                    views.setViewVisibility(R.id.widget_image, android.view.View.VISIBLE)
                                }
                                else -> {
                                    showNoPhotoState(views)
                                }
                            }
                        } else {
                            showNoPhotoState(views)
                        }
                    }
                    else -> {
                        showNoPhotoState(views)
                    }
                }
            }
            
            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
    
    private fun showNoPhotoState(views: RemoteViews) {
        views.setViewVisibility(R.id.widget_image, android.view.View.GONE)
        views.setViewVisibility(R.id.widget_text, android.view.View.VISIBLE)
        views.setTextViewText(R.id.widget_text, "No photos yet")
    }
    
    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
    }
    
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        job.cancel()
    }
    
    companion object {
        fun updateWidgets(context: Context) {
            val intent = Intent(context, LatestPhotoWidgetProvider::class.java)
            intent.action = Constants.WIDGET_UPDATE_ACTION
            context.sendBroadcast(intent)
        }
    }
}
