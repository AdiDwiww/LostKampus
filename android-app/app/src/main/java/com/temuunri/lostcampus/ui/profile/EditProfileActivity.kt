package com.temuunri.lostcampus.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.databinding.ActivityEditProfileBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.utils.ImageUtils
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.toGlideImageModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding

    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var selectedPhotoFile: File? = null

    private val photoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                try {
                    val file = ImageUtils.uriToFile(this, it)
                    if (file != null) {
                        selectedPhotoFile = file
                        Glide.with(this)
                            .load(file)
                            .circleCrop()
                            .placeholder(R.drawable.ic_profile)
                            .error(R.drawable.ic_profile)
                            .into(binding.ivEditAvatar)
                    } else {
                        Toast.makeText(this, "Gagal memproses gambar.", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal memproses gambar: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
        setupObservers()

        authViewModel.getProfile()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarEditProfile)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarEditProfile.setNavigationOnClickListener { finish() }
    }

    private fun setupListeners() {
        val openPicker = { photoPickerLauncher.launch("image/*") }
        binding.ivEditAvatar.setOnClickListener { openPicker() }
        binding.btnChangeAvatar.setOnClickListener { openPicker() }
        binding.tvChangePhotoHint.setOnClickListener { openPicker() }

        binding.btnSaveProfile.setOnClickListener {
            val name = binding.etEditName.text?.toString()?.trim() ?: ""
            val nim = binding.etEditNim.text?.toString()?.trim() ?: ""
            val faculty = binding.etEditFaculty.text?.toString()?.trim() ?: ""
            val prodi = binding.etEditStudyProgram.text?.toString()?.trim() ?: ""
            val phone = binding.etEditPhone.text?.toString()?.trim() ?: ""
            val email = binding.etEditEmail.text?.toString()?.trim() ?: ""

            if (name.isEmpty()) {
                binding.tilEditName.error = "Nama wajib diisi"
                return@setOnClickListener
            } else binding.tilEditName.error = null

            if (email.isEmpty()) {
                binding.tilEditEmail.error = "Email wajib diisi"
                return@setOnClickListener
            } else binding.tilEditEmail.error = null

            val parts = mutableMapOf<String, RequestBody>()
            parts["name"] = name.toRequestBody("text/plain".toMediaTypeOrNull())
            parts["email"] = email.toRequestBody("text/plain".toMediaTypeOrNull())
            parts["nim"] = nim.toRequestBody("text/plain".toMediaTypeOrNull())
            parts["fakultas"] = faculty.toRequestBody("text/plain".toMediaTypeOrNull())
            parts["program_studi"] = prodi.toRequestBody("text/plain".toMediaTypeOrNull())
            parts["no_hp"] = phone.toRequestBody("text/plain".toMediaTypeOrNull())

            var photoPart: MultipartBody.Part? = null
            selectedPhotoFile?.let { file ->
                photoPart = ImageUtils.fileToMultipart(file, "foto_profil")
            }

            authViewModel.updateProfile(parts, photoPart)
        }
    }

    private fun setupObservers() {
        authViewModel.profileState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbEditProfile.visibility = View.VISIBLE
                    binding.btnSaveProfile.isEnabled = false
                }
                is Resource.Success -> {
                    binding.pbEditProfile.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    val user = resource.data
                    if (user != null) {
                        binding.etEditName.setText(user.name)
                        binding.etEditNim.setText(user.nim ?: "")
                        binding.etEditFaculty.setText(user.fakultas ?: "")
                        binding.etEditStudyProgram.setText(user.programStudi ?: "")
                        binding.etEditPhone.setText(user.noHp ?: "")
                        binding.etEditEmail.setText(user.email ?: "")

                        if (selectedPhotoFile == null) {
                            val avatarModel = user.fotoProfilUrl.toGlideImageModel()
                            if (avatarModel != null) {
                                Glide.with(this)
                                    .load(avatarModel)
                                    .circleCrop()
                                    .placeholder(R.drawable.ic_profile)
                                    .error(R.drawable.ic_profile)
                                    .into(binding.ivEditAvatar)
                            } else {
                                binding.ivEditAvatar.setImageResource(R.drawable.ic_profile)
                            }
                        }
                    }
                    if (resource.message != null) {
                        Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                is Resource.Error -> {
                    binding.pbEditProfile.visibility = View.GONE
                    binding.btnSaveProfile.isEnabled = true
                    Toast.makeText(this, resource.message ?: "Gagal memperbarui profil.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
