package com.temuunri.lostcampus.ui.report

import android.app.DatePickerDialog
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
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.databinding.ActivityEditReportBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.ImageUtils
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.getParcelableExtraCompat
import com.temuunri.lostcampus.utils.toGlideImageModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditReportBinding

    private val reportViewModel: ReportViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var reportId: Int = -1
    private var selectedPhotoFile: File? = null
    private val calendar = Calendar.getInstance()

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val croppedFile = ImageUtils.uriToFileWith4by5Crop(this, uri)
            if (croppedFile != null) {
                selectedPhotoFile = croppedFile
                binding.ivEditPreviewPhoto.visibility = View.VISIBLE
                binding.layoutEditPhotoPlaceholder.visibility = View.GONE
                Glide.with(this)
                    .load(croppedFile)
                    .into(binding.ivEditPreviewPhoto)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        reportId = intent.getIntExtra(Constants.EXTRA_REPORT_ID, -1)
        val report: Laporan? = intent.getParcelableExtraCompat<Laporan>(Constants.EXTRA_REPORT)

        setupToolbar()
        setupCategoryDropdown(Constants.DEFAULT_CATEGORIES)
        setupListeners()
        setupObservers()

        reportViewModel.loadCategories()

        if (report != null) {
            populateData(report)
        } else if (reportId != -1) {
            reportViewModel.loadReportDetail(reportId)
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarEditReport)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarEditReport.setNavigationOnClickListener { finish() }
    }

    private fun setupCategoryDropdown(categories: List<String>) {
        val adapter = ArrayAdapter(this, R.layout.item_dropdown_category, categories)
        binding.actEditCategory.setAdapter(adapter)

        binding.actEditCategory.setOnClickListener {
            binding.actEditCategory.showDropDown()
        }
        binding.actEditCategory.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.actEditCategory.showDropDown()
            }
        }
        binding.tilEditCategory.setEndIconOnClickListener {
            binding.actEditCategory.showDropDown()
        }
    }

    private fun populateData(report: Laporan) {
        if (report.isHilang) {
            binding.rbEditLost.isChecked = true
        } else {
            binding.rbEditFound.isChecked = true
        }

        binding.etEditTitle.setText(report.judul ?: "")
        binding.actEditCategory.setText(report.kategori ?: "", false)
        binding.etEditLocation.setText(report.lokasi ?: "")
        binding.etEditDate.setText(report.tanggalKejadian ?: "")
        binding.etEditDescription.setText(report.deskripsi ?: "")

        val fotoModel = report.fotoUrl.toGlideImageModel()
        if (fotoModel != null) {
            binding.ivEditPreviewPhoto.visibility = View.VISIBLE
            binding.layoutEditPhotoPlaceholder.visibility = View.GONE
            Glide.with(this)
                .load(fotoModel)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image)
                .into(binding.ivEditPreviewPhoto)
        } else {
            binding.ivEditPreviewPhoto.visibility = View.GONE
            binding.layoutEditPhotoPlaceholder.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        binding.etEditDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    binding.etEditDate.setText(format.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.cardEditPickPhoto.setOnClickListener {
            photoPickerLauncher.launch("image/*")
        }

        binding.btnUpdateReport.setOnClickListener {
            submitUpdate()
        }
    }

    private fun submitUpdate() {
        val judul = binding.etEditTitle.text?.toString()?.trim() ?: ""
        val tipe = if (binding.rbEditLost.isChecked) "hilang" else "penemuan"
        val kategori = binding.actEditCategory.text?.toString()?.trim() ?: ""
        val lokasi = binding.etEditLocation.text?.toString()?.trim() ?: ""
        val tanggal = binding.etEditDate.text?.toString()?.trim() ?: ""
        val deskripsi = binding.etEditDescription.text?.toString()?.trim() ?: ""

        if (judul.isEmpty()) {
            binding.tilEditTitle.error = "Nama barang wajib diisi"
            return
        }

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

        binding.tvEditErrorMessage.visibility = View.GONE
        reportViewModel.updateReport(reportId, parts, photoPart)
    }

    private fun setupObservers() {
        reportViewModel.categoriesState.observe(this) { resource ->
            if (resource is Resource.Success && !resource.data.isNullOrEmpty()) {
                val categoryNames = resource.data.map { it.name }
                setupCategoryDropdown(categoryNames)
            }
        }

        reportViewModel.reportDetailState.observe(this) { resource ->
            if (resource is Resource.Success && resource.data != null) {
                populateData(resource.data)
            }
        }

        reportViewModel.updateReportState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.pbEditLoading.visibility = View.VISIBLE
                    binding.btnUpdateReport.isEnabled = false
                }
                is Resource.Success -> {
                    binding.pbEditLoading.visibility = View.GONE
                    binding.btnUpdateReport.isEnabled = true
                    Toast.makeText(this, resource.message ?: "Laporan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    binding.pbEditLoading.visibility = View.GONE
                    binding.btnUpdateReport.isEnabled = true
                    binding.tvEditErrorMessage.visibility = View.VISIBLE
                    binding.tvEditErrorMessage.text = resource.message ?: "Gagal memperbarui laporan."
                }
            }
        }
    }
}

