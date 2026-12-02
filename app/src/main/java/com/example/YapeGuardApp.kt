package com.example

import android.app.Application
import com.example.data.AppPreferences
import com.example.data.SupabaseRepository
import com.example.service.VoiceAnnouncementManager

class YapeGuardApp : Application() {
    lateinit var preferences: AppPreferences
        private set

    lateinit var repository: SupabaseRepository
        private set

    lateinit var voiceManager: VoiceAnnouncementManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferences = AppPreferences(this)
        repository = SupabaseRepository(preferences)
        voiceManager = VoiceAnnouncementManager(this, preferences)
    }

    companion object {
        @Volatile
        lateinit var instance: YapeGuardApp
            private set
    }
}
