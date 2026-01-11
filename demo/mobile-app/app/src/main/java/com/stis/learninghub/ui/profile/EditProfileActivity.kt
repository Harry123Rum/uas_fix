package com.stis.learninghub.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.data.model.UpdateProfileRequest
import com.stis.learninghub.databinding.ActivityEditProfileBinding
import com.stis.learninghub.ui.auth.AuthViewModel
import com.stis.learninghub.ui.auth.AuthViewModelFactory
import com.stis.learninghub.ui.auth.ProfileState
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(this)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Edit Profil"
        
        setupListeners()
        observeViewModel()
        
        viewModel.getProfile()
    }
    
    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            
            val request = UpdateProfileRequest(
                fullName = fullName.ifEmpty { null },
                email = email.ifEmpty { null },
                phoneNumber = phone.ifEmpty { null }
            )
            
            viewModel.updateProfile(request)
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.profileState.collect { state ->
                when (state) {
                    is ProfileState.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSave.isEnabled = false
                    }
                    is ProfileState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        displayProfile(state.profile)
                    }
                    is ProfileState.Updated -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        Toast.makeText(this@EditProfileActivity, "Profil berhasil diupdate", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is ProfileState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        Toast.makeText(this@EditProfileActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                    }
                }
            }
        }
    }
    
    private fun displayProfile(profile: com.stis.learninghub.data.model.UserResponse) {
        binding.etFullName.setText(profile.fullName)
        binding.etEmail.setText(profile.email)
        binding.etPhone.setText(profile.phoneNumber ?: "")
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
