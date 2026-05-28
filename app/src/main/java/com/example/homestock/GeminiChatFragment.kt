package com.example.homestock

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import com.example.homestock.BuildConfig
class GeminiChatFragment : BottomSheetDialogFragment() {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = BuildConfig.apiKey // Lấy từ cấu hình bảo mật của bạn[cite: 7]
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnSend).setOnClickListener {
            val prompt = view.findViewById<EditText>(R.id.etInput).text.toString()

            lifecycleScope.launch {
                try {
                    val response = generativeModel.generateContent(prompt)
                    // Cập nhật kết quả vào adapter của RecyclerView[cite: 7]
                } catch (e: Exception) {
                    // Xử lý lỗi
                }
            }
        }
    }
}