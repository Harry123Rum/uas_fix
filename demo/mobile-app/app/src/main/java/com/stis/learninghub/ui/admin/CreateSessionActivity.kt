package com.stis.learninghub.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.CreateSessionRequest
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityCreateSessionBinding
import kotlinx.coroutines.launch

class CreateSessionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCreateSessionBinding
    private lateinit var repository: AdminRepository
    private var courseId: Long = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Buat Sesi Pertemuan Baru"
        
        courseId = intent.getLongExtra("COURSE_ID", 0)
        if (courseId == 0L) {
            Toast.makeText(this, "Course ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        val apiService = RetrofitClient.getInstance(this)
        repository = AdminRepository(apiService)
        
        setupButtons()
    }
    
    private fun setupButtons() {
        binding.btnCreate.setOnClickListener {
            if (validateInput()) {
                createSession()
            }
        }
        
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }
    
    private fun validateInput(): Boolean {
        val sessionNumber = binding.etSessionNumber.text.toString()
        val topic = binding.etTopic.text.toString()
        val scheduledDate = binding.etScheduledDate.text.toString()
        
        when {
            sessionNumber.isBlank() -> {
                binding.etSessionNumber.error = "Nomor pertemuan harus diisi"
                return false
            }
            sessionNumber.toIntOrNull() == null || sessionNumber.toInt() < 1 -> {
                binding.etSessionNumber.error = "Nomor pertemuan harus angka positif"
                return false
            }
            topic.isBlank() -> {
                binding.etTopic.error = "Topik pertemuan harus diisi"
                return false
            }
            scheduledDate.isBlank() -> {
                binding.etScheduledDate.error = "Tanggal & waktu harus diisi"
                return false
            }
            !isValidDateTimeFormat(scheduledDate) -> {
                binding.etScheduledDate.error = "Format tidak valid. Gunakan: YYYY-MM-DD HH:mm"
                return false
            }
        }
        
        return true
    }
    
    private fun isValidDateTimeFormat(dateTime: String): Boolean {
        // Format: 2026-10-15 14:00
        val regex = Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2}$""")
        return regex.matches(dateTime)
    }
    
    private fun createSession() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnCreate.isEnabled = false
        binding.btnCancel.isEnabled = false
        
        val sessionNumber = binding.etSessionNumber.text.toString().toInt()
        val topic = binding.etTopic.text.toString().trim()
        val scheduledDate = binding.etScheduledDate.text.toString().trim()
        val materialLink = binding.etMaterialLink.text.toString().trim().ifEmpty { null }
        val recordingLink = binding.etRecordingLink.text.toString().trim().ifEmpty { null }
        
        val request = CreateSessionRequest(
            sessionNumber = sessionNumber,
            topic = topic,
            scheduledDate = scheduledDate,
            materialLink = materialLink,
            recordingLink = recordingLink
        )
        
        lifecycleScope.launch {
            repository.createSession(courseId, request).fold(
                onSuccess = { session ->
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@CreateSessionActivity,
                        "Sesi pertemuan berhasil dibuat!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.btnCreate.isEnabled = true
                    binding.btnCancel.isEnabled = true
                    Toast.makeText(
                        this@CreateSessionActivity,
                        "Gagal membuat sesi: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            )
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
