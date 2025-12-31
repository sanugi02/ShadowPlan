package com.example.shadowplan

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout

class SplashActivity : AppCompatActivity() {

    private lateinit var logoContainer: FrameLayout
    private lateinit var animatedBorder: View
    private lateinit var star1: View
    private lateinit var star2: View
    private lateinit var appName: TextView
    private lateinit var tagline: TextView
    private lateinit var loadingBarBg: View
    private lateinit var loadingProgress: View
    private lateinit var particle1: View
    private lateinit var particle2: View
    private lateinit var particle3: View

    private val animationHandler = Handler(Looper.getMainLooper())
    private var navigated = false  // prevents double taps

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        initializeViews()
        startAnimationSequence()

        // Tap anywhere on splash to continue
        findViewById<View>(R.id.splashRoot).setOnClickListener { goNext() }
    }

    private fun goNext() {
        if (navigated) return
        navigated = true

        // TODO: change the target below to your real first screen
        // e.g., Onboarding1Activity::class.java  OR  OnboardingActivity::class.java
        startActivity(Intent(this, Onboarding1Activity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    private fun initializeViews() {
        logoContainer   = findViewById(R.id.logoContainer)
        animatedBorder  = findViewById(R.id.animatedBorder)
        star1           = findViewById(R.id.star1)
        star2           = findViewById(R.id.star2)
        appName         = findViewById(R.id.appName)
        tagline         = findViewById(R.id.tagline)
        loadingBarBg    = findViewById(R.id.loadingBarBg)
        loadingProgress = findViewById(R.id.loadingProgress)
        particle1       = findViewById(R.id.particle1)
        particle2       = findViewById(R.id.particle2)
        particle3       = findViewById(R.id.particle3)
    }

    private fun startAnimationSequence() {
        startParticleAnimations()
        animateLogoEntrance()
        animateBorderRotation()
        animationHandler.postDelayed({ animateStars() }, 600)
        animationHandler.postDelayed({ animateTextElements() }, 900)
        animationHandler.postDelayed({ animateLoadingBar() }, 1400)
        animationHandler.postDelayed({ startContinuousAnimations() }, 1800)

        // If you want auto-continue after the loading bar finishes, uncomment this:
        // animationHandler.postDelayed({ goNext() }, 3200)
    }

    private fun animateLogoEntrance() {
        val sx = ObjectAnimator.ofFloat(logoContainer, "scaleX", 0.3f, 1.1f, 1.0f)
        val sy = ObjectAnimator.ofFloat(logoContainer, "scaleY", 0.3f, 1.1f, 1.0f)
        val a  = ObjectAnimator.ofFloat(logoContainer, "alpha", 0f, 1f)
        AnimatorSet().apply {
            playTogether(sx, sy, a)
            duration = 1200
            start()
        }
    }

    private fun animateBorderRotation() {
        ObjectAnimator.ofFloat(animatedBorder, "rotation", 0f, 360f).apply {
            duration = 3500
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }
    }

    private fun animateStars() {
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(star1, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(star1, "scaleX", 0f, 1f),
                ObjectAnimator.ofFloat(star1, "scaleY", 0f, 1f)
            )
            duration = 800
            start()
        }

        animationHandler.postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(star2, "alpha", 0f, 1f),
                    ObjectAnimator.ofFloat(star2, "scaleX", 0f, 1f),
                    ObjectAnimator.ofFloat(star2, "scaleY", 0f, 1f)
                )
                duration = 800
                start()
            }
        }, 250)
    }

    private fun animateTextElements() {
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(appName, "alpha", 0f, 1f),
                ObjectAnimator.ofFloat(appName, "translationY", 30f, 0f)
            )
            duration = 900
            start()
        }

        animationHandler.postDelayed({
            AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f),
                    ObjectAnimator.ofFloat(tagline, "translationY", 20f, 0f)
                )
                duration = 700
                start()
            }
        }, 350)
    }

    private fun animateLoadingBar() {
        ObjectAnimator.ofFloat(loadingBarBg, "alpha", 0f, 1f).apply {
            duration = 300
            start()
        }

        // Wait for layout pass so we get the real width in px
        loadingBarBg.post {
            val target = loadingBarBg.width
            val params = loadingProgress.layoutParams as ConstraintLayout.LayoutParams

            ValueAnimator.ofInt(0, target).apply {
                duration = 1500
                addUpdateListener { a ->
                    params.width = a.animatedValue as Int
                    loadingProgress.layoutParams = params
                }
                start()
            }
        }
    }

    private fun startParticleAnimations() {
        animateParticle(particle1, 0L)
        animateParticle(particle2, 400L)
        animateParticle(particle3, 800L)
    }

    private fun animateParticle(p: View, delay: Long) {
        animationHandler.postDelayed({
            val a  = ObjectAnimator.ofFloat(p, "alpha", 0f, 0.6f, 0f)
            val ty = ObjectAnimator.ofFloat(p, "translationY", 0f, -800f)
            val sx = ObjectAnimator.ofFloat(p, "scaleX", 0.5f, 1f, 0.5f)
            val sy = ObjectAnimator.ofFloat(p, "scaleY", 0.5f, 1f, 0.5f)

            listOf(a, ty, sx, sy).forEach {
                it.repeatCount = ValueAnimator.INFINITE
                it.repeatMode = ValueAnimator.RESTART
            }

            AnimatorSet().apply {
                playTogether(a, ty, sx, sy)
                duration = 5000
                start()
            }
        }, delay)
    }

    private fun startContinuousAnimations() {
        val px = ObjectAnimator.ofFloat(logoContainer, "scaleX", 1f, 1.05f)
        val py = ObjectAnimator.ofFloat(logoContainer, "scaleY", 1f, 1.05f)
        px.repeatCount = ValueAnimator.INFINITE; px.repeatMode = ValueAnimator.REVERSE
        py.repeatCount = ValueAnimator.INFINITE; py.repeatMode = ValueAnimator.REVERSE

        AnimatorSet().apply {
            playTogether(px, py)
            duration = 2000
            start()
        }

        startStarTwinkling(star1, 0L)
        startStarTwinkling(star2, 1000L)
    }

    private fun startStarTwinkling(star: View, delay: Long) {
        animationHandler.postDelayed({
            val sx = ObjectAnimator.ofFloat(star, "scaleX", 0.8f, 1.2f)
            val sy = ObjectAnimator.ofFloat(star, "scaleY", 0.8f, 1.2f)
            val a  = ObjectAnimator.ofFloat(star, "alpha", 0.3f, 1f)
            listOf(sx, sy, a).forEach {
                it.repeatCount = ValueAnimator.INFINITE
                it.repeatMode = ValueAnimator.REVERSE
            }
            AnimatorSet().apply {
                playTogether(sx, sy, a)
                duration = 1800
                start()
            }
        }, delay)
    }

    override fun onDestroy() {
        super.onDestroy()
        animationHandler.removeCallbacksAndMessages(null)
    }
}
