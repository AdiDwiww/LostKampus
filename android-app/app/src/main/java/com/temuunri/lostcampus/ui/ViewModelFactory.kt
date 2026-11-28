package com.temuunri.lostcampus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.ui.admin.AdminViewModel
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.ui.chat.ChatViewModel
import com.temuunri.lostcampus.ui.claim.ClaimViewModel
import com.temuunri.lostcampus.ui.report.ReportViewModel

class ViewModelFactory(private val app: LostCampusApp) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(app.authRepository) as T
            }
            modelClass.isAssignableFrom(ReportViewModel::class.java) -> {
                ReportViewModel(app.reportRepository) as T
            }
            modelClass.isAssignableFrom(ClaimViewModel::class.java) -> {
                ClaimViewModel(app.claimRepository) as T
            }
            modelClass.isAssignableFrom(ChatViewModel::class.java) -> {
                ChatViewModel(app.chatRepository) as T
            }
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> {
                AdminViewModel(app.adminRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

