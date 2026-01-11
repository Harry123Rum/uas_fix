package com.stis.learninghub.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.CreateCourseRequest
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityCreateCourseBinding
import kotlinx.coroutines.launch

class CreateCourseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateCourseBinding
    private lateinit var repository: AdminRepository
    private var tutors = listOf<UserResponse>()
    private var selectedTutorId: Long? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityCreateCourseBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            supportActionBar?.setDisplayHomeAsUpEnabled(true)
            supportActionBar?.title = "Buat Kelas Baru"
            
            val apiService = RetrofitClient.getInstance(this)
            repository = AdminRepository(apiService)
            
            setupSpinners()
            loadTutors()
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
        binding.spinnerSemester.setText("Semester 1", false)
    }
    
    private fun loadTutors() {
        binding.progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            repository.getAllUsers().fold(
                onSuccess = { users ->
                    binding.progressBar.visibility = View.GONE
                    // Filter only approved tutors
                    tutors = users.filter { it.role == "TUTOR" && it.tutorStatus == "APPROVED" }
                    
                    if (tutors.isEmpty()) {
                        Toast.makeText(this@CreateCourseActivity, 
                            "Belum ada tutor yang disetujui", Toast.LENGTH_SHORT).show()
                        return@fold
                    }
                    
                    val tutorNames = tutors.map { "${it.fullName} - ${it.expertise ?: "No expertise"}" }
                    val tutorAdapter = ArrayAdapter(this@CreateCourseActivity, 
                        android.R.layout.simple_dropdown_item_1line, tutorNames)
                    binding.spinnerTutor.setAdapter(tutorAdapter)
                    
                    binding.spinnerTutor.setOnItemClickListener { _, _, position, _ ->
                        selectedTutorId = tutors[position].id
                    }
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@CreateCourseActivity, 
                        "Gagal memuat daftar tutor: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            if (validateInput()) {
                createCourse()
            }
        }
    }
    
    private fun validateInput(): Boolean {
        val name = binding.etCourseName.text.toString()
        val description = binding.etDescription.text.toString()
        val priceText = binding.etPrice.text.toString()
        val semester = binding.spinnerSemester.text.toString()
        val totalSessionsText = binding.etTotalSessions.text.toString()
        val maxStudentsText = binding.etMaxStudents.text.toString()
        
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
            totalSessionsText.isBlank() -> {
                binding.etTotalSessions.error = "Jumlah sesi tidak boleh kosong"
                return false
            }
            totalSessionsText.toIntOrNull() == null || totalSessionsText.toInt() !in 1..12 -> {
                binding.etTotalSessions.error = "Jumlah sesi harus antara 1-12"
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
        }
        
        return true
    }
    
    private fun createCourse() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false
        
        val request = CreateCourseRequest(
            name = binding.etCourseName.text.toString(),
            description = binding.etDescription.text.toString(),
            price = binding.etPrice.text.toString().toDouble(),
            semester = binding.spinnerSemester.text.toString(),
            totalSessions = binding.etTotalSessions.text.toString().toInt(),
            maxStudents = binding.etMaxStudents.text.toString().toInt(),
            tutorId = selectedTutorId!!
        )
        
        lifecycleScope.launch {
            repository.createCourse(request).fold(
                onSuccess = { course ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@CreateCourseActivity, 
                        "Kelas berhasil dibuat", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this@CreateCourseActivity, 
                        "Gagal membuat kelas: ${error.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
