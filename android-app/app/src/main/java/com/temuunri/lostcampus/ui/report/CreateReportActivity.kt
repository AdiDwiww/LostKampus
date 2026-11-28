package com.temuunri.lostcampus.ui.report

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.databinding.ActivityCreateReportBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.ImageUtils
import com.temuunri.lostcampus.utils.Resource
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CreateReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateReportBinding

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var selectedPhotoFile: File? = null
    private val calendar = Calendar.getInstance()

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val croppedFile = ImageUtils.uriToFileWith4by5Crop(this, uri)
            if (croppedFile != null) {
                selectedPhotoFile = croppedFile
                binding.ivPreviewPhoto.visibility = View.VISIBLE
                binding.layoutPickPhotoPlaceholder.visibility = View.GONE
                Glide.with(this)
                    .load(croppedFile)
                    .into(binding.ivPreviewPhoto)
            } else {
                Toast.makeText(this, "Gagal memproses gambar.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupCategoryDropdown(Constants.DEFAULT_CATEGORIES)
        setupListeners()
        setupObservers()

        reportViewModel.loadCategories()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupCategoryDropdown(categories: List<String>) {
        val adapter = ArrayAdapter(this, R.layout.item_dropdown_category, categories)
        binding.actCategory.setAdapter(adapter)

        binding.actCategory.setOnClickListener {
            binding.actCategory.showDropDown()
        }
        binding.actCategory.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.actCategory.showDropDown()
            }
        }
        binding.tilCategory.setEndIconOnClickListener {
            binding.actCategory.showDropDown()
        }
    }

    private fun setupListeners() {
        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        binding.cardPickPhoto.setOnClickListener {
            photoPickerLauncher.launch("image/*")
        }

        binding.btnSubmitReport.setOnClickListener {
            submitReport()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.etDate.setText(format.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submitReport() {
        val judul = binding.etTitle.text?.toString()?.trim() ?: ""
        val tipe = if (binding.rbLost.isChecked) "hilang" else "penemuan"
        val kategori = binding.actCategory.text?.toString()?.trim() ?: ""
        val lokasi = binding.etLocation.text?.toString()?.trim() ?: ""
        val tanggal = binding.etDate.text?.toString()?.trim() ?: ""
        val deskripsi = binding.etDescription.text?.toString()?.trim() ?: ""

        if (judul.isEmpty()) {
            binding.tilTitle.error = "Nama barang wajib diisi"
            return
        } else binding.tilTitle.error = null

        if (kategori.isEmpty()) {
            binding.tilCategory.error = "Kategori wajib dipilih"
            return
        } else binding.tilCategory.error = null

        if (lokasi.isEmpty()) {
            binding.tilLocation.error = "Lokasi kejadian wajib diisi"
            return
        } else binding.tilLocation.error = null

        if (tanggal.isEmpty()) {
            binding.tilDate.error = "Tanggal wajib diisi"
            return
        } else binding.tilDate.error = null

        if (deskripsi.isEmpty()) {
            binding.tilDescription.error = "Deskripsi barang wajib diisi"
            return
        } else binding.tilDescription.error = null

        val parts = mutableMapOf<String, RequestBody>()
        parts["judul"] = judul.toRequestBody("text/plain".toMediaTypeOrNull())
        parts["tipe"] = tipe.toRequestBody("text/plain".toMediaTypeOrNull())
        parts["kategori"] = kategori.toRequestBody("text/plain".toMediaTypeOrNull())
        parts["lokasi"] = lokasi.toRequestBody("text/plain".toMediaTypeOrNull())
        parts["tanggal_kejadian"] = tanggal.toRequestBody("text/plain".toMediaTypeOrNull())
        parts["deskripsi"] = deskripsi.toRequestBody("text/plain".toMediaTypeOrNull())

        var photoPart: MultipartBody.Part? = null
        selectedPhotoFile?.let { file ->
            photoPart = ImageUtils.fileToMultipart(file, "foto")
        }

        binding.tvErrorMessage.visibility = View.GONE
        reportViewModel.createReport(parts, photoPart)
    }

    private fun setupObservers() {
        reportViewModel.categoriesState.observe(this) { resource ->
            if (resource is Resource.Success && !resource.data.isNullOrEmpty()) {
                val categoryNames = resource.data.map { it.name }
                setupCategoryDropdown(categoryNames)
            }
        }

        reportViewModel.createReportState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbLoading.visibility = View.VISIBLE
                    binding.btnSubmitReport.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnSubmitReport.isEnabled = true

                    if (!isFinishing && !isDestroyed) {
                        androidx.appcompat.app.AlertDialog.Builder(this)
                            .setTitle("Laporan Berhasil Diajukan! 📋")
                            .setMessage("Laporan Anda telah berhasil dikirim dan saat ini berstatus \"Menunggu Persetujuan Admin\".\n\nPetugas Kampus akan memverifikasi isi laporan sebelum ditayangkan secara publik di Beranda LOSTCAMPUS.")
                            .setIcon(R.drawable.ic_lostcampus_logo)
                            .setCancelable(false)
                            .setPositiveButton("Lihat Laporan Saya") { _, _ ->
                                val intent = Intent(this, MyReportsActivity::class.java)
                                intent.putExtra(Constants.EXTRA_FILTER_STATUS, "pending")
                                startActivity(intent)
                                finish()
                            }
                            .setNegativeButton("Kembali ke Beranda") { _, _ ->
                                finish()
                            }
                            .show()
                    } else {
                        finish()
                    }
                }
                is Resource.Error -> {
                    binding.pbLoading.visibility = View.GONE
                    binding.btnSubmitReport.isEnabled = true
                    binding.tvErrorMessage.visibility = View.VISIBLE
                    binding.tvErrorMessage.text = resource.message ?: "Gagal membuat laporan."
                }
            }
        }
    }
}

