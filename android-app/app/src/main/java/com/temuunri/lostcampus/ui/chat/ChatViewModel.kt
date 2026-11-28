package com.temuunri.lostcampus.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.temuunri.lostcampus.data.model.Conversation
import com.temuunri.lostcampus.data.model.Message
import com.temuunri.lostcampus.data.model.UnreadSummary
import com.temuunri.lostcampus.data.repository.ChatRepository
import com.temuunri.lostcampus.utils.Resource
import kotlinx.coroutines.launch

class ChatViewModel(private val chatRepository: ChatRepository) : ViewModel() {

    private val _conversationsState = MutableLiveData<Resource<List<Conversation>>>()
    val conversationsState: LiveData<Resource<List<Conversation>>> = _conversationsState

    private val _unreadSummaryState = MutableLiveData<Resource<UnreadSummary>>()
    val unreadSummaryState: LiveData<Resource<UnreadSummary>> = _unreadSummaryState

    private val _startChatState = MutableLiveData<Resource<Conversation>>()
    val startChatState: LiveData<Resource<Conversation>> = _startChatState

    private val _conversationDetailState = MutableLiveData<Resource<Conversation>>()
    val conversationDetailState: LiveData<Resource<Conversation>> = _conversationDetailState

    private val _messagesState = MutableLiveData<Resource<List<Message>>>()
    val messagesState: LiveData<Resource<List<Message>>> = _messagesState

    private val _sendMessageState = MutableLiveData<Resource<Message>>()
    val sendMessageState: LiveData<Resource<Message>> = _sendMessageState

    fun loadConversations() {
        _conversationsState.value = Resource.Loading()
        viewModelScope.launch {
            _conversationsState.value = chatRepository.getConversations()
        }
    }

    fun loadUnreadSummary() {
        viewModelScope.launch {
            _unreadSummaryState.value = chatRepository.getUnreadSummary()
        }
    }

    fun startConversation(reportId: Int) {
        _startChatState.value = Resource.Loading()
        viewModelScope.launch {
            _startChatState.value = chatRepository.startConversation(reportId)
        }
    }

    fun loadConversationDetail(id: Int) {
        viewModelScope.launch {
            _conversationDetailState.value = chatRepository.getConversationDetail(id)
        }
    }

    fun loadMessages(id: Int, after: Int? = 0) {
        if (after == 0) {
            _messagesState.value = Resource.Loading()
        }
        viewModelScope.launch {
            _messagesState.value = chatRepository.getMessages(id, after)
        }
    }

    fun sendMessage(id: Int, body: String) {
        _sendMessageState.value = Resource.Loading()
        viewModelScope.launch {
            _sendMessageState.value = chatRepository.sendMessage(id, body)
        }
    }

    fun sendLocationMessage(
        id: Int,
        latitude: Double,
        longitude: Double,
        locationName: String?,
        locationAddress: String?
    ) {
        _sendMessageState.value = Resource.Loading()
        viewModelScope.launch {
            _sendMessageState.value = chatRepository.sendLocationMessage(
                id = id,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                locationAddress = locationAddress
            )
        }
    }
}
