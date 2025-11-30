package com.ldrconnect.app.utils

object Constants {
    // Firestore Collections
    const val USERS_COLLECTION = "users"
    const val COUPLES_COLLECTION = "couples"
    const val PAIRING_CODES_COLLECTION = "pairingCodes"
    const val MESSAGES_SUBCOLLECTION = "messages"
    const val MOMENTS_SUBCOLLECTION = "moments"
    const val TASKS_SUBCOLLECTION = "tasks"
    const val EVENTS_SUBCOLLECTION = "events"
    const val PROMPTS_SUBCOLLECTION = "prompts"
    
    // Storage Paths
    const val CHAT_IMAGES_PATH = "chat_images"
    const val MOMENTS_IMAGES_PATH = "moments_images"
    const val VOICE_MESSAGES_PATH = "voice_messages"
    
    // FCM Topics
    const val FCM_TOPIC_WIDGET_UPDATE = "LATEST_PHOTO_UPDATE"
    
    // Widget
    const val WIDGET_UPDATE_ACTION = "com.ldrconnect.app.ACTION_UPDATE_WIDGET"
    const val WIDGET_PREFS = "widget_prefs"
    const val WIDGET_IMAGE_CACHE_DIR = "widget_images"
    
    // Pairing
    const val PAIRING_CODE_LENGTH = 6
    const val PAIRING_CODE_EXPIRY_HOURS = 24L
}
