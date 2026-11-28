package com.temuunri.lostcampus.ui.claim

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temuunri.lostcampus.data.model.Claim
import com.temuunri.lostcampus.data.repository.ClaimRepository
import com.temuunri.lostcampus.utils.Resource
import kotlinx.coroutines.launch

class ClaimViewModel(private val claimRepository: ClaimRepository) : ViewModel() {

    private val _myClaimsState = MutableLiveData<Resource<List<Claim>>>()
    val myClaimsState: LiveData<Resource<List<Claim>>> = _myClaimsState

    private val _incomingClaimsState = MutableLiveData<Resource<List<Claim>>>()
    val incomingClaimsState: LiveData<Resource<List<Claim>>> = _incomingClaimsState

    private val _submitClaimState = MutableLiveData<Resource<Claim>>()
    val submitClaimState: LiveData<Resource<Claim>> = _submitClaimState

    private val _claimDetailState = MutableLiveData<Resource<Claim>>()
    val claimDetailState: LiveData<Resource<Claim>> = _claimDetailState

    private val _decisionState = MutableLiveData<Resource<Claim>>()
    val decisionState: LiveData<Resource<Claim>> = _decisionState

    fun loadMyClaims() {
        _myClaimsState.value = Resource.Loading()
        viewModelScope.launch {
            _myClaimsState.value = claimRepository.getMyClaims()
        }
    }

    fun loadIncomingClaims() {
        _incomingClaimsState.value = Resource.Loading()
        viewModelScope.launch {
            _incomingClaimsState.value = claimRepository.getIncomingClaims()
        }
    }

    fun submitClaim(reportId: Int, description: String) {
        _submitClaimState.value = Resource.Loading()
        viewModelScope.launch {
            _submitClaimState.value = claimRepository.submitClaim(reportId, description)
        }
    }

    fun loadClaimDetail(id: Int) {
        _claimDetailState.value = Resource.Loading()
        viewModelScope.launch {
            _claimDetailState.value = claimRepository.getClaimDetail(id)
        }
    }

    fun decideClaim(id: Int, decision: String) {
        _decisionState.value = Resource.Loading()
        viewModelScope.launch {
            _decisionState.value = claimRepository.decideClaim(id, decision)
        }
    }
}

