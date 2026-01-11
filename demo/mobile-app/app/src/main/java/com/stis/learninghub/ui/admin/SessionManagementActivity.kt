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
import com.stis.learninghub.databinding.ActivitySessionManagementBinding
import kotlinx.coroutines.launch

class SessionManagementActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySessionManagementBinding
    private lateinit var repository: AdminRepository
    private lateinit var adapter: AdminSessionAdapter
    private var courseId: Long = 0
    private var courseName: String = ""
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySessionManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        courseId = intent.getLongExtra("COURSE_ID", 0)
        courseName = intent.getStringExtra("COURSE_NAME") ?: "Kelas"
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Kelola Sesi - $courseName"
        
        val apiService = RetrofitClient.getInstance(this)
        repository = AdminRepository(apiService)
        
        setupRecyclerView()
        setupButtons()
        loadSessions()
    }
    
    private fun setupRecyclerView() {
        adapter = AdminSessionAdapter(
            sessions = emptyList(),
            onEditClick = { session ->
                val intent = Intent(this, EditSessionActivity::class.java).apply {
                    putExtra("COURSE_ID", courseId)
                    putExtra("SESSION_ID", session.id)
                    putExtra("SESSION_NUMBER", session.sessionNumber)
                    putExtra("TOPIC", session.topic)
                    putExtra("SCHEDULED_DATE", session.scheduledDate)
                    putExtra("MATERIAL_LINK", session.materialLink)
                    putExtra("RECORDING_LINK", session.recordingLink)
                }
                startActivity(intent)
            },
            onDeleteClick = { session ->
                deleteSession(session.id)
            }
        )
        
        binding.recyclerViewSessions.apply {
            layoutManager = LinearLayoutManager(this@SessionManagementActivity)
            adapter = this@SessionManagementActivity.adapter
        }
    }
    
    private fun setupButtons() {
        binding.fabAddSession.setOnClickListener {
            val intent = Intent(this, CreateSessionActivity::class.java).apply {
                putExtra("COURSE_ID", courseId)
            }
            startActivity(intent)
        }
    }
    
    private fun loadSessions() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        
        lifecycleScope.launch {
            repository.getCourseSessionsAdmin(courseId).fold(
                onSuccess = { sessions ->
                    binding.progressBar.visibility = View.GONE
                    if (sessions.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = "Belum ada sesi pertemuan"
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        adapter.updateSessions(sessions)
                    }
                },
                onFailure = { error ->
                    binding.progressBar.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text = error.message
                    Toast.makeText(this@SessionManagementActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    private fun deleteSession(sessionId: Long) {
        lifecycleScope.launch {
            repository.deleteSession(sessionId).fold(
                onSuccess = {
                    Toast.makeText(this@SessionManagementActivity, "Sesi berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadSessions()
                },
                onFailure = { error ->
                    Toast.makeText(this@SessionManagementActivity, error.message, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
    
    override fun onResume() {
        super.onResume()
        loadSessions()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
