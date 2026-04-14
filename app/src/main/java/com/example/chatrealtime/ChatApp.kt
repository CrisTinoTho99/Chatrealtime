package com.example.chatrealtime

import android.app.Application
import com.google.firebase.database.FirebaseDatabase

class ChatApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Bật tính năng lưu cache offline của Firebase
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
    }
}
