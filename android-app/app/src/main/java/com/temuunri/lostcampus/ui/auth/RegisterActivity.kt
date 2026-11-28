package com.temuunri.lostcampus.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.databinding.ActivityRegisterBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.main.MainActivity
import com.temuunri.lostcampus.utils.Resource

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text?.toString()?.trim() ?: ""
            val nim = binding.etNim.text?.toString()?.trim() ?: ""
            val faculty = binding.etFaculty.text?.toString()?.trim() ?: ""
            val prodi = binding.etStudyProgram.text?.toString()?.trim() ?: ""
            val phone = binding.etPhone.text?.toString()?.trim() ?: ""
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""
            val passConf = binding.etPasswordConfirm.text?.toString() ?: ""

            if (name.isEmpty()) {
                binding.tilName.error = "Nama wajib diisi"
                return@setOnClickListener
            } else binding.tilName.error = null

            if (nim.isEmpty()) {
                binding.tilNim.error = "NIM wajib diisi"
                return@setOnClickListener
            } else binding.tilNim.error = null

            if (faculty.isEmpty()) {
                binding.tilFaculty.error = "Fakultas wajib diisi"
                return@setOnClickListener
            } else binding.tilFaculty.error = null

            if (prodi.isEmpty()) {
                binding.tilStudyProgram.error = "Program Studi wajib diisi"
                return@setOnClickListener
            } else binding.tilStudyProgram.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = "Email wajib diisi"
                return@setOnClickListener
            } else binding.tilEmail.error = null

            if (password.length < 8) {
                binding.tilPassword.error = "Kata sandi minimal 8 karakter"
                return@setOnClickListener
            } else binding.tilPassword.error = null

            if (password != passConf) {
                binding.tilPasswordConfirm.error = "Konfirmasi kata sandi tidak cocok"
                return@setOnClickListener
            } else binding.tilPasswordConfirm.error = null

            binding.tvErrorMessage.visibility = View.GONE
            authViewModel.register(name, email, password, passConf, nim, faculty, prodi, phone)
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        authViewModel.registerState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbLoading.visibility = View.VISIBLE
                    binding.btnRegister.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(this, "Registrasi berhasil! Selamat datang.", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                is Resource.Error -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnRegister.isEnabled = true
                    binding.tvErrorMessage.visibility = View.VISIBLE
                    binding.tvErrorMessage.text = resource.message ?: "Registrasi gagal. Periksa data kembali."
                }
            }
        }
    }
}

