package com.temuunri.lostcampus.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temuunri.lostcampus.data.model.AuthData
import com.temuunri.lostcampus.data.model.User
import com.temuunri.lostcampus.data.repository.AuthRepository
import com.temuunri.lostcampus.utils.Resource
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableLiveData<Resource<AuthData>>()
    val loginState: LiveData<Resource<AuthData>> = _loginState

    private val _registerState = MutableLiveData<Resource<AuthData>>()
    val registerState: LiveData<Resource<AuthData>> = _registerState

    private val _profileState = MutableLiveData<Resource<User>>()
    val profileState: LiveData<Resource<User>> = _profileState

    private val _logoutState = MutableLiveData<Resource<Unit>>()
    val logoutState: LiveData<Resource<Unit>> = _logoutState

    fun login(email: String, pass: String) {
        _loginState.value = Resource.Loading()
        viewModelScope.launch {
            _loginState.value = authRepository.login(email, pass)
        }
    }

    fun register(
        name: String,
        email: String,
        pass: String,
        passConf: String,
        nim: String,
        fakultas: String,
        prodi: String,
        noHp: String
    ) {
        _registerState.value = Resource.Loading()
        viewModelScope.launch {
            _registerState.value = authRepository.register(
                name, email, pass, passConf, nim, fakultas, prodi, noHp
            )
        }
    }

    fun getProfile() {
        _profileState.value = Resource.Loading()
        viewModelScope.launch {
            _profileState.value = authRepository.getProfile()
        }
    }

    fun updateProfile(parts: Map<String, RequestBody>, foto: MultipartBody.Part?) {
        _profileState.value = Resource.Loading()
        viewModelScope.launch {
            _profileState.value = authRepository.updateProfile(parts, foto)
        }
    }

    fun logout() {
        _logoutState.value = Resource.Loading()
        viewModelScope.launch {
            _logoutState.value = authRepository.logout()
        }
    }
}

