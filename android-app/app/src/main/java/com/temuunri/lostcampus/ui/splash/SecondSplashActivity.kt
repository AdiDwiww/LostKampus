package com.temuunri.lostcampus.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.databinding.ActivitySecondSplashBinding
import com.temuunri.lostcampus.ui.admin.AdminDashboardActivity
import com.temuunri.lostcampus.ui.auth.LoginActivity
import com.temuunri.lostcampus.ui.main.MainActivity

class SecondSplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondSplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondSplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = (application as LostCampusApp).sessionManager

        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        binding.cardIllustration.startAnimation(fadeIn)
        binding.layoutInfo.startAnimation(slideUp)
        binding.btnGetStarted.startAnimation(slideUp)

        binding.btnGetStarted.setOnClickListener {
            navigateToNextScreen(sessionManager.isLoggedIn, sessionManager.isAdmin)
        }
    }

    private fun navigateToNextScreen(isLoggedIn: Boolean, isAdmin: Boolean) {
        val targetActivity = when {
            !isLoggedIn -> LoginActivity::class.java
            isAdmin     -> AdminDashboardActivity::class.java
            else        -> MainActivity::class.java
        }

        val intent = Intent(this, targetActivity)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}

