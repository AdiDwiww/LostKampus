package com.temuunri.lostcampus.ui.report

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.databinding.ActivityReportDetailBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.chat.ChatActivity
import com.temuunri.lostcampus.ui.chat.ChatViewModel
import com.temuunri.lostcampus.ui.claim.CreateClaimActivity
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.getParcelableExtraCompat
import com.temuunri.lostcampus.utils.toGlideImageModel

class ReportDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportDetailBinding

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private val chatViewModel: ChatViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var currentReportId: Int = -1
    private var currentReport: Laporan? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentReportId = intent.getIntExtra(Constants.EXTRA_REPORT_ID, -1)
        val parcelableReport: Laporan? = intent.getParcelableExtraCompat<Laporan>(Constants.EXTRA_REPORT)

        if (parcelableReport != null) {
            currentReport = parcelableReport
            displayReport(parcelableReport)
        }

        setupToolbar()
        setupListeners()
        setupObservers()

        if (currentReportId != -1) {
            reportViewModel.loadReportDetail(currentReportId)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_report_detail, menu)
        val deleteItem = menu?.findItem(R.id.action_delete)
        val sessionManager = (application as LostCampusApp).sessionManager
        val report = currentReport
        val isOwner = report?.isOwner == true || (sessionManager.getUserId() != -1 && sessionManager.getUserId() == report?.userId)
        val canDelete = isOwner || sessionManager.isAdmin
        deleteItem?.isVisible = canDelete
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_delete) {
            confirmDelete()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun displayReport(report: Laporan) {
        currentReport = report
        invalidateOptionsMenu()

        binding.tvDetailTitle.text = report.judul ?: "Barang Tanpa Judul"
        binding.tvDetailCategory.text = "Kategori: ${report.kategori ?: "-"}"
        binding.tvDetailLocation.text = report.lokasi ?: "-"
        binding.tvDetailDate.text = report.tanggalKejadian ?: "-"
        binding.tvDetailDescription.text = report.deskripsi ?: "-"

        // Type Badge
        if (report.isHilang) {
            binding.tvDetailType.text = "Barang Hilang"
            binding.tvDetailType.setBackgroundResource(R.drawable.bg_badge_hilang)
            binding.tvDetailType.setTextColor(ContextCompat.getColor(this, R.color.tipe_hilang))
        } else {
            binding.tvDetailType.text = "Barang Temuan"
            binding.tvDetailType.setBackgroundResource(R.drawable.bg_badge_penemuan)
            binding.tvDetailType.setTextColor(ContextCompat.getColor(this, R.color.tipe_penemuan))
        }

        // Status Badge
        when (report.status?.lowercase() ?: "proses") {
            "pending" -> {
                binding.tvDetailStatus.visibility = View.VISIBLE
                binding.tvDetailStatus.text = "Menunggu Persetujuan"
                binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_badge_pending)
                binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending))
            }
            "proses" -> {
                val sessionManager = (application as LostCampusApp).sessionManager
                val isOwner = report.isOwner || (sessionManager.getUserId() != -1 && sessionManager.getUserId() == report.userId)
                if (isOwner) {
                    binding.tvDetailStatus.visibility = View.VISIBLE
                    binding.tvDetailStatus.text = "Terupload"
                    binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_badge_proses)
                    binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.status_proses))
                } else {
                    binding.tvDetailStatus.visibility = View.GONE
                }
            }
            "selesai" -> {
                binding.tvDetailStatus.visibility = View.VISIBLE
                binding.tvDetailStatus.text = "Selesai"
                binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_badge_selesai)
                binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.status_selesai))
            }
            "ditolak" -> {
                binding.tvDetailStatus.visibility = View.VISIBLE
                binding.tvDetailStatus.text = "Ditolak Admin"
                binding.tvDetailStatus.setBackgroundResource(R.drawable.bg_badge_ditolak)
                binding.tvDetailStatus.setTextColor(ContextCompat.getColor(this, R.color.status_ditolak))
            }
        }

        // Foto Barang (4:5 aspect ratio)
        val fotoModel = report.fotoUrl.toGlideImageModel()
        if (fotoModel != null) {
            Glide.with(this)
                .load(fotoModel)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(binding.ivDetailPhoto)
        } else {
            binding.ivDetailPhoto.setImageResource(R.drawable.ic_image)
        }

        // Pelapor Info
        val reporter = report.user
        binding.tvReporterName.text = reporter?.name ?: "Mahasiswa UNRI"
        val nimText = if (!reporter?.nim.isNullOrBlank()) "NIM: ${reporter?.nim}" else "NIM: -"
        val prodiText = if (!reporter?.programStudi.isNullOrBlank()) " • ${reporter?.programStudi}" else ""
        binding.tvReporterNim.text = "$nimText$prodiText"

        val reporterAvatarModel = reporter?.fotoProfilUrl.toGlideImageModel()
        if (reporterAvatarModel != null) {
            Glide.with(this)
                .load(reporterAvatarModel)
                .circleCrop()
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(binding.ivReporterAvatar)
        } else {
            binding.ivReporterAvatar.setImageResource(R.drawable.ic_profile)
        }

        // Logika Tombol Aksi
        val sessionManager = (application as LostCampusApp).sessionManager
        val isOwner = report.isOwner || (sessionManager.getUserId() != -1 && sessionManager.getUserId() == report.userId)

        if (isOwner) {
            // Pemilik laporan
            binding.btnChatReporter.visibility = View.GONE
            binding.btnClaimItem.visibility = View.GONE

            if (report.isHilang && report.isProses) {
                binding.layoutMainActions.visibility = View.VISIBLE
                binding.btnMarkAsFound.visibility = View.VISIBLE
            } else {
                binding.layoutMainActions.visibility = View.GONE
                binding.btnMarkAsFound.visibility = View.GONE
            }

            val canEdit = report.isPending
            val canDelete = report.isPending || report.isProses || sessionManager.isAdmin

            binding.btnEditReport.visibility = if (canEdit) View.VISIBLE else View.GONE
            binding.btnDeleteReport.visibility = if (canDelete) View.VISIBLE else View.GONE
            binding.btnDeleteReport.text = "Hapus Laporan"
            binding.layoutOwnerActions.visibility = if (canEdit || canDelete) View.VISIBLE else View.GONE
            binding.bottomActionBar.visibility = if (binding.layoutMainActions.visibility == View.VISIBLE || binding.layoutOwnerActions.visibility == View.VISIBLE) View.VISIBLE else View.GONE

        } else {
            // Bukan pemilik
            binding.btnMarkAsFound.visibility = View.GONE
            binding.btnEditReport.visibility = View.GONE

            if (report.isProses) {
                binding.layoutMainActions.visibility = View.VISIBLE
                binding.btnChatReporter.visibility = View.VISIBLE

                if (report.isPenemuan) {
                    binding.btnClaimItem.visibility = View.VISIBLE
                    if (report.hasClaimed) {
                        binding.btnClaimItem.text = "Sudah Diklaim (${report.claimStatus})"
                        binding.btnClaimItem.isEnabled = false
                    } else {
                        binding.btnClaimItem.text = "Ajukan Klaim"
                        binding.btnClaimItem.isEnabled = true
                    }
                } else {
                    binding.btnClaimItem.visibility = View.GONE
                }
            } else {
                binding.layoutMainActions.visibility = View.GONE
                binding.btnChatReporter.visibility = View.GONE
                binding.btnClaimItem.visibility = View.GONE
            }

            if (sessionManager.isAdmin) {
                binding.btnDeleteReport.visibility = View.VISIBLE
                binding.btnDeleteReport.text = "Hapus Postingan (Admin)"
                binding.layoutOwnerActions.visibility = View.VISIBLE
            } else {
                binding.btnDeleteReport.visibility = View.GONE
                binding.layoutOwnerActions.visibility = View.GONE
            }

            binding.bottomActionBar.visibility = if (binding.layoutMainActions.visibility == View.VISIBLE || binding.layoutOwnerActions.visibility == View.VISIBLE) View.VISIBLE else View.GONE
        }
    }

    private fun setupListeners() {
        binding.btnEditReport.setOnClickListener {
            val report = currentReport ?: return@setOnClickListener
            val intent = Intent(this, EditReportActivity::class.java)
            intent.putExtra(Constants.EXTRA_REPORT_ID, report.id)
            intent.putExtra(Constants.EXTRA_REPORT, report)
            startActivity(intent)
        }

        binding.btnChatReporter.setOnClickListener {
            val report = currentReport ?: return@setOnClickListener
            chatViewModel.startConversation(report.id)
        }

        binding.btnClaimItem.setOnClickListener {
            val report = currentReport ?: return@setOnClickListener
            val intent = Intent(this, CreateClaimActivity::class.java)
            intent.putExtra(Constants.EXTRA_REPORT_ID, report.id)
            intent.putExtra(Constants.EXTRA_REPORT, report)
            startActivity(intent)
        }

        binding.btnMarkAsFound.setOnClickListener {
            val report = currentReport ?: return@setOnClickListener
            if (isFinishing || isDestroyed) return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("Tandai Barang Ditemukan")
                .setMessage("Apakah barang hilang ini sudah Anda temukan kembali? Status laporan akan diubah menjadi Selesai.")
                .setPositiveButton("Ya, Sudah Ditemukan") { _, _ ->
                    reportViewModel.markAsFound(report.id)
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.btnDeleteReport.setOnClickListener {
            confirmDelete()
        }
    }

    private fun confirmDelete() {
        val report = currentReport ?: return
        if (isFinishing || isDestroyed) return
        val sessionManager = (application as LostCampusApp).sessionManager
        val title = if (sessionManager.isAdmin) "Hapus Postingan (Admin)" else "Hapus Laporan"
        val message = if (sessionManager.isAdmin)
            "Sebagai Petugas Kampus/Admin, apakah Anda yakin ingin menghapus postingan \"${report.judul ?: ""}\"?"
        else
            "Apakah Anda yakin ingin menghapus laporan ini secara permanen?"

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Hapus") { _, _ ->
                reportViewModel.deleteReport(report.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupObservers() {
        reportViewModel.reportDetailState.observe(this) { resource ->
            if (resource is Resource.Success && resource.data != null) {
                displayReport(resource.data)
            }
        }

        reportViewModel.markFoundState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, resource.message ?: "Laporan berhasil ditandai selesai!", Toast.LENGTH_SHORT).show()
                    reportViewModel.loadReportDetail(currentReportId)
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal menandai laporan.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        reportViewModel.deleteReportState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, "Laporan berhasil dihapus.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal menghapus laporan.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        chatViewModel.startChatState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val conversation = resource.data
                    if (conversation != null) {
                        val intent = Intent(this, ChatActivity::class.java)
                        intent.putExtra(Constants.EXTRA_CONVERSATION_ID, conversation.id)
                        intent.putExtra(Constants.EXTRA_OTHER_USER_NAME, conversation.otherUser?.name)
                        startActivity(intent)
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal membuka chat.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
