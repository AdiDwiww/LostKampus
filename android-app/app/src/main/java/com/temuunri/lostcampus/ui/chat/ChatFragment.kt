package com.temuunri.lostcampus.ui.chat

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.adapter.ConversationAdapter
import com.temuunri.lostcampus.databinding.FragmentChatBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Constants
import com.temuunri.lostcampus.utils.Resource

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    private val chatViewModel: ChatViewModel by viewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    private lateinit var conversationAdapter: ConversationAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        setupObservers()

        chatViewModel.loadConversations()
    }

    override fun onResume() {
        super.onResume()
        chatViewModel.loadConversations()
    }

    private fun setupRecyclerView() {
        conversationAdapter = ConversationAdapter { conv ->
            val ctx = context ?: return@ConversationAdapter
            val intent = Intent(ctx, ChatActivity::class.java)
            intent.putExtra(Constants.EXTRA_CONVERSATION_ID, conv.id)
            intent.putExtra(Constants.EXTRA_OTHER_USER_NAME, conv.otherUser?.name)
            startActivity(intent)
        }

        binding.rvConversations.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = conversationAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefreshChat.setOnRefreshListener {
            chatViewModel.loadConversations()
        }
    }

    private fun setupObservers() {
        chatViewModel.conversationsState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            when (resource) {
                is Resource.Loading -> {
                    if (!b.swipeRefreshChat.isRefreshing) {
                        b.pbLoading.visibility = View.VISIBLE
                    }
                    b.layoutEmpty.visibility = View.GONE
                }
                is Resource.Success -> {
                    b.swipeRefreshChat.isRefreshing = false
                    b.pbLoading.visibility = View.GONE

                    val list = resource.data ?: emptyList()
                    conversationAdapter.submitList(list)

                    if (list.isEmpty()) {
                        b.layoutEmpty.visibility = View.VISIBLE
                        b.rvConversations.visibility = View.GONE
                    } else {
                        b.layoutEmpty.visibility = View.GONE
                        b.rvConversations.visibility = View.VISIBLE
                    }
                }
                is Resource.Error -> {
                    b.swipeRefreshChat.isRefreshing = false
                    b.pbLoading.visibility = View.GONE
                    if (conversationAdapter.currentList.isEmpty()) {
                        b.layoutEmpty.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

