package com.stis.learninghub.ui.courses

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.databinding.ActivityDigitalClassroomBinding
import com.stis.learninghub.ui.reviews.CreateReviewActivity
import kotlinx.coroutines.launch

class DigitalClassroomActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityDigitalClassroomBinding
    private val viewModel: CourseViewModel by viewModels {
        CourseViewModelFactory(this)
    }
    
    private lateinit var sessionAdapter: SessionAdapter
    private var courseId: Long = 0
    private var enrollmentId: Long = 0
    private var reviewedSessionIds = setOf<Long>() // Track reviewed sessions
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDigitalClassroomBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ruang Kelas Digital"
        
        courseId = intent.getLongExtra("COURSE_ID", 0)
        enrollmentId = intent.getLongExtra("ENROLLMENT_ID", 0)
        
        if (courseId == 0L) {
            Toast.makeText(this, "Course ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupRecyclerView()
        observeViewModel()
        
        // Load sessions and reviews
        viewModel.getCourseSessions(courseId)
        loadMyReviews() // Load user's reviews to track reviewed sessions
    }
    
    private fun loadMyReviews() {
        lifecycleScope.launch {
            try {
                val result = viewModel.getMyReviews()
                result.onSuccess { reviews ->
                    // Extract session IDs that user has already reviewed
                    reviewedSessionIds = reviews.map { it.sessionId }.toSet()
                    // Refresh adapter with updated reviewed sessions
                    sessionAdapter.updateReviewedSessions(reviewedSessionIds)
                }
            } catch (e: Exception) {
                // Silently fail - just won't hide review buttons
            }
        }
    }
    
    private fun setupRecyclerView() {
        sessionAdapter = SessionAdapter(
            sessions = emptyList(),
            onMaterialClick = { url ->
                openUrl(url)
            },
            onRecordingClick = { url ->
                openUrl(url)
            },
            onReviewClick = { sessionId ->
                val intent = Intent(this, CreateReviewActivity::class.java).apply {
                    putExtra("COURSE_ID", courseId)
                    putExtra("SESSION_ID", sessionId)
                    putExtra("ENROLLMENT_ID", enrollmentId)
                }
                startActivity(intent)
            }
        )
        
        binding.recyclerViewSessions.apply {
            layoutManager = LinearLayoutManager(this@DigitalClassroomActivity)
            adapter = sessionAdapter
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.courseState.collect { state ->
                when (state) {
                    is CourseState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.tvEmpty.visibility = View.GONE
                    }
                    is CourseState.SessionsSuccess -> {
                        binding.progressBar.visibility = View.GONE
                        
                        if (state.sessions.isEmpty()) {
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.tvEmpty.text = "Belum ada jadwal pertemuan"
                            binding.recyclerViewSessions.visibility = View.GONE
                        } else {
                            binding.tvEmpty.visibility = View.GONE
                            binding.recyclerViewSessions.visibility = View.VISIBLE
                            sessionAdapter.updateSessions(state.sessions)
                        }
                    }
                    is CourseState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = state.message
                        Toast.makeText(this@DigitalClassroomActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        binding.progressBar.visibility = View.GONE
                    }
                }
            }
        }
    }
    
    private fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Tidak dapat membuka link", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Reload reviews when returning from CreateReviewActivity
        loadMyReviews()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
