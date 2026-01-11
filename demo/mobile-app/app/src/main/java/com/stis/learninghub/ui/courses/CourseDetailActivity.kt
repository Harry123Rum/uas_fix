package com.stis.learninghub.ui.courses

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.repository.EnrollmentRepository
import com.stis.learninghub.databinding.ActivityCourseDetailBinding
import com.stis.learninghub.ui.enrollments.EnrollmentActivity
import com.stis.learninghub.utils.FormatUtils
import com.stis.learninghub.utils.TokenManager
import kotlinx.coroutines.launch

class CourseDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCourseDetailBinding
    private val viewModel: CourseViewModel by viewModels {
        CourseViewModelFactory(this)
    }
    
    private lateinit var tokenManager: TokenManager
    private lateinit var enrollmentRepository: EnrollmentRepository
    private lateinit var sessionAdapter: SessionMiniAdapter
    private lateinit var reviewAdapter: ReviewAdapter
    private var courseId: Long = 0
    private var isEnrolled = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        tokenManager = TokenManager(this)
        val apiService = RetrofitClient.getInstance(this)
        enrollmentRepository = EnrollmentRepository(apiService)
        
        courseId = intent.getLongExtra("COURSE_ID", 0)
        
        if (courseId == 0L) {
            Toast.makeText(this, "Course ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        setupRecyclerViews()
        setupListeners()
        observeViewModel()
        
        viewModel.getCourseDetail(courseId)
        viewModel.getCourseSessions(courseId)
        viewModel.getCourseReviews(courseId)
        
        // Check enrollment status if user is MAHASISWA
        if (tokenManager.getRole() == "MAHASISWA") {
            checkEnrollmentStatus()
        } else {
            setupEnrollButtonVisibility(false)
        }
    }
    
    private fun setupRecyclerViews() {
        // Session RecyclerView
        sessionAdapter = SessionMiniAdapter()
        binding.rvSessions.apply {
            layoutManager = LinearLayoutManager(this@CourseDetailActivity)
            adapter = sessionAdapter
        }
        
        // Review RecyclerView
        reviewAdapter = ReviewAdapter()
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(this@CourseDetailActivity)
            adapter = reviewAdapter
        }
    }
    
    private fun checkEnrollmentStatus() {
        lifecycleScope.launch {
            enrollmentRepository.checkEnrollment(courseId).fold(
                onSuccess = { enrolled ->
                    isEnrolled = enrolled
                    setupEnrollButtonVisibility(enrolled)
                },
                onFailure = {
                    // Default to not enrolled on error
                    isEnrolled = false
                    setupEnrollButtonVisibility(false)
                }
            )
        }
    }
    
    private fun setupEnrollButtonVisibility(isEnrolled: Boolean) {
        val userRole = tokenManager.getRole()
        
        when (userRole) {
            "MAHASISWA" -> {
                if (isEnrolled) {
                    // Sudah terdaftar
                    binding.btnEnroll.visibility = View.GONE
                    binding.tvEnrollInfo.visibility = View.VISIBLE
                    binding.tvEnrollInfo.text = "✓ Anda sudah terdaftar di kelas ini"
                } else {
                    // Belum terdaftar
                    binding.btnEnroll.visibility = View.VISIBLE
                    binding.tvEnrollInfo.visibility = View.GONE
                }
            }
            "TUTOR" -> {
                binding.btnEnroll.visibility = View.GONE
                binding.tvEnrollInfo.visibility = View.VISIBLE
                binding.tvEnrollInfo.text = "Fitur pendaftaran hanya untuk Mahasiswa"
            }
            "ADMIN" -> {
                binding.btnEnroll.visibility = View.GONE
                binding.tvEnrollInfo.visibility = View.VISIBLE
                binding.tvEnrollInfo.text = "Admin tidak dapat mendaftar course"
            }
            else -> {
                binding.btnEnroll.visibility = View.GONE
                binding.tvEnrollInfo.visibility = View.VISIBLE
                binding.tvEnrollInfo.text = "Silakan login untuk mendaftar"
            }
        }
    }
    
    private fun setupListeners() {
        binding.btnEnroll.setOnClickListener {
            val intent = Intent(this, EnrollmentActivity::class.java).apply {
                putExtra("COURSE_ID", courseId)
            }
            startActivity(intent)
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.courseState.collect { state ->
                when (state) {
                    is CourseState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    is CourseState.DetailSuccess -> {
                        binding.progressBar.visibility = View.GONE
                        displayCourseDetail(state.course)
                    }
                    is CourseState.SessionsSuccess -> {
                        binding.tvSessions.text = "Pertemuan (${state.sessions.size})"
                        if (state.sessions.isEmpty()) {
                            binding.rvSessions.visibility = View.GONE
                            binding.tvNoSessions.visibility = View.VISIBLE
                        } else {
                            binding.rvSessions.visibility = View.VISIBLE
                            binding.tvNoSessions.visibility = View.GONE
                            sessionAdapter.submitList(state.sessions)
                        }
                    }
                    is CourseState.ReviewsSuccess -> {
                        binding.tvReviews.text = "Ulasan (${state.reviews.size})"
                        if (state.reviews.isEmpty()) {
                            binding.rvReviews.visibility = View.GONE
                            binding.tvNoReviews.visibility = View.VISIBLE
                        } else {
                            binding.rvReviews.visibility = View.VISIBLE
                            binding.tvNoReviews.visibility = View.GONE
                            reviewAdapter.submitList(state.reviews)
                        }
                    }
                    is CourseState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@CourseDetailActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        binding.progressBar.visibility = View.GONE
                    }
                }
            }
        }
    }
    
    private fun displayCourseDetail(course: com.stis.learninghub.data.model.CourseResponse) {
        binding.tvCourseName.text = course.name
        binding.tvDescription.text = course.description ?: "Tidak ada deskripsi"
        binding.tvTutorName.text = course.tutor?.fullName ?: "-"
        binding.tvPrice.text = FormatUtils.formatPrice(course.price)
        binding.tvEnrolled.text = "${course.enrolledStudents}/${course.maxStudents}"
        binding.tvSemester.text = course.semester ?: "-"
        binding.tvTotalSessions.text = "${course.totalSessions} pertemuan"
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
    
    override fun onResume() {
        super.onResume()
        // Re-check enrollment status when returning to this activity
        if (tokenManager.getRole() == "MAHASISWA") {
            checkEnrollmentStatus()
        }
    }
}
