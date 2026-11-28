package com.temuunri.lostcampus.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.Message
import com.temuunri.lostcampus.databinding.ItemMessageMineBinding
import com.temuunri.lostcampus.databinding.ItemMessageOtherBinding
import com.temuunri.lostcampus.utils.MapUtils
import java.util.Locale

class MessageAdapter(
    private val onLocationClick: (Message) -> Unit = {}
) : ListAdapter<Message, RecyclerView.ViewHolder>(DiffCallback) {

    private val VIEW_TYPE_MINE = 1
    private val VIEW_TYPE_OTHER = 2
    private var lastAnimatedPosition = -1

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isMe) VIEW_TYPE_MINE else VIEW_TYPE_OTHER
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_MINE) {
            val binding = ItemMessageMineBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            MineViewHolder(binding)
        } else {
            val binding = ItemMessageOtherBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            OtherViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
        if (holder is MineViewHolder) {
            holder.bind(item)
        } else if (holder is OtherViewHolder) {
            holder.bind(item)
        }

        if (position > lastAnimatedPosition) {
            val anim = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.chat_bubble_in)
            holder.itemView.startAnimation(anim)
            lastAnimatedPosition = position
        }
    }

    inner class MineViewHolder(private val binding: ItemMessageMineBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            if (message.isLocation && message.latitude != null && message.longitude != null) {
                binding.layoutTextBubble.visibility = View.GONE
                binding.layoutLocationBubble.visibility = View.VISIBLE

                binding.tvLocationTitle.text = message.locationName?.takeIf { it.isNotBlank() } ?: "Titik Pertemuan"
                binding.tvLocationCoords.text = message.locationAddress?.takeIf { it.isNotBlank() }
                    ?: String.format(Locale.US, "%.5f, %.5f", message.latitude, message.longitude)
                binding.tvLocationTime.text = message.createdAt ?: ""

                Glide.with(binding.root.context)
                    .load(MapUtils.buildOsmTileGlideUrl(message.latitude, message.longitude))
                    .centerCrop()
                    .into(binding.ivMapPreview)

                binding.layoutLocationBubble.setOnClickListener {
                    onLocationClick(message)
                }
            } else {
                binding.layoutLocationBubble.visibility = View.GONE
                binding.layoutTextBubble.visibility = View.VISIBLE
                binding.tvMessageBody.text = message.body
                binding.tvMessageTime.text = message.createdAt ?: ""
            }
        }
    }

    inner class OtherViewHolder(private val binding: ItemMessageOtherBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(message: Message) {
            if (message.isLocation && message.latitude != null && message.longitude != null) {
                binding.layoutTextBubble.visibility = View.GONE
                binding.layoutLocationBubble.visibility = View.VISIBLE

                binding.tvLocationTitle.text = message.locationName?.takeIf { it.isNotBlank() } ?: "Titik Pertemuan"
                binding.tvLocationCoords.text = message.locationAddress?.takeIf { it.isNotBlank() }
                    ?: String.format(Locale.US, "%.5f, %.5f", message.latitude, message.longitude)
                binding.tvLocationTime.text = message.createdAt ?: ""

                Glide.with(binding.root.context)
                    .load(MapUtils.buildOsmTileGlideUrl(message.latitude, message.longitude))
                    .centerCrop()
                    .into(binding.ivMapPreview)

                binding.layoutLocationBubble.setOnClickListener {
                    onLocationClick(message)
                }
            } else {
                binding.layoutLocationBubble.visibility = View.GONE
                binding.layoutTextBubble.visibility = View.VISIBLE
                binding.tvMessageBody.text = message.body
                binding.tvMessageTime.text = message.createdAt ?: ""
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem == newItem
        }
    }
}
