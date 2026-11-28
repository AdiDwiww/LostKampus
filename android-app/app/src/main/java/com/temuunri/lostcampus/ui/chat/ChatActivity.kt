package com.temuunri.lostcampus.ui.chat

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.adapter.MessageAdapter
import com.temuunri.lostcampus.data.model.Message
import com.temuunri.lostcampus.databinding.ActivityChatBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.ChatNotificationHelper
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.MapUtils
import com.temuunri.lostcampus.utils.Resource
import com.temuunri.lostcampus.utils.toGlideImageModel

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding

    private val chatViewModel: ChatViewModel by viewModels {
        ViewModelFactory(application as LostCampusApp)
    }

    private lateinit var messageAdapter: MessageAdapter
    private var conversationId: Int = -1
    private val messagesList = mutableListOf<Message>()

    private val locationPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null && conversationId != -1) {
            val data = result.data!!
            val lat = data.getDoubleExtra(Constants.EXTRA_LATITUDE, Double.NaN)
            val lng = data.getDoubleExtra(Constants.EXTRA_LONGITUDE, Double.NaN)
            val locName = data.getStringExtra(Constants.EXTRA_LOCATION_NAME)
            val locAddress = data.getStringExtra(Constants.EXTRA_LOCATION_ADDRESS)

            if (!lat.isNaN() && !lng.isNaN()) {
                chatViewModel.sendLocationMessage(
                    id = conversationId,
                    latitude = lat,
                    longitude = lng,
                    locationName = locName,
                    locationAddress = locAddress
                )
            }
        }
    }

    private val pollHandler = Handler(Looper.getMainLooper())
    private val pollRunnable = object : Runnable {
        override fun run() {
            if (conversationId != -1) {
                val lastId = messagesList.lastOrNull()?.id ?: 0
                chatViewModel.loadMessages(conversationId, after = lastId)
            }
            pollHandler.postDelayed(this, 3500)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        conversationId = intent.getIntExtra(Constants.EXTRA_CONVERSATION_ID, -1)
        val initialName = intent.getStringExtra(Constants.EXTRA_OTHER_USER_NAME) ?: "Lawan Bicara"
        binding.tvChatLawanName.text = initialName

        setupToolbar()
        setupRecyclerView()
        setupListeners()
        setupObservers()

        if (conversationId != -1) {
            chatViewModel.loadConversationDetail(conversationId)
            chatViewModel.loadMessages(conversationId, after = 0)
        }
    }

    override fun onResume() {
        super.onResume()
        ChatNotificationHelper.activeConversationId = conversationId
        pollHandler.postDelayed(pollRunnable, 3500)
    }

    override fun onPause() {
        super.onPause()
        if (ChatNotificationHelper.activeConversationId == conversationId) {
            ChatNotificationHelper.activeConversationId = -1
        }
        pollHandler.removeCallbacks(pollRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        pollHandler.removeCallbacksAndMessages(null)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarChat)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.toolbarChat.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        messageAdapter = MessageAdapter { message ->
            val lat = message.latitude
            val lng = message.longitude
            if (lat != null && lng != null) {
                MapUtils.openGoogleMapsRoute(this, lat, lng, message.locationName)
            }
        }
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply {
                stackFromEnd = true
            }
            adapter = messageAdapter
        }
    }

    private fun setupListeners() {
        binding.btnShareLocation.setOnClickListener {
            val intent = Intent(this, LocationPickerActivity::class.java)
            locationPickerLauncher.launch(intent)
        }

        binding.btnSendMessage.setOnClickListener {
            val body = binding.etMessageInput.text?.toString()?.trim() ?: ""
            if (body.isEmpty()) return@setOnClickListener

            binding.etMessageInput.setText("")
            chatViewModel.sendMessage(conversationId, body)
        }
    }

    private fun setupObservers() {
        chatViewModel.conversationDetailState.observe(this) { resource ->
            if (resource is Resource.Success && resource.data != null) {
                val conv = resource.data
                binding.tvChatLawanName.text = conv.otherUser?.name ?: "Pengguna Kampus"
                binding.tvChatLawanSubtitle.text = "Terkait: ${conv.laporan?.judul ?: ""}"

                val avatarModel = conv.otherUser?.fotoProfilUrl.toGlideImageModel()
                if (avatarModel != null) {
                    Glide.with(this)
                        .load(avatarModel)
                        .circleCrop()
                        .placeholder(R.drawable.ic_profile)
                        .error(R.drawable.ic_profile)
                        .into(binding.ivChatLawanAvatar)
                } else {
                    binding.ivChatLawanAvatar.setImageResource(R.drawable.ic_profile)
                }
            }
        }

        chatViewModel.messagesState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    if (messagesList.isEmpty()) {
                        binding.pbChatLoading.visibility = View.VISIBLE
                    }
                }
                is Resource.Success -> {
                    binding.pbChatLoading.visibility = View.GONE
                    val newMessages = resource.data ?: emptyList()

                    if (newMessages.isNotEmpty()) {
                        val filteredNew = newMessages.filter { newMsg ->
                            messagesList.none { it.id == newMsg.id }
                        }
                        if (filteredNew.isNotEmpty()) {
                            messagesList.addAll(filteredNew)
                            messageAdapter.submitList(messagesList.toList()) {
                                binding.rvMessages.smoothScrollToPosition(messagesList.size - 1)
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    binding.pbChatLoading.visibility = View.GONE
                }
            }
        }

        chatViewModel.sendMessageState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val msg = resource.data
                    if (msg != null && messagesList.none { it.id == msg.id }) {
                        messagesList.add(msg)
                        messageAdapter.submitList(messagesList.toList()) {
                            binding.rvMessages.smoothScrollToPosition(messagesList.size - 1)
                        }
                    }
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal mengirim pesan.", Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
