package com.example.chatrealtime

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChatViewModel : ViewModel() {
    private val db = FirebaseDatabase.getInstance().getReference("messages")
    private val connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected")

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    init {
        // 1. Kiểm tra kết nối Firebase và Log ra Logcat
        checkFirebaseConnection()

        // Luôn đồng bộ dữ liệu của nút "messages" xuống bộ nhớ máy (Offline cache)
        db.keepSynced(true)

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Message>()
                for (data in snapshot.children) {
                    val msg = data.getValue(Message::class.java)
                    if (msg != null) {
                        list.add(msg.copy(id = data.key ?: ""))
                    }
                }
                _messages.value = list
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("ChatRealTime", "Lỗi đọc dữ liệu: ${error.message}")
            }
        })
    }

    private fun checkFirebaseConnection() {
        connectedRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                if (connected) {
                    Log.d("ChatRealTime", "✅ KẾT NỐI FIREBASE THÀNH CÔNG!")
                } else {
                    Log.d("ChatRealTime", "❌ MẤT KẾT NỐI VỚI FIREBASE (Đang chạy Offline)")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("ChatRealTime", "Lỗi kiểm tra kết nối: ${error.message}")
            }
        })
    }

    fun sendMessage(text: String, currentUserId: String) {
        if (text.isNotBlank()) {
            val key = db.push().key ?: return
            val message = Message(
                id = key,
                content = text,
                senderId = currentUserId,
                timestamp = System.currentTimeMillis()
            )
            db.child(key).setValue(message)
                .addOnSuccessListener {
                    Log.d("ChatRealTime", "Đã gửi tin nhắn thành công lên Server")
                }
                .addOnFailureListener {
                    Log.e("ChatRealTime", "Gửi tin nhắn thất bại: ${it.message}")
                }
        }
    }
}
