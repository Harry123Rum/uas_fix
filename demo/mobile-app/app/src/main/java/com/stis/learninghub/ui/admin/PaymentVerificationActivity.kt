package com.stis.learninghub.ui.admin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.EnrollmentResponse
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityPaymentVerificationBinding
import kotlinx.coroutines.launch

class PaymentVerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentVerificationBinding
    private lateinit var adapter: PendingPaymentAdapter
    
    private val viewModel: AdminViewModel by lazy {
        val apiService = RetrofitClient.getInstance(this)
        val repository = AdminRepository(apiService)
        val factory = AdminViewModelFactory(repository)
        ViewModelProvider(this, factory)[AdminViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityPaymentVerificationBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupToolbar()
            setupRecyclerView()
            observeViewModel()
            
            viewModel.getPendingEnrollments()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = PendingPaymentAdapter(
            onViewProofClick = { enrollment -> openPaymentProof(enrollment) },
            onVerifyClick = { enrollment -> showVerifyDialog(enrollment) },
            onRejectClick = { enrollment -> showRejectDialog(enrollment) }
        )
        
        binding.rvPendingPayments.apply {
            layoutManager = LinearLayoutManager(this@PaymentVerificationActivity)
            adapter = this@PaymentVerificationActivity.adapter
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.paymentState.collect { state ->
                    when (state) {
                        is AdminViewModel.PaymentState.Idle -> {
                            showLoading(false)
                        }
                        
                        is AdminViewModel.PaymentState.Loading -> {
                            showLoading(true)
                            binding.tvEmpty.visibility = View.GONE
                        }
                        
                        is AdminViewModel.PaymentState.Success -> {
                            showLoading(false)
                            if (state.enrollments.isEmpty()) {
                                binding.tvEmpty.visibility = View.VISIBLE
                                binding.rvPendingPayments.visibility = View.GONE
                            } else {
                                binding.tvEmpty.visibility = View.GONE
                                binding.rvPendingPayments.visibility = View.VISIBLE
                                adapter.submitList(state.enrollments)
                            }
                        }
                        
                        is AdminViewModel.PaymentState.Error -> {
                            showLoading(false)
                            Toast.makeText(this@PaymentVerificationActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                        
                        is AdminViewModel.PaymentState.ActionSuccess -> {
                            showLoading(false)
                            Toast.makeText(this@PaymentVerificationActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun openPaymentProof(enrollment: EnrollmentResponse) {
        val url = enrollment.paymentProofUrl
        if (url.isNullOrEmpty()) {
            Toast.makeText(this, "Bukti pembayaran tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }
        
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka bukti pembayaran", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showVerifyDialog(enrollment: EnrollmentResponse) {
        AlertDialog.Builder(this)
            .setTitle("Verifikasi Pembayaran")
            .setMessage("Apakah Anda yakin ingin memverifikasi pembayaran ini?")
            .setPositiveButton("Verifikasi") { _, _ ->
                viewModel.verifyPayment(enrollment.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showRejectDialog(enrollment: EnrollmentResponse) {
        AlertDialog.Builder(this)
            .setTitle("Tolak Pembayaran")
            .setMessage("Apakah Anda yakin ingin menolak pembayaran ini?")
            .setPositiveButton("Tolak") { _, _ ->
                viewModel.rejectPayment(enrollment.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvPendingPayments.visibility = if (isLoading) View.GONE else View.VISIBLE
    }
}
