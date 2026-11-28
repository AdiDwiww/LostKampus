package com.temuunri.lostcampus.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.Conversation
import com.temuunri.lostcampus.databinding.ItemConversationBinding
import com.temuunri.lostcampus.utils.toGlideImageModel

class ConversationAdapter(
    private val onItemClick: (Conversation) -> Unit
) : ListAdapter<Conversation, ConversationAdapter.ConversationViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConversationViewHolder {
        val binding = ItemConversationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ConversationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConversationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ConversationViewHolder(
        private val binding: ItemConversationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Conversation) {
            val context = binding.root.context

            binding.root.setOnClickListener {
                onItemClick(item)
            }

            val otherName = item.otherUser?.name ?: "Pengguna Kampus"
            val otherNim = if (!item.otherUser?.nim.isNullOrBlank()) " (${item.otherUser?.nim})" else ""
            binding.tvUserName.text = "$otherName$otherNim"

            val reportTitle = item.laporan?.judul ?: "Laporan #${item.laporanId}"
            binding.tvItemTitle.text = "Terkait: $reportTitle"

            val latest = item.latestMessage
            if (latest != null) {
                val prefix = if (latest.isMe) "Anda: " else ""
                binding.tvLastMessage.text = "$prefix${latest.body}"
                binding.tvTime.text = latest.createdAt ?: ""
            } else {
                binding.tvLastMessage.text = "Belum ada pesan."
                binding.tvTime.text = ""
            }

            if (item.unreadCount > 0) {
                binding.tvUnreadBadge.visibility = View.VISIBLE
                binding.tvUnreadBadge.text = item.unreadCount.toString()
            } else {
                binding.tvUnreadBadge.visibility = View.GONE
            }

            val avatarModel = item.otherUser?.fotoProfilUrl.toGlideImageModel()
            if (avatarModel != null) {
                Glide.with(context)
                    .load(avatarModel)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile)
                    .error(R.drawable.ic_profile)
                    .into(binding.ivAvatar)
            } else {
                binding.ivAvatar.setImageResource(R.drawable.ic_profile)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Conversation>() {
        override fun areItemsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem == newItem
        }
    }
}

