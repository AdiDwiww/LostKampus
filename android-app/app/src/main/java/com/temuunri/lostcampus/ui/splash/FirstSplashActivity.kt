package com.temuunri.lostcampus.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.databinding.ActivityFirstSplashBinding

@SuppressLint("CustomSplashScreen")
class FirstSplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFirstSplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFirstSplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animasi Splash Screen 1
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)

        binding.ivSplashLogo.startAnimation(fadeIn)
        binding.tvAppTitle.startAnimation(slideUp)
        binding.tvCampusName.startAnimation(slideUp)

        // Beralih ke Splash Screen 2 setelah 2.2 detik
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, SecondSplashActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2200)
    }
}

