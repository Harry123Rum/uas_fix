package com.stis.learninghub.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.UpdateSessionRequest
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityEditSessionBinding
import kotlinx.coroutines.launch

class EditSessionActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEditSessionBinding
    private lateinit var repository: AdminRepository
    private var sessionId: Long = 0
    private var courseId: Long = 0
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionId = intent.getLongExtra("SESSION_ID", 0)
        courseId = intent.getLongExtra("COURSE_ID", 0)
        val sessionNumber = intent.getIntExtra("SESSION_NUMBER", 0)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Edit Pertemuan $sessionNumber"
        
        val apiService = RetrofitClient.getInstance(this)
        repository = AdminRepository(apiService)
        
        loadSessionData()
        setupButtons()
    }
    
    private fun loadSessionData() {
        binding.etTopic.setText(intent.getStringExtra("TOPIC"))
        binding.etScheduledDate.setText(intent.getStringExtra("SCHEDULED_DATE"))
        binding.etMaterialLink.setText(intent.getStringExtra("MATERIAL_LINK"))
        binding.etRecordingLink.setText(intent.getStringExtra("RECORDING_LINK"))
    }
    
    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            if (validateInputs()) {
                updateSession()
            }
        }
        
        binding.btnCancel.setOnClickListener {
            finish()
        }
    }
    
    private fun validateInputs(): Boolean {
        val topic = binding.etTopic.text.toString().trim()
        val scheduledDate = binding.etScheduledDate.text.toString().trim()
        
        if (topic.isEmpty()) {
            binding.etTopic.error = "Topik harus diisi"
            return false
        }
        
        if (scheduledDate.isEmpty()) {
            binding.etScheduledDate.error = "Tanggal harus diisi"
            return false
        }
        
        return true
    }
    
    private fun updateSession() {
        val topic = binding.etTopic.text.toString().trim()
        val scheduledDate = binding.etScheduledDate.text.toString().trim()
        val materialLink = binding.etMaterialLink.text.toString().trim().ifEmpty { null }
        val recordingLink = binding.etRecordingLink.text.toString().trim().ifEmpty { null }
        
        val request = UpdateSessionRequest(
            topic = topic,
            scheduledDate = scheduledDate,
            materialLink = materialLink,
            recordingLink = recordingLink
        )
        
        binding.btnSave.isEnabled = false
        
        lifecycleScope.launch {
            repository.updateSession(sessionId, request).fold(
                onSuccess = { session ->
                    Toast.makeText(this@EditSessionActivity, "Sesi berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onFailure = { error ->
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this@EditSessionActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
