package com.temuunri.lostcampus.ui.report

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.adapter.ReportAdapter
import com.temuunri.lostcampus.databinding.ActivityMyReportsBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource

class MyReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyReportsBinding

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private lateinit var reportAdapter: ReportAdapter
    private var selectedStatus: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val initialStatus = intent.getStringExtra(Constants.EXTRA_FILTER_STATUS)
        selectedStatus = initialStatus

        setupRecyclerView()
        setupListeners()
        setupObservers()

        // Atur chip yang aktif sesuai Intent extra
        when (initialStatus) {
            "pending" -> binding.chipPending.isChecked = true
            "proses" -> binding.chipProcess.isChecked = true
            "selesai" -> binding.chipCompleted.isChecked = true
            "Ditolak", "ditolak" -> binding.chipRejected.isChecked = true
            else -> binding.chipAll.isChecked = true
        }

        fetchReports()
    }

    override fun onResume() {
        super.onResume()
        fetchReports()
    }

    private fun setupRecyclerView() {
        val sessionManager = (application as LostCampusApp).sessionManager
        reportAdapter = ReportAdapter(
            currentUserId = sessionManager.getUserId(),
            isAdmin = sessionManager.isAdmin,
            isMyReports = true,
            onItemClick = { report ->
                val intent = Intent(this, ReportDetailActivity::class.java)
                intent.putExtra(Constants.EXTRA_REPORT_ID, report.id)
                intent.putExtra(Constants.EXTRA_REPORT, report)
                startActivity(intent)
            },
            onDeleteClick = { report ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Laporan")
                    .setMessage("Apakah Anda yakin ingin menghapus laporan \"${report.judul ?: ""}\"?")
                    .setPositiveButton("Hapus") { _, _ ->
                        reportViewModel.deleteReport(report.id)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvMyReports.apply {
            layoutManager = LinearLayoutManager(this@MyReportsActivity)
            adapter = reportAdapter
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnCreateReport.setOnClickListener {
            startActivity(Intent(this, CreateReportActivity::class.java))
        }

        binding.btnEmptyCreateReport.setOnClickListener {
            startActivity(Intent(this, CreateReportActivity::class.java))
        }

        binding.swipeRefresh.setOnRefreshListener {
            fetchReports()
        }

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedStatus = when {
                checkedIds.contains(R.id.chipPending) -> "pending"
                checkedIds.contains(R.id.chipProcess) -> "proses"
                checkedIds.contains(R.id.chipCompleted) -> "selesai"
                checkedIds.contains(R.id.chipRejected) -> "Ditolak"
                else -> null
            }
            fetchReports()
        }
    }

    private fun fetchReports() {
        reportViewModel.loadUserHistoryReports(status = selectedStatus)
    }

    private fun setupObservers() {
        reportViewModel.userHistoryReportsState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.pbLoading.visibility = View.VISIBLE
                    }
                    binding.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.pbLoading.visibility = View.GONE

                    val list = resource.data ?: emptyList()
                    reportAdapter.submitList(list)

                    if (list.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvMyReports.visibility = View.GONE

                        when (selectedStatus) {
                            "pending" -> {
                                binding.tvEmptyTitle.text = "Tidak Ada Laporan Menunggu"
                                binding.tvEmptyDesc.text = "Anda tidak memiliki laporan yang sedang menunggu verifikasi Admin."
                            }
                            "proses" -> {
                                binding.tvEmptyTitle.text = "Tidak Ada Laporan Terupload"
                                binding.tvEmptyDesc.text = "Tidak ada laporan Anda yang sedang aktif terupload di sistem."
                            }
                            "selesai" -> {
                                binding.tvEmptyTitle.text = "Belum Ada Laporan Selesai"
                                binding.tvEmptyDesc.text = "Belum ada barang yang berhasil dikembalikan / selesai."
                            }
                            else -> {
                                binding.tvEmptyTitle.text = "Belum Ada Laporan"
                                binding.tvEmptyDesc.text = "Anda belum membuat laporan kehilangan atau penemuan barang."
                            }
                        }
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvMyReports.visibility = View.VISIBLE
                    }
                }
                is Resource.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.pbLoading.visibility = View.GONE
                    Toast.makeText(this, resource.message ?: "Gagal memuat laporan.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        reportViewModel.deleteReportState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, resource.message ?: "Laporan berhasil dihapus.", Toast.LENGTH_SHORT).show()
                    fetchReports()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal menghapus laporan.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
