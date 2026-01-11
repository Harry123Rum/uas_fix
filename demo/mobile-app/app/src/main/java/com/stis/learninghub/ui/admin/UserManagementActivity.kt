package com.stis.learninghub.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.data.repository.AdminRepository
import com.stis.learninghub.databinding.ActivityUserManagementBinding
import kotlinx.coroutines.launch

class UserManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserManagementBinding
    private lateinit var adapter: UserAdapter
    private var allUsers: List<UserResponse> = emptyList()
    
    private val viewModel: AdminViewModel by lazy {
        val apiService = RetrofitClient.getInstance(this)
        val repository = AdminRepository(apiService)
        val factory = AdminViewModelFactory(repository)
        ViewModelProvider(this, factory)[AdminViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityUserManagementBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupToolbar()
            setupRecyclerView()
            setupTabs()
            observeViewModel()
            
            viewModel.getAllUsers()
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
        adapter = UserAdapter()
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@UserManagementActivity)
            adapter = this@UserManagementActivity.adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                filterUsers(tab.position)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userManagementState.collect { state ->
                    when (state) {
                        is AdminViewModel.UserManagementState.Idle -> {
                            showLoading(false)
                        }
                        
                        is AdminViewModel.UserManagementState.Loading -> {
                            showLoading(true)
                            binding.tvEmpty.visibility = View.GONE
                        }
                        
                        is AdminViewModel.UserManagementState.Success -> {
                            showLoading(false)
                            allUsers = state.users
                            filterUsers(binding.tabLayout.selectedTabPosition)
                        }
                        
                        is AdminViewModel.UserManagementState.Error -> {
                            showLoading(false)
                            Toast.makeText(this@UserManagementActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun filterUsers(tabPosition: Int) {
        val filteredUsers = when (tabPosition) {
            0 -> allUsers // Semua
            1 -> allUsers.filter { it.role == "MAHASISWA" } // Mahasiswa
            2 -> allUsers.filter { it.role == "TUTOR" } // Tutor
            3 -> allUsers.filter { it.role == "ADMIN" } // Admin
            else -> allUsers
        }
        
        if (filteredUsers.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.rvUsers.visibility = View.GONE
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvUsers.visibility = View.VISIBLE
            adapter.submitList(filteredUsers)
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvUsers.visibility = if (isLoading) View.GONE else View.VISIBLE
    }
}
