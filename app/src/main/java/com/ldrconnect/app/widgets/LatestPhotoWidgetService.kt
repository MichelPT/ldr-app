package com.ldrconnect.app.widgets

import android.content.Context
import android.content.Intent
import android.widget.RemoteViewsService

class LatestPhotoWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return LatestPhotoRemoteViewsFactory(this.applicationContext)
    }
}

class LatestPhotoRemoteViewsFactory(
    private val context: Context
) : RemoteViewsService.RemoteViewsFactory {
    
    override fun onCreate() {
        // Initialize if needed
    }
    
    override fun onDataSetChanged() {
        // Refresh data if needed
    }
    
    override fun onDestroy() {
        // Cleanup if needed
    }
    
    override fun getCount(): Int = 0
    
    override fun getViewAt(position: Int): android.widget.RemoteViews? = null
    
    override fun getLoadingView(): android.widget.RemoteViews? = null
    
    override fun getViewTypeCount(): Int = 1
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    override fun hasStableIds(): Boolean = true
}
