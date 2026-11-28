package com.temuunri.lostcampus.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.LatestUnread
import com.temuunri.lostcampus.databinding.ActivityMainBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.ui.auth.AuthViewModel
import com.temuunri.lostcampus.ui.chat.ChatActivity
import com.temuunri.lostcampus.ui.chat.ChatFragment
import com.temuunri.lostcampus.ui.chat.ChatViewModel
import com.temuunri.lostcampus.ui.claim.ClaimsFragment
import com.temuunri.lostcampus.ui.home.HomeFragment
import com.temuunri.lostcampus.ui.profile.ProfileFragment
import com.temuunri.lostcampus.ui.report.CreateReportActivity
import com.temuunri.lostcampus.utils.ChatNotificationHelper
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val authViewModel: AuthViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private val chatViewModel: ChatViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private var lastKnownUnreadCount = 0
    private var currentBannerUnread: LatestUnread? = null

    private val unreadHandler = Handler(Looper.getMainLooper())
    private val bannerHideHandler = Handler(Looper.getMainLooper())

    private val unreadPollRunnable = object : Runnable {
        override fun run() {
            chatViewModel.loadUnreadSummary()
            unreadHandler.postDelayed(this, 5000)
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Ditangani otomatis oleh sistem */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestNotificationPermissionIfNeeded()

        // Sinkronisasi data user & id di SessionManager
        authViewModel.getProfile()

        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), "HOME")
        }

        setupNavigation()
        setupInAppBanner()
        observeUnreadSummary()
    }

    override fun onResume() {
        super.onResume()
        chatViewModel.loadUnreadSummary()
        unreadHandler.removeCallbacks(unreadPollRunnable)
        unreadHandler.postDelayed(unreadPollRunnable, 5000)
    }

    override fun onPause() {
        super.onPause()
        unreadHandler.removeCallbacks(unreadPollRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        unreadHandler.removeCallbacksAndMessages(null)
        bannerHideHandler.removeCallbacksAndMessages(null)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun setupNavigation() {
        // Pastikan background bawaan Material tidak menimpa efek Liquid Glass dock
        binding.bottomNavigationView.background = null
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    loadFragment(HomeFragment(), "HOME")
                    true
                }
                R.id.navigation_claims -> {
                    loadFragment(ClaimsFragment(), "CLAIMS")
                    true
                }
                R.id.navigation_chat -> {
                    loadFragment(ChatFragment(), "CHAT")
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(ProfileFragment(), "PROFILE")
                    true
                }
                else -> false
            }
        }

        binding.fabCreateReport.setOnClickListener {
            startActivity(Intent(this, CreateReportActivity::class.java))
        }
    }

    private fun setupInAppBanner() {
        binding.cardInAppNotifBanner.setOnClickListener {
            val latest = currentBannerUnread ?: return@setOnClickListener
            hideInAppBanner()
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra(Constants.EXTRA_CONVERSATION_ID, latest.conversationId)
                putExtra(Constants.EXTRA_OTHER_USER_NAME, latest.senderName)
            }
            startActivity(intent)
        }

        binding.ivCloseNotifBanner.setOnClickListener {
            hideInAppBanner()
        }
    }

    private fun observeUnreadSummary() {
        chatViewModel.unreadSummaryState.observe(this) { resource ->
            if (resource is Resource.Success && resource.data != null) {
                val summary = resource.data
                updateChatBadge(summary.totalUnread)

                val latest = summary.latestUnread
                if (latest != null && summary.totalUnread > 0) {
                    val isBrandNew = ChatNotificationHelper.lastNotifiedMessageId != -1 &&
                        latest.messageId > ChatNotificationHelper.lastNotifiedMessageId

                    if (ChatNotificationHelper.lastNotifiedMessageId == -1) {
                        // Inisialisasi awal saat baru buka aplikasi
                        ChatNotificationHelper.lastNotifiedMessageId = latest.messageId
                        if (summary.totalUnread > 0) {
                            showInAppBanner(latest)
                        }
                    } else if (isBrandNew) {
                        ChatNotificationHelper.lastNotifiedMessageId = latest.messageId
                        showInAppBanner(latest)
                        ChatNotificationHelper.showIncomingMessageNotification(this, latest)
                    }
                }
            }
        }
    }

    private fun updateChatBadge(count: Int) {
        val badge = binding.bottomNavigationView.getOrCreateBadge(R.id.navigation_chat)
        if (count > 0) {
            badge.isVisible = true
            badge.backgroundColor = ContextCompat.getColor(this, R.color.badge_unread)
            badge.badgeTextColor = ContextCompat.getColor(this, R.color.white)
            badge.maxCharacterCount = 3
            badge.number = count

            // Animasi bounce halus saat jumlah pesan belum dibaca bertambah
            if (count > lastKnownUnreadCount) {
                val chatItemView = binding.bottomNavigationView.findViewById<View>(R.id.navigation_chat)
                chatItemView?.animate()
                    ?.scaleX(1.18f)
                    ?.scaleY(1.18f)
                    ?.setDuration(160)
                    ?.withEndAction {
                        chatItemView.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(220)
                            .setInterpolator(OvershootInterpolator(2.2f))
                            .start()
                    }
                    ?.start()
            }
        } else {
            badge.clearNumber()
            badge.isVisible = false
        }
        lastKnownUnreadCount = count
    }

    private fun showInAppBanner(latest: LatestUnread) {
        currentBannerUnread = latest
        binding.tvNotifTitle.text = "Pesan baru dari ${latest.senderName}"
        binding.tvNotifBody.text = latest.preview

        val banner = binding.cardInAppNotifBanner
        bannerHideHandler.removeCallbacksAndMessages(null)
        banner.visibility = View.VISIBLE
        banner.translationY = -160f
        banner.alpha = 0f
        banner.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(320)
            .setInterpolator(OvershootInterpolator(1.1f))
            .start()

        bannerHideHandler.postDelayed({ hideInAppBanner() }, 4500)
    }

    private fun hideInAppBanner() {
        val banner = binding.cardInAppNotifBanner
        if (banner.visibility != View.VISIBLE) return
        banner.animate()
            .translationY(-160f)
            .alpha(0f)
            .setDuration(240)
            .withEndAction { banner.visibility = View.GONE }
            .start()
    }

    private fun loadFragment(fragment: Fragment, tag: String) {
        val current = supportFragmentManager.findFragmentById(R.id.navHostContainer)
        if (current?.tag == tag) return

        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.navHostContainer, fragment, tag)
            .commit()
    }
}
