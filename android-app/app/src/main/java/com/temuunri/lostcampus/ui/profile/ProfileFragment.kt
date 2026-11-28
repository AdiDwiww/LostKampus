package com.temuunri.lostcampus.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.databinding.FragmentProfileBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.admin.AdminDashboardActivity
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.ui.auth.LoginActivity
import com.temuunri.lostcampus.ui.report.MyReportsActivity
import com.temuunri.lostcampus.ui.report.ReportViewModel
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.ThemeManager
import com.temuunri.lostcampus.utils.toGlideImageModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        setupObservers()

        authViewModel.getProfile()
        reportViewModel.loadUserDashboard()
    }

    override fun onResume() {
        super.onResume()
        authViewModel.getProfile()
        reportViewModel.loadUserDashboard()
    }

    private fun setupListeners() {
        binding.cardThemeToggle.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            ThemeManager.toggleTheme(ctx)
        }

        binding.cardMyReports.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            startActivity(Intent(ctx, MyReportsActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            AlertDialog.Builder(ctx)
                .setTitle("Keluar dari Akun")
                .setMessage(getString(R.string.logout_confirm))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    authViewModel.logout()
                }
                .setNegativeButton(getString(R.string.no), null)
                .show()
        }

        binding.cardAdminShortcut.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            startActivity(Intent(ctx, AdminDashboardActivity::class.java))
        }

        binding.btnEditProfile.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            startActivity(Intent(ctx, EditProfileActivity::class.java))
        }

        binding.ivProfileAvatar.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            startActivity(Intent(ctx, EditProfileActivity::class.java))
        }
    }

    private fun setupObservers() {
        authViewModel.profileState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            if (resource is Resource.Success && resource.data != null) {
                val user = resource.data
                b.tvProfileName.text = user.name
                b.tvProfileRole.text = if (user.isAdmin) "Petugas Kampus (Admin)" else "Mahasiswa"
                b.tvProfileNim.text = if (!user.nim.isNullOrBlank()) "NIM: ${user.nim}" else "NIM: -"

                b.tvProfileFaculty.text = user.fakultas ?: "-"
                b.tvProfileStudyProgram.text = user.programStudi ?: "-"
                b.tvProfileEmail.text = user.email
                b.tvProfilePhone.text = user.noHp ?: "-"

                if (user.isAdmin) {
                    b.cardAdminShortcut.visibility = View.VISIBLE
                } else {
                    b.cardAdminShortcut.visibility = View.GONE
                }

                val avatarModel = user.fotoProfilUrl.toGlideImageModel()
                if (avatarModel != null) {
                    Glide.with(this)
                        .load(avatarModel)
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(b.ivProfileAvatar)
                } else {
                    b.ivProfileAvatar.setImageResource(R.drawable.ic_profile)
                }
            }
        }

        authViewModel.logoutState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                val ctx = context ?: return@observe
                Toast.makeText(ctx, "Berhasil keluar.", Toast.LENGTH_SHORT).show()
                val intent = Intent(ctx, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                activity?.finish()
            }
        }

        reportViewModel.userDashboardState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            if (resource is Resource.Success && resource.data != null) {
                val data = resource.data
                if (data.pendingReports > 0) {
                    b.tvProfilePendingBadge.visibility = View.VISIBLE
                    b.tvProfilePendingBadge.text = "${data.pendingReports} Menunggu"
                    b.tvMyReportsSubtitle.text = "${data.pendingReports} laporan sedang diverifikasi Admin"
                } else {
                    b.tvProfilePendingBadge.visibility = View.GONE
                    b.tvMyReportsSubtitle.text = "Total ${data.totalReports} laporan terdaftar"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

