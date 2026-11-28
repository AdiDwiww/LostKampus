package com.temuunri.lostcampus.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.databinding.ActivityLoginBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.admin.AdminDashboardActivity
import com.temuunri.lostcampus.ui.main.MainActivity
import com.temuunri.lostcampus.utils.Resource

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""

            if (email.isEmpty()) {
                binding.tilEmail.error = "Email wajib diisi"
                return@setOnClickListener
            } else {
                binding.tilEmail.error = null
            }

            if (password.isEmpty()) {
                binding.tilPassword.error = "Kata sandi wajib diisi"
                return@setOnClickListener
            } else {
                binding.tilPassword.error = null
            }

            binding.tvErrorMessage.visibility = View.GONE
            authViewModel.login(email, password)
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupObservers() {
        authViewModel.loginState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbLoading.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(this, "Login berhasil!", Toast.LENGTH_SHORT).show()

                    val user = resource.data?.user
                    val target = if (user?.isAdmin == true) {
                        AdminDashboardActivity::class.java
                    } else {
                        MainActivity::class.java
                    }

                    val intent = Intent(this, target)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    binding.tvErrorMessage.visibility = View.VISIBLE
                    binding.tvErrorMessage.text = resource.message ?: "Login gagal. Coba lagi."
                }
            }
        }
    }
}

