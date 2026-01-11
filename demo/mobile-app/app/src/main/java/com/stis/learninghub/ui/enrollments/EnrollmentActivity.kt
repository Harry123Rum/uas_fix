package com.stis.learninghub.ui.enrollments

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.databinding.ActivityEnrollmentBinding
import kotlinx.coroutines.launch

class EnrollmentActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEnrollmentBinding
    private val viewModel: EnrollmentViewModel by viewModels {
        EnrollmentViewModelFactory(this)
    }
    
    private var courseId: Long = 0
    private var enrollmentId: Long = 0
    private var isUploadingPayment = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnrollmentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Pendaftaran Kelas"
        
        courseId = intent.getLongExtra("COURSE_ID", 0)
        enrollmentId = intent.getLongExtra("ENROLLMENT_ID", 0)
        
        if (courseId == 0L && enrollmentId == 0L) {
            Toast.makeText(this, "Data tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupView()
        setupListeners()
        observeViewModel()
    }
    
    private fun setupView() {
        if (enrollmentId != 0L) {
            // Mode upload payment proof
            binding.tvTitle.text = "Upload Bukti Pembayaran"
            binding.btnSubmit.text = "UPLOAD BUKTI PEMBAYARAN"
        } else {
            // Mode enroll
            binding.tvTitle.text = "Daftar Kelas"
            binding.btnSubmit.text = "DAFTAR & UPLOAD BUKTI"
        }
    }
    
    private fun setupListeners() {
        binding.btnSubmit.setOnClickListener {
            val paymentProofUrl = binding.etPaymentProof.text.toString().trim()
            
            if (paymentProofUrl.isEmpty()) {
                binding.etPaymentProof.error = "URL bukti pembayaran required"
                binding.etPaymentProof.requestFocus()
                return@setOnClickListener
            }
            
            if (enrollmentId != 0L) {
                viewModel.uploadPaymentProof(enrollmentId, paymentProofUrl)
            } else {
                // First enroll, then will upload payment in next step
                viewModel.enrollCourse(courseId)
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.enrollmentState.collect { state ->
                when (state) {
                    is EnrollmentState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSubmit.isEnabled = false
                    }
                    is EnrollmentState.EnrollSuccess -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        
                        // If this is from payment upload (second call)
                        if (isUploadingPayment) {
                            Toast.makeText(
                                this@EnrollmentActivity,
                                "Pendaftaran berhasil! Silakan tunggu verifikasi pembayaran",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                            return@collect
                        }
                        
                        // If this is initial enrollment
                        val paymentProofUrl = binding.etPaymentProof.text.toString().trim()
                        
                        if (enrollmentId == 0L && paymentProofUrl.isNotEmpty()) {
                            // Mark that we're uploading payment
                            isUploadingPayment = true
                            // Upload payment proof after successful enrollment
                            viewModel.uploadPaymentProof(state.enrollment.id, paymentProofUrl)
                        } else {
                            // Just enrollment without payment proof
                            Toast.makeText(
                                this@EnrollmentActivity,
                                "Pendaftaran berhasil! Silakan upload bukti pembayaran",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        }
                    }
                    is EnrollmentState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        isUploadingPayment = false
                        Toast.makeText(this@EnrollmentActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                    }
                }
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
