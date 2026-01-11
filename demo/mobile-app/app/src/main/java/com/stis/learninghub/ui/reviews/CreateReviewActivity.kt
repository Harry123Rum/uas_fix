package com.stis.learninghub.ui.reviews

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.databinding.ActivityCreateReviewBinding
import kotlinx.coroutines.launch

class CreateReviewActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCreateReviewBinding
    private val viewModel: ReviewViewModel by viewModels {
        ReviewViewModelFactory(this)
    }
    
    private var enrollmentId: Long = 0
    private var courseId: Long = 0
    private var sessionId: Long = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Tulis Review"
        
        enrollmentId = intent.getLongExtra("ENROLLMENT_ID", 0)
        courseId = intent.getLongExtra("COURSE_ID", 0)
        sessionId = intent.getLongExtra("SESSION_ID", 0)
        
        if (sessionId == 0L) {
            Toast.makeText(this, "Session ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupListeners()
        observeViewModel()
    }
    
    private fun setupListeners() {
        binding.btnSubmit.setOnClickListener {
            val rating = binding.ratingBar.rating.toInt()
            val comment = binding.etComment.text.toString().trim()
            
            when {
                rating == 0 -> {
                    Toast.makeText(this, "Silakan berikan rating (minimal 1 bintang)", Toast.LENGTH_LONG).show()
                }
                comment.isEmpty() || comment.isBlank() -> {
                    Toast.makeText(this, "Komentar tidak boleh kosong", Toast.LENGTH_LONG).show()
                    binding.etComment.error = "Komentar wajib diisi"
                    binding.etComment.requestFocus()
                }
                comment.length > 1000 -> {
                    Toast.makeText(this, "Komentar maksimal 1000 karakter", Toast.LENGTH_LONG).show()
                    binding.etComment.error = "Terlalu panjang"
                    binding.etComment.requestFocus()
                }
                else -> {
                    viewModel.createReview(sessionId, rating, comment)
                }
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.reviewState.collect { state ->
                when (state) {
                    is ReviewState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSubmit.isEnabled = false
                    }
                    is ReviewState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        Toast.makeText(this@CreateReviewActivity, state.message, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is ReviewState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        Toast.makeText(this@CreateReviewActivity, state.message, Toast.LENGTH_SHORT).show()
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
