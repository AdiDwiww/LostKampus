package com.temuunri.lostcampus.ui.admin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.adapter.ClaimAdapter
import com.temuunri.lostcampus.adapter.ReportAdapter
import com.temuunri.lostcampus.databinding.ActivityAdminDashboardBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.ui.auth.LoginActivity
import com.temuunri.lostcampus.ui.main.MainActivity
import com.temuunri.lostcampus.utils.Resource

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding

    private val adminViewModel: AdminViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private lateinit var reportAdapter: ReportAdapter
    private lateinit var claimAdapter: ClaimAdapter
    private var selectedTabIndex = 0 // 0 = Pending Reports, 1 = Pending Claims, 2 = All Reports

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sessionManager = (application as LostCampusApp).sessionManager
        if (!sessionManager.isAdmin) {
            Toast.makeText(this, "Akses ditolak. Anda bukan admin.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val name = sessionManager.getUserName()
        val email = sessionManager.getUserEmail()
        binding.tvAdminName.text = if (name.isNotBlank()) name else "Admin TemuUNRI"
        binding.tvAdminEmail.text = if (email.isNotBlank()) email else "admin@temuunri.test"

        setupToolbar()
        setupAdapters()
        setupListeners()
        setupObservers()

        adminViewModel.loadDashboard()
        loadTabContent()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarAdmin)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarAdmin.setNavigationOnClickListener {
            if (isTaskRoot) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                finish()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_admin_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_admin_logout -> {
                showLogoutConfirmationDialog()
                true
            }
            R.id.action_admin_public_view -> {
                startActivity(Intent(this, MainActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutConfirmationDialog() {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("Keluar dari Akun Admin")
            .setMessage("Apakah Anda yakin ingin keluar dari sesi Admin?")
            .setPositiveButton("Ya, Keluar") { _, _ ->
                authViewModel.logout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupAdapters() {
        reportAdapter = ReportAdapter(
            isAdmin = true,
            onItemClick = { report ->
                if (isFinishing || isDestroyed) return@ReportAdapter
                // Dialog tindakan admin untuk laporan
                val options = mutableListOf<String>()
                if (report.isPending) {
                    options.add("Setujui Laporan")
                    options.add("Tolak Laporan")
                }
                if (report.isProses) {
                    options.add("Takedown dari Beranda")
                }
                options.add("Hapus Permanen")

                AlertDialog.Builder(this)
                    .setTitle(report.judul ?: "Tindakan Laporan")
                    .setItems(options.toTypedArray()) { _, which ->
                        when (options[which]) {
                            "Setujui Laporan" -> adminViewModel.approveReport(report.id)
                            "Tolak Laporan" -> adminViewModel.rejectReport(report.id)
                            "Takedown dari Beranda" -> adminViewModel.takedownReport(report.id)
                            "Hapus Permanen" -> adminViewModel.deleteReport(report.id)
                        }
                    }
                    .show()
            },
            onDeleteClick = { report ->
                if (isFinishing || isDestroyed) return@ReportAdapter
                AlertDialog.Builder(this)
                    .setTitle("Hapus Laporan (Admin)")
                    .setMessage("Apakah Anda yakin ingin menghapus laporan \"${report.judul ?: ""}\" secara permanen?")
                    .setPositiveButton("Hapus") { _, _ ->
                        adminViewModel.deleteReport(report.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        claimAdapter = ClaimAdapter(
            isAdmin = true,
            isIncomingTab = true,
            onItemClick = { claim ->
                if (isFinishing || isDestroyed) return@ClaimAdapter
                AlertDialog.Builder(this)
                    .setTitle("Verifikasi Klaim Admin")
                    .setMessage("Barang: ${claim.laporan?.judul ?: ""}\nPengaju: ${claim.user?.name ?: ""}\n\nCiri Kepemilikan:\n${claim.description ?: "-"}")
                    .setPositiveButton("Setujui") { _, _ -> adminViewModel.approveClaim(claim.id) }
                    .setNegativeButton("Tolak") { _, _ -> adminViewModel.rejectClaim(claim.id) }
                    .setNeutralButton("Tutup", null)
                    .show()
            },
            onAcceptClick = { claim -> adminViewModel.approveClaim(claim.id) },
            onRejectClick = { claim -> adminViewModel.rejectClaim(claim.id) }
        )
    }

    private fun setupListeners() {
        binding.btnAdminLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }

        binding.btnAdminViewPublic.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        binding.tabLayoutAdmin.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTabIndex = tab?.position ?: 0
                loadTabContent()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadTabContent() {
        when (selectedTabIndex) {
            0 -> {
                binding.rvAdminList.layoutManager = LinearLayoutManager(this)
                binding.rvAdminList.adapter = reportAdapter
                adminViewModel.loadReports(status = "pending")
            }
            1 -> {
                binding.rvAdminList.layoutManager = LinearLayoutManager(this)
                binding.rvAdminList.adapter = claimAdapter
                adminViewModel.loadClaims(status = "pending")
            }
            2 -> {
                binding.rvAdminList.layoutManager = LinearLayoutManager(this)
                binding.rvAdminList.adapter = reportAdapter
                adminViewModel.loadReports(status = null) // all
            }
        }
    }

    private fun setupObservers() {
        adminViewModel.dashboardState.observe(this) { resource ->
            if (resource is Resource.Success && resource.data != null) {
                val data = resource.data
                binding.tvStatPending.text = data.pendingReports.toString()
                binding.tvStatProses.text = data.processReports.toString()
                binding.tvStatSelesai.text = data.completedReports.toString()
                binding.tvStatKlaim.text = data.pendingClaims.toString()
            }
        }

        adminViewModel.reportsState.observe(this) { resource ->
            if (selectedTabIndex == 0 || selectedTabIndex == 2) {
                when (resource) {
                    is Resource.Loading -> {
                        binding.pbAdminLoading.visibility = View.VISIBLE
                        binding.tvAdminEmpty.visibility = View.GONE
                    }
                    is Resource.Success -> {
                        binding.pbAdminLoading.visibility = View.GONE
                        val list = resource.data ?: emptyList()
                        reportAdapter.submitList(list)
                        binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                    is Resource.Error -> {
                        binding.pbAdminLoading.visibility = View.GONE
                        Toast.makeText(this, resource.message ?: "Gagal memuat laporan.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        adminViewModel.claimsState.observe(this) { resource ->
            if (selectedTabIndex == 1) {
                when (resource) {
                    is Resource.Loading -> {
                        binding.pbAdminLoading.visibility = View.VISIBLE
                        binding.tvAdminEmpty.visibility = View.GONE
                    }
                    is Resource.Success -> {
                        binding.pbAdminLoading.visibility = View.GONE
                        val list = resource.data ?: emptyList()
                        claimAdapter.submitList(list)
                        binding.tvAdminEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                    is Resource.Error -> {
                        binding.pbAdminLoading.visibility = View.GONE
                        Toast.makeText(this, resource.message ?: "Gagal memuat klaim.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        adminViewModel.actionState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, resource.message ?: "Tindakan berhasil diproses.", Toast.LENGTH_SHORT).show()
                    adminViewModel.loadDashboard()
                    loadTabContent()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Tindakan gagal diproses.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        authViewModel.logoutState.observe(this) { resource ->
            if (resource is Resource.Success) {
                Toast.makeText(this, "Berhasil keluar dari akun admin.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}

