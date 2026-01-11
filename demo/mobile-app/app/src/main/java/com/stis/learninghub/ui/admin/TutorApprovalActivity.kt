package com.stis.learninghub.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityTutorApprovalBinding
import kotlinx.coroutines.launch

class TutorApprovalActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTutorApprovalBinding
    private lateinit var adapter: PendingTutorAdapter
    
    private val viewModel: AdminViewModel by lazy {
        val apiService = RetrofitClient.getInstance(this)
        val repository = AdminRepository(apiService)
        val factory = AdminViewModelFactory(repository)
        ViewModelProvider(this, factory)[AdminViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityTutorApprovalBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupToolbar()
            setupRecyclerView()
            observeViewModel()
            
            viewModel.getPendingTutors()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = PendingTutorAdapter(
            onApproveClick = { tutor -> showApproveDialog(tutor) },
            onRejectClick = { tutor -> showRejectDialog(tutor) }
        )
        
        binding.rvPendingTutors.apply {
            layoutManager = LinearLayoutManager(this@TutorApprovalActivity)
            adapter = this@TutorApprovalActivity.adapter
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.tutorApprovalState.collect { state ->
                    when (state) {
                        is AdminViewModel.TutorApprovalState.Idle -> {
                            showLoading(false)
                        }
                        
                        is AdminViewModel.TutorApprovalState.Loading -> {
                            showLoading(true)
                            binding.tvEmpty.visibility = View.GONE
                        }
                        
                        is AdminViewModel.TutorApprovalState.Success -> {
                            showLoading(false)
                            if (state.tutors.isEmpty()) {
                                binding.tvEmpty.visibility = View.VISIBLE
                                binding.rvPendingTutors.visibility = View.GONE
                            } else {
                                binding.tvEmpty.visibility = View.GONE
                                binding.rvPendingTutors.visibility = View.VISIBLE
                                adapter.submitList(state.tutors)
                            }
                        }
                        
                        is AdminViewModel.TutorApprovalState.Error -> {
                            showLoading(false)
                            Toast.makeText(this@TutorApprovalActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                        
                        is AdminViewModel.TutorApprovalState.ActionSuccess -> {
                            showLoading(false)
                            Toast.makeText(this@TutorApprovalActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun showApproveDialog(tutor: UserResponse) {
        AlertDialog.Builder(this)
            .setTitle("Setujui Tutor")
            .setMessage("Apakah Anda yakin ingin menyetujui ${tutor.fullName} sebagai tutor?")
            .setPositiveButton("Setujui") { _, _ ->
                viewModel.approveTutor(tutor.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showRejectDialog(tutor: UserResponse) {
        AlertDialog.Builder(this)
            .setTitle("Tolak Tutor")
            .setMessage("Apakah Anda yakin ingin menolak ${tutor.fullName}?")
            .setPositiveButton("Tolak") { _, _ ->
                viewModel.rejectTutor(tutor.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvPendingTutors.visibility = if (isLoading) View.GONE else View.VISIBLE
    }
}
