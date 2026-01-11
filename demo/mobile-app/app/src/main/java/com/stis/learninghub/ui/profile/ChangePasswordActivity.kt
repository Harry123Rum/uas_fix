package com.stis.learninghub.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.databinding.ActivityChangePasswordBinding
import com.stis.learninghub.ui.auth.AuthViewModel
import com.stis.learninghub.ui.auth.AuthViewModelFactory
import com.stis.learninghub.ui.auth.ProfileState
import kotlinx.coroutines.launch

class ChangePasswordActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityChangePasswordBinding
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(this)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ubah Password"
        
        setupListeners()
        observeViewModel()
    }
    
    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val oldPassword = binding.etOldPassword.text.toString()
            val newPassword = binding.etNewPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()
            
            when {
                oldPassword.isEmpty() -> {
                    binding.etOldPassword.error = "Password lama required"
                    binding.etOldPassword.requestFocus()
                }
                newPassword.isEmpty() -> {
                    binding.etNewPassword.error = "Password baru required"
                    binding.etNewPassword.requestFocus()
                }
                newPassword.length < 6 -> {
                    binding.etNewPassword.error = "Password minimal 6 karakter"
                    binding.etNewPassword.requestFocus()
                }
                newPassword != confirmPassword -> {
                    binding.etConfirmPassword.error = "Password tidak cocok"
                    binding.etConfirmPassword.requestFocus()
                }
                else -> {
                    viewModel.changePassword(oldPassword, newPassword)
                }
            }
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
                    is ProfileState.PasswordChanged -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        Toast.makeText(this@ChangePasswordActivity, "Password berhasil diubah", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is ProfileState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                        Toast.makeText(this@ChangePasswordActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSave.isEnabled = true
                    }
                }
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
