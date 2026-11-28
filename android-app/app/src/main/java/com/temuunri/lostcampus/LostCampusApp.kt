package com.temuunri.lostcampus

import android.app.Application
import com.temuunri.lostcampus.data.network.ApiService
import com.temuunri.lostcampus.data.network.RetrofitClient
import com.temuunri.lostcampus.data.preferences.SessionManager
import com.temuunri.lostcampus.data.repository.*
import com.temuunri.lostcampus.utils.ChatNotificationHelper
import com.temuunri.lostcampus.utils.ThemeManager
import org.osmdroid.config.Configuration

class LostCampusApp : Application() {

    lateinit var sessionManager: SessionManager
        private set

    lateinit var apiService: ApiService
        private set

    lateinit var authRepository: AuthRepository
        private set

    lateinit var reportRepository: ReportRepository
        private set

    lateinit var claimRepository: ClaimRepository
        private set

    lateinit var chatRepository: ChatRepository
        private set

    lateinit var adminRepository: AdminRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        ThemeManager.applySavedTheme(this)

        // Wajib untuk OpenStreetMap (OSMDroid) agar tile peta selalu termuat
        Configuration.getInstance().userAgentValue = packageName

        // Channel notifikasi banner chat masuk
        ChatNotificationHelper.createNotificationChannel(this)

        sessionManager = SessionManager(applicationContext)
        apiService = RetrofitClient.getApiService(sessionManager)

        authRepository = AuthRepository(apiService, sessionManager)
        reportRepository = ReportRepository(apiService)
        claimRepository = ClaimRepository(apiService)
        chatRepository = ChatRepository(apiService)
        adminRepository = AdminRepository(apiService)
    }

    companion object {
        lateinit var instance: LostCampusApp
            private set
    }
}
