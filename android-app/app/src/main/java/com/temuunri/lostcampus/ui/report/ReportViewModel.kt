package com.temuunri.lostcampus.ui.report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temuunri.lostcampus.data.model.Category
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.data.model.UserDashboardData
import com.temuunri.lostcampus.data.repository.ReportRepository
import com.temuunri.lostcampus.utils.Resource
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

class ReportViewModel(private val reportRepository: ReportRepository) : ViewModel() {

    private val _reportsState = MutableLiveData<Resource<List<Laporan>>>()
    val reportsState: LiveData<Resource<List<Laporan>>> = _reportsState

    private val _reportDetailState = MutableLiveData<Resource<Laporan>>()
    val reportDetailState: LiveData<Resource<Laporan>> = _reportDetailState

    private val _createReportState = MutableLiveData<Resource<Laporan>>()
    val createReportState: LiveData<Resource<Laporan>> = _createReportState

    private val _updateReportState = MutableLiveData<Resource<Laporan>>()
    val updateReportState: LiveData<Resource<Laporan>> = _updateReportState

    private val _deleteReportState = MutableLiveData<Resource<Unit>>()
    val deleteReportState: LiveData<Resource<Unit>> = _deleteReportState

    private val _markFoundState = MutableLiveData<Resource<Laporan>>()
    val markFoundState: LiveData<Resource<Laporan>> = _markFoundState

    private val _categoriesState = MutableLiveData<Resource<List<Category>>>()
    val categoriesState: LiveData<Resource<List<Category>>> = _categoriesState

    private val _userDashboardState = MutableLiveData<Resource<UserDashboardData>>()
    val userDashboardState: LiveData<Resource<UserDashboardData>> = _userDashboardState

    private val _userHistoryReportsState = MutableLiveData<Resource<List<Laporan>>>()
    val userHistoryReportsState: LiveData<Resource<List<Laporan>>> = _userHistoryReportsState

    fun loadUserDashboard() {
        viewModelScope.launch {
            _userDashboardState.value = reportRepository.getUserDashboard()
        }
    }

    fun loadUserHistoryReports(status: String? = null, tipe: String? = null) {
        _userHistoryReportsState.value = Resource.Loading()
        viewModelScope.launch {
            _userHistoryReportsState.value = reportRepository.getUserHistoryReports(status, tipe)
        }
    }

    fun loadReports(
        search: String? = null,
        tipe: String? = null,
        kategori: String? = null,
        status: String? = "proses"
    ) {
        _reportsState.value = Resource.Loading()
        viewModelScope.launch {
            _reportsState.value = reportRepository.getReports(search, tipe, kategori, status)
        }
    }

    fun loadReportDetail(id: Int) {
        _reportDetailState.value = Resource.Loading()
        viewModelScope.launch {
            _reportDetailState.value = reportRepository.getReportDetail(id)
        }
    }

    fun createReport(parts: Map<String, RequestBody>, foto: MultipartBody.Part?) {
        _createReportState.value = Resource.Loading()
        viewModelScope.launch {
            _createReportState.value = reportRepository.createReport(parts, foto)
        }
    }

    fun updateReport(id: Int, parts: Map<String, RequestBody>, foto: MultipartBody.Part?) {
        _updateReportState.value = Resource.Loading()
        viewModelScope.launch {
            _updateReportState.value = reportRepository.updateReport(id, parts, foto)
        }
    }

    fun deleteReport(id: Int) {
        _deleteReportState.value = Resource.Loading()
        viewModelScope.launch {
            _deleteReportState.value = reportRepository.deleteReport(id)
        }
    }

    fun markAsFound(id: Int) {
        _markFoundState.value = Resource.Loading()
        viewModelScope.launch {
            _markFoundState.value = reportRepository.markAsFound(id)
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            _categoriesState.value = reportRepository.getCategories()
        }
    }
}

