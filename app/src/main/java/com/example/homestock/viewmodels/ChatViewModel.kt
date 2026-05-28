package com.example.homestock.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.homestock.database.AppDatabase
import com.example.homestock.models.ChatMessage
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).chatDao()
    val allMessages: LiveData<List<ChatMessage>> = dao.getAllMessages().asLiveData()

    fun insertMessage(message: ChatMessage) = viewModelScope.launch {
        dao.insertMessage(message)
    }
}