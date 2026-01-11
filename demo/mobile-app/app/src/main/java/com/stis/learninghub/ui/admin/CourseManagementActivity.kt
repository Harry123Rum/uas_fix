package com.stis.learninghub.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityCourseManagementBinding
import kotlinx.coroutines.launch

class CourseManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCourseManagementBinding
    private lateinit var repository: AdminRepository
    private lateinit var adapter: AdminCourseAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Kelola Kelas"
        
        val apiService = RetrofitClient.getInstance(this)
        repository = AdminRepository(apiService)
        
        setupRecyclerView()
        setupButtons()
        loadCourses()
    }
    
    private fun setupRecyclerView() {
        adapter = AdminCourseAdapter(
            courses = emptyList(),
            onCourseClick = { course ->
                // Navigate to session management
                val intent = Intent(this, SessionManagementActivity::class.java).apply {
                    putExtra("COURSE_ID", course.id)
                    putExtra("COURSE_NAME", course.name)
                }
                startActivity(intent)
            },
            onEditClick = { course ->
                // Navigate to edit course
                val intent = Intent(this, EditCourseActivity::class.java).apply {
                    putExtra("COURSE_ID", course.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { course ->
                deleteCourse(course.id)
            }
        )
        
        binding.recyclerViewCourses.apply {
            layoutManager = LinearLayoutManager(this@CourseManagementActivity)
            adapter = this@CourseManagementActivity.adapter
        }
    }
    
    private fun setupButtons() {
        binding.fabAddCourse.setOnClickListener {
            startActivity(Intent(this, CreateCourseActivity::class.java))
        }
    }
    
    private fun loadCourses() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        
        lifecycleScope.launch {
            repository.getAllCoursesAdmin().fold(
                onSuccess = { courses ->
                    binding.progressBar.visibility = View.GONE
                    if (courses.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = "Belum ada kelas"
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        adapter.updateCourses(courses)
                    }
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = error.message
                    Toast.makeText(this@CourseManagementActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    private fun deleteCourse(courseId: Long) {
        lifecycleScope.launch {
            repository.deleteCourse(courseId).fold(
                onSuccess = {
                    Toast.makeText(this@CourseManagementActivity, "Kelas berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadCourses() // Reload list
                },
                onFailure = { error ->
                    Toast.makeText(this@CourseManagementActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    override fun onResume() {
        super.onResume()
        loadCourses() // Refresh when returning from create/edit
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
