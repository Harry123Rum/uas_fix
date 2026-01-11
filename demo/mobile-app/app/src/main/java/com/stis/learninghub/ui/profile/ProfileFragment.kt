package com.stis.learninghub.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.stis.learninghub.databinding.FragmentProfileBinding
import com.stis.learninghub.ui.auth.AuthViewModel
import com.stis.learninghub.ui.auth.AuthViewModelFactory
import com.stis.learninghub.ui.auth.LoginActivity
import com.stis.learninghub.ui.auth.ProfileState
import com.stis.learninghub.utils.TokenManager
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {
    
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(requireContext())
    }
    
    private lateinit var tokenManager: TokenManager
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        tokenManager = TokenManager(requireContext())
        
        setupListeners()
        observeViewModel()
        
        // Profile will be loaded in onResume()
    }
    
    private fun setupListeners() {
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        
        binding.btnChangePassword.setOnClickListener {
            startActivity(Intent(requireContext(), ChangePasswordActivity::class.java))
        }
        
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profileState.collect { state ->
                    when (state) {
                        is ProfileState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is ProfileState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            displayProfile(state.profile)
                        }
                        is ProfileState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(context, state.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            binding.progressBar.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }
    
    private fun displayProfile(profile: com.stis.learninghub.data.model.UserResponse) {
        binding.tvUsername.text = profile.username
        binding.tvFullName.text = profile.fullName
        binding.tvEmail.text = profile.email
        binding.tvRole.text = profile.role
        binding.tvPhone.text = profile.phoneNumber ?: "-"
        
        when (profile.role) {
            "MAHASISWA" -> {
                binding.tvNimLabel.visibility = View.VISIBLE
                binding.tvNim.visibility = View.VISIBLE
                binding.tvNim.text = profile.nim ?: "-"
            }
            "TUTOR" -> {
                binding.tvExpertiseLabel.visibility = View.VISIBLE
                binding.tvExpertise.visibility = View.VISIBLE
                binding.tvExpertise.text = profile.expertise ?: "-"
            }
        }
    }
    
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin logout?")
            .setPositiveButton("Ya") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
    
    private fun performLogout() {
        lifecycleScope.launch {
            viewModel.logout()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }
    
    override fun onResume() {
        super.onResume()
        viewModel.getProfile()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
