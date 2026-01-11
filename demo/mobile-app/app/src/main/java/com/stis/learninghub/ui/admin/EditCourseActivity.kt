package com.stis.learninghub.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.CourseResponse
import com.stis.learninghub.data.model.UpdateCourseRequest
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityEditCourseBinding
import kotlinx.coroutines.launch

class EditCourseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEditCourseBinding
    private lateinit var repository: AdminRepository
    private var courseId: Long = 0
    private var tutors = listOf<UserResponse>()
    private var selectedTutorId: Long? = null
    private var currentCourse: CourseResponse? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityEditCourseBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            supportActionBar?.title = "Edit Kelas"
            
            courseId = intent.getLongExtra("COURSE_ID", 0)
            if (courseId == 0L) {
                Toast.makeText(this, "ID kelas tidak valid", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            
            val apiService = RetrofitClient.getInstance(this)
            repository = AdminRepository(apiService)
            
            setupSpinners()
            loadTutors()
            loadCourseDetail()
            setupButtons()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
            finish()
        }
    }
    
    private fun setupSpinners() {
        // Semester options
        val semesters = listOf(
            "Semester 1", "Semester 2", "Semester 3", "Semester 4",
            "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        )
        val semesterAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, semesters)
        binding.spinnerSemester.setAdapter(semesterAdapter)
        
        // Status options
        val statuses = listOf("ACTIVE", "INACTIVE", "COMPLETED")
        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statuses)
        binding.spinnerStatus.setAdapter(statusAdapter)
    }
    
    private fun loadTutors() {
        lifecycleScope.launch {
            repository.getAllUsers().fold(
                onSuccess = { users ->
                    // Filter only approved tutors
                    tutors = users.filter { it.role == "TUTOR" && it.tutorStatus == "APPROVED" }
                    
                    if (tutors.isNotEmpty()) {
                        val tutorNames = tutors.map { "${it.fullName} - ${it.expertise ?: "No expertise"}" }
                        val tutorAdapter = ArrayAdapter(this@EditCourseActivity, 
                            android.R.layout.simple_dropdown_item_1line, tutorNames)
                        binding.spinnerTutor.setAdapter(tutorAdapter)
                        
                        binding.spinnerTutor.setOnItemClickListener { _, _, position, _ ->
                            selectedTutorId = tutors[position].id
                        }
                    }
                },
                onFailure = { error ->
                    Toast.makeText(this@EditCourseActivity, 
                        "Gagal memuat daftar tutor: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    private fun loadCourseDetail() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            repository.getCourseDetailAdmin(courseId).fold(
                onSuccess = { course ->
                    binding.progressBar.visibility = View.GONE
                    currentCourse = course
                    populateForm(course)
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@EditCourseActivity, 
                        "Gagal memuat detail kelas: ${error.message}", Toast.LENGTH_SHORT).show()
                    finish()
                }
            )
        }
    }
    
    private fun populateForm(course: CourseResponse) {
        binding.etCourseName.setText(course.name)
        binding.etDescription.setText(course.description)
        binding.etPrice.setText(course.price.toString())
        binding.spinnerSemester.setText(course.semester ?: "Semester 1", false)
        binding.etMaxStudents.setText(course.maxStudents.toString())
        binding.spinnerStatus.setText(course.status, false)
        
        // Set selected tutor
        course.tutor?.let { tutor ->
            selectedTutorId = tutor.id
            val tutorIndex = tutors.indexOfFirst { it.id == tutor.id }
            if (tutorIndex >= 0) {
                binding.spinnerTutor.setText(
                    "${tutors[tutorIndex].fullName} - ${tutors[tutorIndex].expertise ?: "No expertise"}", 
                    false
                )
            }
        }
    }
    
    private fun setupButtons() {
        binding.btnUpdate.setOnClickListener {
            if (validateInput()) {
                updateCourse()
            }
        }
        
        binding.btnManageSessions.setOnClickListener {
            val intent = Intent(this, SessionManagementActivity::class.java)
            intent.putExtra("COURSE_ID", courseId)
            intent.putExtra("COURSE_NAME", currentCourse?.name ?: "Kelas")
            startActivity(intent)
        }
    }
    
    private fun validateInput(): Boolean {
        val name = binding.etCourseName.text.toString()
        val description = binding.etDescription.text.toString()
        val priceText = binding.etPrice.text.toString()
        val semester = binding.spinnerSemester.text.toString()
        val maxStudentsText = binding.etMaxStudents.text.toString()
        val status = binding.spinnerStatus.text.toString()
        
        when {
            name.isBlank() -> {
                binding.etCourseName.error = "Nama mata kuliah tidak boleh kosong"
                return false
            }
            description.isBlank() -> {
                binding.etDescription.error = "Deskripsi tidak boleh kosong"
                return false
            }
            priceText.isBlank() -> {
                binding.etPrice.error = "Harga tidak boleh kosong"
                return false
            }
            priceText.toDoubleOrNull() == null || priceText.toDouble() < 0 -> {
                binding.etPrice.error = "Harga harus angka positif"
                return false
            }
            semester.isBlank() -> {
                Toast.makeText(this, "Pilih semester", Toast.LENGTH_SHORT).show()
                return false
            }
            selectedTutorId == null -> {
                Toast.makeText(this, "Pilih tutor", Toast.LENGTH_SHORT).show()
                return false
            }
            maxStudentsText.isBlank() -> {
                binding.etMaxStudents.error = "Maksimal mahasiswa tidak boleh kosong"
                return false
            }
            maxStudentsText.toIntOrNull() == null || maxStudentsText.toInt() < 1 -> {
                binding.etMaxStudents.error = "Minimal 1 mahasiswa"
                return false
            }
            status.isBlank() -> {
                Toast.makeText(this, "Pilih status kelas", Toast.LENGTH_SHORT).show()
                return false
            }
        }
        
        return true
    }
    
    private fun updateCourse() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnUpdate.isEnabled = false
        
        val request = UpdateCourseRequest(
            name = binding.etCourseName.text.toString(),
            description = binding.etDescription.text.toString(),
            price = binding.etPrice.text.toString().toDouble(),
            semester = binding.spinnerSemester.text.toString(),
            maxStudents = binding.etMaxStudents.text.toString().toInt(),
            tutorId = selectedTutorId,
            status = binding.spinnerStatus.text.toString()
        )
        
        lifecycleScope.launch {
            repository.updateCourse(courseId, request).fold(
                onSuccess = { course ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@EditCourseActivity, 
                        "Kelas berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.btnUpdate.isEnabled = true
                    Toast.makeText(this@EditCourseActivity, 
                        "Gagal memperbarui kelas: ${error.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
