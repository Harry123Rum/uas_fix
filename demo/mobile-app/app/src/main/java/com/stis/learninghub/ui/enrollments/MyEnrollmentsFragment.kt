package com.stis.learninghub.ui.enrollments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.stis.learninghub.databinding.FragmentMyEnrollmentsBinding
import com.stis.learninghub.utils.TokenManager
import kotlinx.coroutines.launch

class MyEnrollmentsFragment : Fragment() {
    
    private var _binding: FragmentMyEnrollmentsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: EnrollmentViewModel by viewModels {
        EnrollmentViewModelFactory(requireContext())
    }
    
    private lateinit var enrollmentAdapter: EnrollmentAdapter
    private lateinit var tokenManager: TokenManager
    private var isMahasiswa = false
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyEnrollmentsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        try {
            // Initialize TokenManager
            tokenManager = TokenManager(requireContext())
            val userRole = tokenManager.getRole()
            
            Log.d("MyEnrollmentsFragment", "User role: $userRole")
            
            // Check if user is MAHASISWA
            if (userRole != "MAHASISWA") {
                isMahasiswa = false
                showRoleError(userRole)
                return
            }
            
            isMahasiswa = true
            
            setupRecyclerView()
            setupSwipeRefresh()
            observeViewModel()
            
            viewModel.getMyEnrollments()
            
        } catch (e: Exception) {
            Log.e("MyEnrollmentsFragment", "Error in onViewCreated: ${e.message}", e)
            showError("Terjadi kesalahan: ${e.message}")
        }
    }
    
    private fun showRoleError(userRole: String?) {
        binding.progressBar.visibility = View.GONE
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvEmpty.text = "Fitur ini hanya untuk Mahasiswa.\nAnda login sebagai: ${userRole ?: "Unknown"}"
        binding.recyclerViewEnrollments.visibility = View.GONE
        binding.swipeRefresh.isEnabled = false
    }
    
    private fun showError(message: String) {
        binding.progressBar.visibility = View.GONE
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvEmpty.text = message
        binding.recyclerViewEnrollments.visibility = View.GONE
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
    
    private fun setupRecyclerView() {
        enrollmentAdapter = EnrollmentAdapter(emptyList())
        binding.recyclerViewEnrollments.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = enrollmentAdapter
        }
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            if (isMahasiswa) {
                viewModel.getMyEnrollments()
            }
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                try {
                    viewModel.enrollmentState.collect { state ->
                        // Safety check: pastikan binding masih valid
                        if (_binding == null) return@collect
                        
                        when (state) {
                            is EnrollmentState.Loading -> {
                                binding.progressBar.visibility = View.VISIBLE
                                binding.tvEmpty.visibility = View.GONE
                            }
                            is EnrollmentState.Success -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                                
                                if (state.enrollments.isEmpty()) {
                                    binding.tvEmpty.visibility = View.VISIBLE
                                    binding.tvEmpty.text = "Belum ada pendaftaran kelas"
                                    binding.recyclerViewEnrollments.visibility = View.GONE
                                } else {
                                    binding.tvEmpty.visibility = View.GONE
                                    binding.recyclerViewEnrollments.visibility = View.VISIBLE
                                    enrollmentAdapter.updateEnrollments(state.enrollments)
                                }
                            }
                            is EnrollmentState.Error -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                                binding.tvEmpty.visibility = View.VISIBLE
                                binding.tvEmpty.text = state.message
                                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                            }
                            else -> {
                                binding.progressBar.visibility = View.GONE
                                binding.swipeRefresh.isRefreshing = false
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MyEnrollmentsFragment", "Error observing: ${e.message}", e)
                    if (_binding != null) {
                        binding.progressBar.visibility = View.GONE
                        binding.swipeRefresh.isRefreshing = false
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text = "Terjadi kesalahan: ${e.message}"
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Only refresh if user is MAHASISWA
        if (isMahasiswa && _binding != null) {
            try {
                viewModel.getMyEnrollments()
            } catch (e: Exception) {
                Log.e("MyEnrollmentsFragment", "Error in onResume: ${e.message}", e)
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
