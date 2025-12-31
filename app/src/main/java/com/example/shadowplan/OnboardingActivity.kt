package com.example.shadowplan

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var btnSkip: Button
    private lateinit var btnNext: Button
    private lateinit var dot1: View
    private lateinit var dot2: View
    private lateinit var dot3: View

    private var currentPage = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager = findViewById(R.id.onboardingViewPager)
        btnSkip = findViewById(R.id.onboardingBtnSkip)
        btnNext = findViewById(R.id.onboardingBtnNext)
        dot1 = findViewById(R.id.onboardingDot1)
        dot2 = findViewById(R.id.onboardingDot2)
        dot3 = findViewById(R.id.onboardingDot3)

        // Adapter must return FRAGMENTS
        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 3
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> OnboardingScreen1Fragment()
                1 -> OnboardingScreen2Fragment()
                else -> OnboardingScreen3Fragment()
            }
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPage = position
                updateDots(position)
                updateButtons(position)
            }
        })

        btnSkip.setOnClickListener { goToNext() }
        btnNext.setOnClickListener {
            if (currentPage < 2) viewPager.setCurrentItem(currentPage + 1, true)
            else goToNext()
        }

        updateDots(0)
        updateButtons(0)
    }

    private fun updateDots(position: Int) {
        val dots = arrayOf(dot1, dot2, dot3)
        for (i in dots.indices) {
            dots[i].setBackgroundResource(
                if (i == position) R.drawable.onboarding_progress_dot_active
                else R.drawable.onboarding_progress_dot_inactive
            )
            // small scale animation (optional)
            dots[i].animate()
                .scaleX(if (i == position) 1.2f else 1f)
                .scaleY(if (i == position) 1.2f else 1f)
                .setDuration(200)
                .start()
        }
    }

    private fun updateButtons(position: Int) {
        btnSkip.visibility = if (position == 2) View.GONE else View.VISIBLE
        btnNext.setText(if (position == 2) R.string.get_started else R.string.next)
    }

    private fun goToNext() {
        // choose where to go after onboarding:
        startActivity(Intent(this, LoginActivity::class.java)) // or MainActivity::class.java
        finish()
    }
}
