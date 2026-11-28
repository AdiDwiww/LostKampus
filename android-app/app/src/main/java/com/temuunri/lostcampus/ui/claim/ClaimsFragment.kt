package com.temuunri.lostcampus.ui.claim

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.temuunri.lostcampus.LostCampusApp
import com.temuunri.lostcampus.adapter.ClaimAdapter
import com.temuunri.lostcampus.databinding.FragmentClaimsBinding
import com.temuunri.lostcampus.ui.ViewModelFactory
import com.temuunri.lostcampus.utils.Resource

class ClaimsFragment : Fragment() {

    private var _binding: FragmentClaimsBinding? = null
    private val binding get() = _binding!!

    private val claimViewModel: ClaimViewModel by viewModels {
        ViewModelFactory(requireActivity().application as LostCampusApp)
    }

    private lateinit var claimAdapter: ClaimAdapter
    private var selectedTabIndex = 0 // 0 = Klaim Saya, 1 = Klaim Masuk

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClaimsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        setupObservers()

        binding.tabLayoutClaims.getTabAt(selectedTabIndex)?.select()
        loadData()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun setupRecyclerView() {
        val sessionManager = (requireActivity().application as LostCampusApp).sessionManager

        claimAdapter = ClaimAdapter(
            currentUserId = sessionManager.getUserId(),
            isIncomingTab = (selectedTabIndex == 1),
            isAdmin = sessionManager.isAdmin,
            onItemClick = { claim ->
                val ctx = context ?: return@ClaimAdapter
                val isMyClaim = (selectedTabIndex == 0)

                if (isMyClaim) {
                    val statusText = when (claim.status?.lowercase()) {
                        "pending" -> "Menunggu Verifikasi Penemu Barang"
                        "accepted" -> "Klaim Disetujui"
                        "rejected" -> "Klaim Ditolak"
                        else -> claim.status ?: "-"
                    }
                    AlertDialog.Builder(ctx)
                        .setTitle("Detail Klaim Saya")
                        .setMessage("Barang: ${claim.laporan?.judul ?: ""}\nStatus: $statusText\n\nCiri Kepemilikan yang Anda Ajukan:\n${claim.description ?: "-"}\n\nℹ️ Pengajuan klaim ini diputuskan oleh penemu barang.")
                        .setPositiveButton("Tutup", null)
                        .show()
                } else {
                    val statusText = when (claim.status?.lowercase()) {
                        "pending" -> "Menunggu Keputusan Anda"
                        "accepted" -> "Disetujui"
                        "rejected" -> "Ditolak"
                        else -> claim.status ?: "-"
                    }
                    val builder = AlertDialog.Builder(ctx)
                        .setTitle("Detail Klaim Masuk")
                        .setMessage("Barang: ${claim.laporan?.judul ?: ""}\nPengaju: ${claim.user?.name ?: "Mahasiswa"}\nStatus: $statusText\n\nCiri Kepemilikan:\n${claim.description ?: "-"}")

                    if (claim.isPending) {
                        builder.setPositiveButton("Setujui") { _, _ ->
                            claimViewModel.decideClaim(claim.id, "accepted")
                        }
                        builder.setNegativeButton("Tolak") { _, _ ->
                            claimViewModel.decideClaim(claim.id, "rejected")
                        }
                        builder.setNeutralButton("Tutup", null)
                    } else {
                        builder.setPositiveButton("Tutup", null)
                    }
                    builder.show()
                }
            },
            onAcceptClick = { claim ->
                val ctx = context ?: return@ClaimAdapter
                AlertDialog.Builder(ctx)
                    .setTitle("Konfirmasi Setujui Klaim")
                    .setMessage("Apakah Anda yakin ingin menyetujui klaim kepemilikan dari ${claim.user?.name ?: "pengguna ini"}? Laporan penemuan Anda akan otomatis ditandai sebagai Selesai.")
                    .setPositiveButton("Setujui") { _, _ ->
                        claimViewModel.decideClaim(claim.id, "accepted")
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            },
            onRejectClick = { claim ->
                val ctx = context ?: return@ClaimAdapter
                AlertDialog.Builder(ctx)
                    .setTitle("Konfirmasi Tolak Klaim")
                    .setMessage("Apakah Anda yakin ingin menolak pengajuan klaim ini?")
                    .setPositiveButton("Tolak") { _, _ ->
                        claimViewModel.decideClaim(claim.id, "rejected")
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvClaims.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = claimAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefreshClaims.setOnRefreshListener {
            loadData()
        }

        binding.tabLayoutClaims.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                selectedTabIndex = tab?.position ?: 0
                loadData()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadData() {
        val sessionManager = (requireActivity().application as LostCampusApp).sessionManager
        if (::claimAdapter.isInitialized) {
            claimAdapter.currentUserId = sessionManager.getUserId()
            claimAdapter.isIncomingTab = (selectedTabIndex == 1)
            claimAdapter.isAdmin = sessionManager.isAdmin
        }

        if (selectedTabIndex == 0) {
            claimViewModel.loadMyClaims()
        } else {
            claimViewModel.loadIncomingClaims()
        }
    }

    private fun setupObservers() {
        claimViewModel.myClaimsState.observe(viewLifecycleOwner) { resource ->
            if (selectedTabIndex == 0) handleClaimsResult(resource, "Anda belum pernah mengajukan klaim kepemilikan.")
        }

        claimViewModel.incomingClaimsState.observe(viewLifecycleOwner) { resource ->
            if (selectedTabIndex == 1) handleClaimsResult(resource, "Belum ada klaim masuk pada barang penemuan Anda.")
        }

        claimViewModel.decisionState.observe(viewLifecycleOwner) { resource ->
            val b = _binding ?: return@observe
            when (resource) {
                is Resource.Loading -> b.pbLoading.visibility = View.VISIBLE
                is Resource.Success -> {
                    b.pbLoading.visibility = View.GONE
                    context?.let { ctx ->
                        Toast.makeText(ctx, resource.message ?: "Keputusan klaim berhasil disimpan.", Toast.LENGTH_SHORT).show()
                    }
                    loadData()
                }
                is Resource.Error -> {
                    b.pbLoading.visibility = View.GONE
                    context?.let { ctx ->
                        Toast.makeText(ctx, resource.message ?: "Gagal memproses klaim.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun handleClaimsResult(resource: Resource<List<com.temuunri.lostcampus.data.model.Claim>>, emptyMsg: String) {
        val b = _binding ?: return
        when (resource) {
            is Resource.Loading -> {
                if (!b.swipeRefreshClaims.isRefreshing) {
                    b.pbLoading.visibility = View.VISIBLE
                }
                b.layoutEmpty.visibility = View.GONE
            }
            is Resource.Success -> {
                b.swipeRefreshClaims.isRefreshing = false
                b.pbLoading.visibility = View.GONE

                val list = resource.data ?: emptyList()
                claimAdapter.submitList(list)

                if (list.isEmpty()) {
                    b.layoutEmpty.visibility = View.VISIBLE
                    b.tvEmptyMessage.text = emptyMsg
                    b.rvClaims.visibility = View.GONE
                } else {
                    b.layoutEmpty.visibility = View.GONE
                    b.rvClaims.visibility = View.VISIBLE
                }
            }
            is Resource.Error -> {
                b.swipeRefreshClaims.isRefreshing = false
                b.pbLoading.visibility = View.GONE
                b.layoutEmpty.visibility = View.VISIBLE
                b.tvEmptyMessage.text = resource.message ?: "Gagal memuat klaim."
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
