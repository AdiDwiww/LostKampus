package com.temuunri.lostcampus.ui.home

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.adapter.ReportAdapter
import com.temuunri.lostcampus.databinding.FragmentHomeBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.admin.AdminDashboardActivity
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.ui.report.CreateReportActivity
import com.temuunri.lostcampus.ui.report.MyReportsActivity
import com.temuunri.lostcampus.ui.report.ReportDetailActivity
import com.temuunri.lostcampus.ui.report.ReportViewModel
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.ThemeManager
import com.temuunri.lostcampus.utils.toGlideImageModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    private val authViewModel: AuthViewModel by activityViewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    private lateinit var reportAdapter: ReportAdapter
    private var selectedType: String? = null
    private var currentSearch: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sessionManager = (requireActivity().application as LostCampusApp).sessionManager
        val userName = sessionManager.getUserName()
        binding.tvUserGreeting.text = if (userName.isNotBlank()) "Halo, $userName!" else "Halo, Mahasiswa UNRI!"

        val avatarUrl = sessionManager.getUserAvatar()
        loadHomeAvatar(avatarUrl)

        if (sessionManager.isAdmin) {
            binding.ivAdminShortcut.visibility = View.VISIBLE
            binding.ivAdminShortcut.setOnClickListener {
                val ctx = context ?: return@setOnClickListener
                startActivity(Intent(ctx, AdminDashboardActivity::class.java))
            }
        }

        setupRecyclerView()
        setupListeners()
        setupObservers()

        fetchReports()
    }

    override fun onResume() {
        super.onResume()
        val sessionManager = (requireActivity().application as LostCampusApp).sessionManager
        if (::reportAdapter.isInitialized) {
            reportAdapter.currentUserId = sessionManager.getUserId()
            reportAdapter.isAdmin = sessionManager.isAdmin
        }
        loadHomeAvatar(sessionManager.getUserAvatar())
        fetchReports()
    }

    private fun setupRecyclerView() {
        val sessionManager = (requireActivity().application as LostCampusApp).sessionManager
        reportAdapter = ReportAdapter(
            currentUserId = sessionManager.getUserId(),
            isAdmin = sessionManager.isAdmin,
            onItemClick = { report ->
                val ctx = context ?: return@ReportAdapter
                val intent = Intent(ctx, ReportDetailActivity::class.java)
                intent.putExtra(Constants.EXTRA_REPORT_ID, report.id)
                intent.putExtra(Constants.EXTRA_REPORT, report)
                startActivity(intent)
            },
            onDeleteClick = { report ->
                val ctx = context ?: return@ReportAdapter
                val title = if (sessionManager.isAdmin) "Hapus Postingan (Admin)" else "Hapus Postingan Sendiri"
                val message = if (sessionManager.isAdmin)
                    "Sebagai Admin, apakah Anda yakin ingin menghapus postingan \"${report.judul ?: ""}\" dari Beranda?"
                else
                    "Apakah Anda yakin ingin menghapus postingan Anda \"${report.judul ?: ""}\"?"

                AlertDialog.Builder(ctx)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("Hapus") { _, _ ->
                        reportViewModel.deleteReport(report.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )
        binding.rvReports.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reportAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            fetchReports()
        }

        binding.btnBannerCreateReport.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            startActivity(Intent(ctx, CreateReportActivity::class.java))
        }

        binding.cardShortcutLost.setOnClickListener {
            binding.chipLost.isChecked = true
        }

        binding.cardShortcutFound.setOnClickListener {
            binding.chipFound.isChecked = true
        }

        val openMyPendingReports = {
            val ctx = context
            if (ctx != null) {
                val intent = Intent(ctx, MyReportsActivity::class.java)
                intent.putExtra(Constants.EXTRA_FILTER_STATUS, "pending")
                startActivity(intent)
            }
        }

        binding.cardShortcutPending.setOnClickListener { openMyPendingReports() }
        binding.cardPendingNotice.setOnClickListener { openMyPendingReports() }

        binding.ivThemeToggle.setOnClickListener {
            val ctx = context ?: return@setOnClickListener
            ThemeManager.toggleTheme(ctx)
        }

        binding.ivHomeAvatar.setOnClickListener {
            val activity = activity as? com.temuunri.lostcampus.ui.main.MainActivity
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigationView)?.selectedItemId = R.id.navigation_profile
        }

        binding.chipGroupType.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedType = when {
                checkedIds.contains(R.id.chipLost)  -> "hilang"
                checkedIds.contains(R.id.chipFound) -> "penemuan"
                else                                -> null
            }
            fetchReports()
        }

        binding.etSearch.addTextChangedListener { text ->
            val query = text?.toString()?.trim() ?: ""
            binding.ivClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
        }

        binding.ivClearSearch.setOnClickListener {
            binding.etSearch.setText("")
            currentSearch = null
            fetchReports()
        }

        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                currentSearch = binding.etSearch.text?.toString()?.trim()
                fetchReports()
                true
            } else false
        }
    }

    private fun fetchReports() {
        reportViewModel.loadReports(
            search = currentSearch,
            tipe = selectedType,
            status = "proses"
        )
        reportViewModel.loadUserDashboard()
    }

    private fun loadHomeAvatar(rawUrl: String?) {
        val b = _binding ?: return
        val avatarModel = rawUrl.toGlideImageModel()
        if (avatarModel != null) {
            Glide.with(this)
                .load(avatarModel)
                .circleCrop()
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(b.ivHomeAvatar)
        } else {
            b.ivHomeAvatar.setImageResource(R.drawable.ic_profile)
        }
    }

    private fun setupObservers() {
        authViewModel.profileState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            if (resource is Resource.Success && resource.data != null) {
                val user = resource.data
                b.tvUserGreeting.text = if (!user.name.isNullOrBlank()) "Halo, ${user.name}!" else "Halo, Mahasiswa UNRI!"
                loadHomeAvatar(user.fotoProfilUrl)
            }
        }
        reportViewModel.reportsState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            when (resource) {
                is Resource.Loading -> {
                    if (!b.swipeRefresh.isRefreshing) {
                        b.pbLoading.visibility = View.VISIBLE
                    }
                    b.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    b.swipeRefresh.isRefreshing = false
                    b.pbLoading.visibility = View.GONE

                    val list = resource.data ?: emptyList()
                    reportAdapter.submitList(list)

                    if (list.isEmpty()) {
                        b.layoutEmpty.visibility = View.VISIBLE
                        b.rvReports.visibility = View.GONE
                    } else {
                        b.layoutEmpty.visibility = View.GONE
                        b.rvReports.visibility = View.VISIBLE
                    }
                }
                is Resource.Error -> {
                    b.swipeRefresh.isRefreshing = false
                    b.pbLoading.visibility = View.GONE
                    if (reportAdapter.currentList.isEmpty()) {
                        b.layoutEmpty.visibility = View.VISIBLE
                    }
                }
            }
        }

        reportViewModel.userDashboardState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            if (resource is Resource.Success && resource.data != null) {
                val data = resource.data
                val pending = data.pendingReports
                if (pending > 0) {
                    b.tvPendingCountBadge.visibility = View.VISIBLE
                    b.tvPendingCountBadge.text = pending.toString()
                    b.tvPendingSubtitle.text = "$pending Menunggu"
                    b.tvPendingNoticeTitle.text = "Laporan Menunggu ($pending):"
                    b.tvPendingNoticeDesc.text = "Anda memiliki $pending laporan sedang dalam antrean verifikasi Admin. Klik untuk melihat."
                } else {
                    b.tvPendingCountBadge.visibility = View.GONE
                    b.tvPendingSubtitle.text = "Verifikasi Admin"
                    b.tvPendingNoticeTitle.text = "Info Laporan Baru:"
                    b.tvPendingNoticeDesc.text = "Laporan Anda diverifikasi Admin terlebih dahulu sebelum tampil di beranda publik."
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

