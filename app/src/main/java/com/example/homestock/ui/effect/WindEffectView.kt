package com.example.homestock.ui.effect // Thay đổi tên package cho trùng với dự án của bạn

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import java.util.Random

class WindEffectView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val particles = ArrayList<Particle>()
    private val random = Random()

    // Khởi tạo Paint bằng lazy để tối ưu tài nguyên, tránh tạo mới vật thể trong onDraw
    private val paint: Paint by lazy {
        Paint().apply {
            isAntiAlias = true
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        particles.clear()

        // Tạo 25 hạt đại diện cho làn gió/lá cây nhỏ nhạt chạy ngầm
        repeat(25) {
            particles.add(Particle(w, h))
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Vẽ toàn bộ các hạt/vệt gió lên canvas
        for (p in particles) {
            p.update(width, height)

            // Màu trắng sữa mờ với độ trong suốt 20% (#33FFFFFF)
            paint.color = Color.parseColor("#33FFFFFF")
            paint.strokeWidth = p.thickness

            canvas.drawLine(
                p.x,
                p.y,
                p.x + p.length,
                p.y + (p.speedY * 0.5f),
                paint
            )
        }

        // Hàm gọi vẽ lại vòng lặp tiếp theo được tối ưu theo nhịp làm tươi màn hình (60Hz - 120Hz)
        postInvalidateOnAnimation()
    }

    /**
     * Data class quản lý tọa độ và các thuộc tính vật lý của từng vệt gió
     */
    private inner class Particle(w: Int, h: Int) {
        var x = 0f
        var y = 0f
        var speedX = 0f
        var speedY = 0f
        var length = 0f
        var thickness = 0f

        init {
            reset(w, h, fullRandomOnY = true)
        }

        fun reset(w: Int, h: Int, fullRandomOnY: Boolean) {
            // Xuất phát từ rìa trái màn hình (giá trị âm để mượt mà khi đi vào)
            x = random.nextFloat() * -w
            y = if (fullRandomOnY) {
                random.nextFloat() * h
            } else {
                random.nextFloat() * (h * 0.8f)
            }

            // Cân chỉnh tốc độ gió thổi ngang (Modern & nhẹ nhàng)
            speedX = 3f + random.nextFloat() * 5f
            // Biên độ dao động lên xuống nhẹ theo phương thẳng đứng
            speedY = -0.5f + random.nextFloat() * 1.5f
            // Chiều dài của vệt gió ngẫu nhiên dựa theo mật độ dp màn hình
            length = dpToPx(2f + random.nextFloat() * 3f)
            thickness = 2f + random.nextFloat() * 3f
        }

        fun update(w: Int, h: Int) {
            x += speedX
            y += speedY

            // Nếu hạt gió bay ra khỏi rìa màn hình, reset lại vị trí ở rìa trái để tạo luồng gió vô tận
            if (x > w || y < 0 || y > h) {
                reset(w, h, fullRandomOnY = false)
                x = -length
            }
        }

        private fun dpToPx(dp: Float): Float {
            return dp * resources.displayMetrics.density
        }
    }
}