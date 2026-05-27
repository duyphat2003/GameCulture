package com.example.homestock

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    // Fragment tag để tránh recreate khi re-select
    private var currentMenuId = -1

    private fun getActiveFragment(): Fragment? {
        // Thay "R.id.cardContent" hoặc ID Container của bạn để tìm Fragment tương ứng
        return supportFragmentManager.findFragmentById(R.id.cardContent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // ── 1. Views ──────────────────────────────────────────────────
        val bottomNav    = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val headerTitle  = findViewById<LinearLayout>(R.id.layoutHeaderTitle)
        val cardContent  = findViewById<CardView>(R.id.cardContent)
        val cardSearch   = findViewById<CardView>(R.id.cardSearch)

        // ── 2. System insets (fix lệch device vs design) ──────────────
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = systemBars.bottom +
                        (20 * resources.displayMetrics.density).toInt()
            }
            insets
        }

        // ── 3. Entrance animations (chạy 1 lần khi mở app) ───────────
        // Delay nhỏ để layout xong mới animate → không lag
        headerTitle.post {
            playEntranceAnimations(headerTitle, cardSearch, cardContent, bottomNav)
        }

        // ── 4. Bottom Nav ─────────────────────────────────────────────
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == currentMenuId) return@setOnItemSelectedListener false

            // Micro-animation: content card nhẹ scale-in khi đổi tab
            animateContentSwitch(cardContent)

            val fragment = when (item.itemId) {
                R.id.menu_houses    -> HousesFragment()
                R.id.menu_inventory -> InventoryFragment()
                R.id.menu_purchase  -> PurchaseFragment()
                else                -> return@setOnItemSelectedListener false
            }

            currentMenuId = item.itemId

            supportFragmentManager
                .beginTransaction()
                .setCustomAnimations(
                    R.anim.fragment_fade_enter,  // cần tạo file này (xem bên dưới)
                    R.anim.fragment_fade_exit
                )
                .replace(R.id.fragmentContainer, fragment)
                .commit()

            true
        }

        // Default
        bottomNav.selectedItemId = R.id.menu_houses


        val searchEditText = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView) // Hoặc EditText tương ứng trong cardSearch

        searchEditText.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                dispatchSearch(query.orEmpty())
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                dispatchSearch(newText.orEmpty())
                return true
            }
        })
    }

    // Hàm tìm Fragment đang hiển thị trong cardContent và chuyển tiếp từ khóa
    private fun dispatchSearch(query: String) {
        // Lấy Fragment hiện tại đang gắn vào container (thay R.id.fragmentContainer bằng ID thật của bạn)
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)

        // Nếu Fragment đó có hỗ trợ tìm kiếm thì truyền query xuống
        if (currentFragment is SearchableFragment) {
            currentFragment.onSearchQueryChanged(query)
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // Entrance: stagger reveal header → search → card → bottomnav
    // ─────────────────────────────────────────────────────────────────
    private fun playEntranceAnimations(
        header: LinearLayout,
        search: CardView,
        card: CardView,
        nav: BottomNavigationView
    ) {
        val decel = DecelerateInterpolator(2f)
        val overshoot = OvershootInterpolator(1.2f)

        // Header: slide down + fade in
        header.translationY = -30f
        header.alpha = 0f
        header.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(500)
            .setInterpolator(decel)
            .setStartDelay(80)
            .start()

        // Search: slide down + fade in
        search.translationY = -20f
        search.alpha = 0f
        search.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(450)
            .setInterpolator(decel)
            .setStartDelay(180)
            .start()

        // Content card: scale up từ 0.94 + fade
        card.scaleX = 0.94f
        card.scaleY = 0.94f
        card.alpha = 0f
        card.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(500)
            .setInterpolator(overshoot)
            .setStartDelay(280)
            .start()

        // Bottom nav: slide up + fade
        nav.translationY = 60f
        nav.alpha = 0f
        nav.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(450)
            .setInterpolator(decel)
            .setStartDelay(350)
            .start()
    }

    // ─────────────────────────────────────────────────────────────────
    // Tab switch: quick scale pulse trên content card
    // ─────────────────────────────────────────────────────────────────
    private fun animateContentSwitch(card: CardView) {
        val scaleDownX = ObjectAnimator.ofFloat(card, "scaleX", 1f, 0.97f)
        val scaleDownY = ObjectAnimator.ofFloat(card, "scaleY", 1f, 0.97f)
        val scaleUpX   = ObjectAnimator.ofFloat(card, "scaleX", 0.97f, 1f)
        val scaleUpY   = ObjectAnimator.ofFloat(card, "scaleY", 0.97f, 1f)

        val down = AnimatorSet().apply {
            playTogether(scaleDownX, scaleDownY)
            duration = 80
        }
        val up = AnimatorSet().apply {
            playTogether(scaleUpX, scaleUpY)
            duration = 200
            interpolator = OvershootInterpolator(1.5f)
        }

        AnimatorSet().apply {
            playSequentially(down, up)
            start()
        }
    }
}
interface SearchableFragment {
    fun onSearchQueryChanged(query: String)
}