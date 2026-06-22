package com.example.game

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Animasi bounce pada ikon dan judul
        val splashContent = findViewById<LinearLayout>(R.id.splashContent)
        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce_in)
        splashContent.startAnimation(bounceAnim)

        // Tahan splash screen selama 2500 ms lalu buka MenuActivity
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MenuActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2500)
    }
}
