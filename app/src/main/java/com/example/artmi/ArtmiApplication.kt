package com.example.artmi

import android.app.Application
import com.cloudinary.android.MediaManager

class ArtmiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // config cloudinary to point to cloud name
        val config = mapOf(
            "cloud_name" to "dq7t9kh3j"
        )
        
        // Initialize Cloudinary from AndroidManifest.xml
        try {
            MediaManager.init(this, config)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
