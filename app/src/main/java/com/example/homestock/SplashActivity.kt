package com.example.homestock


import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.example.homestock.MainActivity
import com.example.homestock.R
import java.util.Random

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        startRainEffect()

        val btnStart = findViewById<Button>(R.id.btnStart)

        val pulse = ObjectAnimator.ofPropertyValuesHolder(
            btnStart,
            PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.05f, 1.0f),
            PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.05f, 1.0f)
        )
        pulse.duration = 2000
        pulse.repeatCount = ObjectAnimator.INFINITE
        pulse.start()


        btnStart.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Kết thúc SplashActivity
        }
    }

    private fun startRainEffect() {
        val rainContainer = findViewById<FrameLayout>(R.id.rainContainer)
        val random = Random()

        for (i in 0..100) { // Tăng số lượng để che phủ tốt hơn
            val drop = ImageView(this)
            drop.setImageResource(R.drawable.ic_raindrop)

            // 1. NGẪU NHIÊN HÓA KÍCH THƯỚC: Mưa thật có hạt to hạt nhỏ
            val scale = 1.5f + random.nextFloat()
            drop.scaleX = scale
            drop.scaleY = scale

            // 2. NGẪU NHIÊN HÓA ĐỘ MỜ: Hạt xa thì mờ, hạt gần thì rõ
            drop.alpha = 0.5f + random.nextFloat() * 0.4f

            // 3. NGHIÊNG HẠT MƯA: Mưa luôn rơi theo chiều gió
            drop.rotation = 0f

            val params = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT)
            params.leftMargin = random.nextInt(resources.displayMetrics.widthPixels)
            drop.layoutParams = params

            // Bắt đầu từ vị trí ngẫu nhiên trên màn hình
            drop.y = random.nextInt(resources.displayMetrics.heightPixels).toFloat() - resources.displayMetrics.heightPixels

            rainContainer.addView(drop)
            animateRainDrop(drop, resources.displayMetrics.heightPixels, random)
        }
    }

    private fun animateRainDrop(drop: ImageView, screenHeight: Int, random: Random) {
        val duration = (800 + random.nextInt(1500)).toLong() // Tốc độ rơi ngẫu nhiên

        drop.animate()
            .translationY(screenHeight.toFloat())
            .setDuration(duration)
            .setInterpolator(LinearInterpolator())
            .withEndAction {
                // Khi rơi xong, đẩy lên đỉnh màn hình
                drop.y = -50f
                // Tiếp tục vòng lặp
                animateRainDrop(drop, screenHeight, random)
            }
            .start()
    }
}