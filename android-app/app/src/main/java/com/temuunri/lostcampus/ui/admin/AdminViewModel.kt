package com.temuunri.lostcampus.ui.admin

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temuunri.lostcampus.data.model.AdminDashboardData
import com.temuunri.lostcampus.data.model.Claim
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.data.repository.AdminRepository
import com.temuunri.lostcampus.utils.Resource
import kotlinx.coroutines.launch

class AdminViewModel(private val adminRepository: AdminRepository) : ViewModel() {

    private val _dashboardState = MutableLiveData<Resource<AdminDashboardData>>()
    val dashboardState: LiveData<Resource<AdminDashboardData>> = _dashboardState

    private val _reportsState = MutableLiveData<Resource<List<Laporan>>>()
    val reportsState: LiveData<Resource<List<Laporan>>> = _reportsState

    private val _claimsState = MutableLiveData<Resource<List<Claim>>>()
    val claimsState: LiveData<Resource<List<Claim>>> = _claimsState

    private val _actionState = MutableLiveData<Resource<Any>>()
    val actionState: LiveData<Resource<Any>> = _actionState

    fun loadDashboard() {
        _dashboardState.value = Resource.Loading()
        viewModelScope.launch {
            _dashboardState.value = adminRepository.getDashboard()
        }
    }

    fun loadReports(search: String? = null, status: String? = null) {
        _reportsState.value = Resource.Loading()
        viewModelScope.launch {
            _reportsState.value = adminRepository.getReports(search, status)
        }
    }

    fun loadClaims(status: String? = "pending") {
        _claimsState.value = Resource.Loading()
        viewModelScope.launch {
            _claimsState.value = adminRepository.getClaims(status)
        }
    }

    fun approveReport(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.approveReport(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal menyetujui laporan.")
            }
        }
    }

    fun rejectReport(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.rejectReport(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal menolak laporan.")
            }
        }
    }

    fun takedownReport(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.takedownReport(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal men-takedown laporan.")
            }
        }
    }

    fun deleteReport(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.deleteReport(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal menghapus laporan.")
            }
        }
    }

    fun approveClaim(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.approveClaim(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal menyetujui klaim.")
            }
        }
    }

    fun rejectClaim(id: Int) {
        _actionState.value = Resource.Loading()
        viewModelScope.launch {
            val result = adminRepository.rejectClaim(id)
            _actionState.value = if (result is Resource.Success) {
                Resource.Success((result.data ?: Unit) as Any, result.message)
            } else {
                Resource.Error(result.message ?: "Gagal menolak klaim.")
            }
        }
    }
}

