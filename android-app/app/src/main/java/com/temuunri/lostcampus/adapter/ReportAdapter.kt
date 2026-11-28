package com.temuunri.lostcampus.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.Laporan
import com.temuunri.lostcampus.databinding.ItemReportBinding
import com.temuunri.lostcampus.utils.toGlideImageModel

class ReportAdapter(
    var currentUserId: Int = -1,
    var isAdmin: Boolean = false,
    var isMyReports: Boolean = false,
    private val onItemClick: (Laporan) -> Unit,
    private val onDeleteClick: ((Laporan) -> Unit)? = null
) : ListAdapter<Laporan, ReportAdapter.ReportViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReportViewHolder(
        private val binding: ItemReportBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Laporan) {
            val context = binding.root.context

            binding.root.setOnClickListener {
                onItemClick(item)
            }

            val isOwner = (currentUserId != -1 && item.userId == currentUserId) || item.isOwner
            val canDelete = isOwner || isAdmin

            if (canDelete && onDeleteClick != null) {
                binding.btnQuickDelete.visibility = View.VISIBLE
                binding.btnQuickDelete.setOnClickListener {
                    onDeleteClick.invoke(item)
                }
            } else {
                binding.btnQuickDelete.visibility = View.GONE
            }

            binding.tvTitle.text = item.judul ?: "Barang Tanpa Judul"
            binding.tvCategory.text = item.kategori ?: "Kategori Umum"
            binding.tvLocation.text = item.lokasi ?: "-"
            binding.tvDate.text = item.tanggalKejadian ?: "-"

            // Tipe Badge (Hilang / Penemuan)
            if (item.isHilang) {
                binding.tvBadgeType.text = "Barang Hilang"
                binding.tvBadgeType.setBackgroundResource(R.drawable.bg_badge_hilang)
                binding.tvBadgeType.setTextColor(ContextCompat.getColor(context, R.color.tipe_hilang))
            } else {
                binding.tvBadgeType.text = "Barang Temuan"
                binding.tvBadgeType.setBackgroundResource(R.drawable.bg_badge_penemuan)
                binding.tvBadgeType.setTextColor(ContextCompat.getColor(context, R.color.tipe_penemuan))
            }

            // Status Badge (Pending / Proses / Selesai / Ditolak)
            when (item.status?.lowercase()) {
                "pending" -> {
                    binding.tvBadgeStatus.visibility = View.VISIBLE
                    binding.tvBadgeStatus.text = "Menunggu"
                    binding.tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_pending)
                    binding.tvBadgeStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending))
                }
                "proses" -> {
                    if (isMyReports) {
                        binding.tvBadgeStatus.visibility = View.VISIBLE
                        binding.tvBadgeStatus.text = "Terupload"
                        binding.tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_proses)
                        binding.tvBadgeStatus.setTextColor(ContextCompat.getColor(context, R.color.status_proses))
                    } else {
                        // Hilangkan kata diproses di beranda & postingan
                        binding.tvBadgeStatus.visibility = View.GONE
                    }
                }
                "selesai" -> {
                    binding.tvBadgeStatus.visibility = View.VISIBLE
                    binding.tvBadgeStatus.text = "Selesai"
                    binding.tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_selesai)
                    binding.tvBadgeStatus.setTextColor(ContextCompat.getColor(context, R.color.status_selesai))
                }
                "ditolak" -> {
                    binding.tvBadgeStatus.visibility = View.VISIBLE
                    binding.tvBadgeStatus.text = "Ditolak"
                    binding.tvBadgeStatus.setBackgroundResource(R.drawable.bg_badge_ditolak)
                    binding.tvBadgeStatus.setTextColor(ContextCompat.getColor(context, R.color.status_ditolak))
                }
                else -> {
                    binding.tvBadgeStatus.visibility = View.GONE
                }
            }

            // Foto Barang
            val fotoModel = item.fotoUrl.toGlideImageModel()
            if (fotoModel != null) {
                Glide.with(context)
                    .load(fotoModel)
                    .transform(CenterCrop(), RoundedCorners(16))
                    .placeholder(R.drawable.ic_image)
                    .error(R.drawable.ic_image)
                    .into(binding.ivItemPhoto)
            } else {
                binding.ivItemPhoto.setImageResource(R.drawable.ic_image)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Laporan>() {
        override fun areItemsTheSame(oldItem: Laporan, newItem: Laporan): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Laporan, newItem: Laporan): Boolean {
            return oldItem == newItem
        }
    }
}

