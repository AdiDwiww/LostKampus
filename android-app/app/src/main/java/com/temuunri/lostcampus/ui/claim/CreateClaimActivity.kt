package com.temuunri.lostcampus.ui.claim

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.databinding.ActivityCreateClaimBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.getParcelableExtraCompat

class CreateClaimActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateClaimBinding

    private val claimViewModel: ClaimViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var reportId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateClaimBinding.inflate(layoutInflater)
        setContentView(binding.root)

        reportId = intent.getIntExtra(Constants.EXTRA_REPORT_ID, -1)
        val report: Laporan? = intent.getParcelableExtraCompat<Laporan>(Constants.EXTRA_REPORT)

        if (report != null) {
            binding.tvClaimItemTitle.text = report.judul ?: "Barang Temuan"
            binding.tvClaimItemLocation.text = "Lokasi ditemukan: ${report.lokasi ?: "-"}"
        }

        setupToolbar()
        setupListeners()
        setupObservers()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupListeners() {
        binding.btnSubmitClaim.setOnClickListener {
            val description = binding.etClaimDescription.text?.toString()?.trim() ?: ""

            if (description.length < 10) {
                binding.tilClaimDescription.error = "Deskripsi ciri kepemilikan minimal 10 karakter"
                return@setOnClickListener
            } else {
                binding.tilClaimDescription.error = null
            }

            binding.tvErrorMessage.visibility = View.GONE
            claimViewModel.submitClaim(reportId, description)
        }
    }

    private fun setupObservers() {
        claimViewModel.submitClaimState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbLoading.visibility = View.VISIBLE
                    binding.btnSubmitClaim.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnSubmitClaim.isEnabled = true
                    Toast.makeText(this, resource.message ?: "Klaim berhasil diajukan!", Toast.LENGTH_LONG).show()
                    finish()
                }
                is Resource.Error -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnSubmitClaim.isEnabled = true
                    binding.tvErrorMessage.visibility = View.VISIBLE
                    binding.tvErrorMessage.text = resource.message ?: "Gagal mengajukan klaim."
                }
            }
        }
    }
}

