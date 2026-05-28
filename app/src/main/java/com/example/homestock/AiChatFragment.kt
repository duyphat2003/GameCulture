package com.example.homestock
import com.example.homestock.BuildConfig
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.homestock.adapter.ChatAdapter
import com.example.homestock.models.ChatMessage
import com.example.homestock.viewmodels.ChatViewModel
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.launch

class AiChatFragment : Fragment(R.layout.fragment_ai_chat) {
    private lateinit var chatAdapter: ChatAdapter
    private val viewModel: ChatViewModel by viewModels()
    private lateinit var rvChat: RecyclerView

    // 1. Khởi tạo model (Nên lấy API key từ BuildConfig để bảo mật)
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY // Hãy thay bằng biến môi trường sau
    )

    // 2. Sử dụng startChat() để Gemini nhớ được nội dung các câu chat trước
    private val chatSession = generativeModel.startChat()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.allMessages.observe(viewLifecycleOwner) { messages ->
            chatAdapter.submitList(messages) // Dùng ListAdapter thay vì RecyclerView thông thường để tối ưu
            if (messages.isNotEmpty()) {
                rvChat.scrollToPosition(messages.size - 1)
            }
        }
        // Ánh xạ View một lần duy nhất để tối ưu hiệu năng
        rvChat = view.findViewById(R.id.rvChat)
        val etMessage = view.findViewById<EditText>(R.id.etMessage)
        val btnSend = view.findViewById<View>(R.id.btnSend)

        chatAdapter = ChatAdapter()
        rvChat.layoutManager = LinearLayoutManager(context)
        rvChat.adapter = chatAdapter

        btnSend.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                // Hiển thị tin nhắn của người dùng lên UI
                updateChatList(ChatMessage(text = text, isUser = true))
                etMessage.setText("")

                // Gửi tin nhắn đến Gemini
                sendMessage(text)
            }
        }
    }

    private fun sendMessage(prompt: String) {
        lifecycleScope.launch {
            try {
                // Gửi tin nhắn thông qua chatSession để giữ ngữ cảnh cuộc hội thoại
                val response = chatSession.sendMessage(prompt)

                // Kiểm tra nếu Fragment vẫn đang hiển thị thì mới cập nhật UI
                if (isAdded && view != null) {
                    val botResponse = response.text ?: "Không có phản hồi từ AI."
                    updateChatList(ChatMessage(text = botResponse, isUser = false))
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (isAdded && view != null) {
                    updateChatList(ChatMessage(text = "Lỗi kết nối: ${e.localizedMessage}", isUser = false))
                }
            }
        }
    }

    // Hàm phụ trợ cập nhật danh sách (thông qua ViewModel để lưu vào DB)
    private fun updateChatList(message: ChatMessage) {
        viewModel.insertMessage(message)
    }
}
