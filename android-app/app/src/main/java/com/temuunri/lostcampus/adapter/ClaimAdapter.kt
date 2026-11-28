package com.temuunri.lostcampus.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temuunri.lostcampus.R
import com.temuunri.lostcampus.data.model.Claim
import com.temuunri.lostcampus.databinding.ItemClaimBinding

class ClaimAdapter(
    var currentUserId: Int = -1,
    var isIncomingTab: Boolean = false,
    var isAdmin: Boolean = false,
    private val onItemClick: (Claim) -> Unit,
    private val onAcceptClick: ((Claim) -> Unit)? = null,
    private val onRejectClick: ((Claim) -> Unit)? = null
) : ListAdapter<Claim, ClaimAdapter.ClaimViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClaimViewHolder {
        val binding = ItemClaimBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ClaimViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClaimViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ClaimViewHolder(
        private val binding: ItemClaimBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(claim: Claim) {
            val context = binding.root.context

            binding.root.setOnClickListener {
                onItemClick(claim)
            }

            val reportTitle = claim.laporan?.judul ?: "Laporan #${claim.laporanId}"
            binding.tvClaimReportTitle.text = "Barang: $reportTitle"
            binding.tvClaimDescription.text = claim.description ?: "-"

            val claimantName = claim.user?.name ?: "Pengguna #${claim.userId}"
            val claimantNim = if (!claim.user?.nim.isNullOrBlank()) " (${claim.user?.nim})" else ""
            binding.tvClaimUser.text = "Oleh: $claimantName$claimantNim"
            binding.tvClaimDate.text = claim.createdAt ?: ""

            // Status Badge
            when (claim.status?.lowercase()) {
                "pending" -> {
                    binding.tvClaimStatus.text = "Menunggu Keputusan"
                    binding.tvClaimStatus.setBackgroundResource(R.drawable.bg_badge_pending)
                    binding.tvClaimStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending))

                    // PENTING: User yang mengajukan klaim TIDAK BOLEH menyetujui / menolak klaim miliknya sendiri.
                    // Tombol keputusan HANYA boleh muncul untuk pelapor penemuan di tab Klaim Masuk atau Admin.
                    val isClaimant = (currentUserId != -1 && claim.userId == currentUserId)
                    val canDecide = !isClaimant && (isIncomingTab || isAdmin) && (onAcceptClick != null && onRejectClick != null)

                    if (canDecide) {
                        binding.layoutDecisionButtons.visibility = View.VISIBLE
                        binding.btnAcceptClaim.setOnClickListener { onAcceptClick?.invoke(claim) }
                        binding.btnRejectClaim.setOnClickListener { onRejectClick?.invoke(claim) }
                    } else {
                        binding.layoutDecisionButtons.visibility = View.GONE
                    }
                }
                "accepted" -> {
                    binding.tvClaimStatus.text = "Disetujui"
                    binding.tvClaimStatus.setBackgroundResource(R.drawable.bg_badge_selesai)
                    binding.tvClaimStatus.setTextColor(ContextCompat.getColor(context, R.color.status_selesai))
                    binding.layoutDecisionButtons.visibility = View.GONE
                }
                "rejected" -> {
                    binding.tvClaimStatus.text = "Ditolak"
                    binding.tvClaimStatus.setBackgroundResource(R.drawable.bg_badge_ditolak)
                    binding.tvClaimStatus.setTextColor(ContextCompat.getColor(context, R.color.status_ditolak))
                    binding.layoutDecisionButtons.visibility = View.GONE
                }
                else -> {
                    binding.tvClaimStatus.text = claim.status ?: "-"
                    binding.layoutDecisionButtons.visibility = View.GONE
                }
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Claim>() {
        override fun areItemsTheSame(oldItem: Claim, newItem: Claim): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Claim, newItem: Claim): Boolean {
            return oldItem == newItem
        }
    }
}
