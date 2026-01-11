package com.stis.learninghub.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.stis.learninghub.R
import com.stis.learninghub.databinding.ActivityRegisterBinding
import com.stis.learninghub.data.model.RegisterRequest
import com.stis.learninghub.ui.MainActivity
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(this)
    }
    
    private var selectedRole = "MAHASISWA"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupRoleSpinner()
        setupListeners()
        observeViewModel()
    }
    
    private fun setupRoleSpinner() {
        val roles = arrayOf("MAHASISWA", "TUTOR")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRole.adapter = adapter
        
        binding.spinnerRole.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedRole = roles[position]
                updateFieldVisibility()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        })
    }
    
    private fun updateFieldVisibility() {
        when (selectedRole) {
            "MAHASISWA" -> {
                binding.tilNim.visibility = View.VISIBLE
                binding.tilExpertise.visibility = View.GONE
            }
            "TUTOR" -> {
                binding.tilNim.visibility = View.GONE
                binding.tilExpertise.visibility = View.VISIBLE
            }
        }
    }
    
    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val fullName = binding.etFullName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val nim = binding.etNim.text.toString().trim()
            val expertise = binding.etExpertise.text.toString().trim()
            
            if (validateInputs(username, email, password, fullName, phone)) {
                val request = RegisterRequest(
                    username = username,
                    email = email,
                    password = password,
                    fullName = fullName,
                    phoneNumber = phone,
                    role = selectedRole,
                    nim = if (selectedRole == "MAHASISWA") nim else null,
                    expertise = if (selectedRole == "TUTOR") expertise else null
                )
                viewModel.register(request)
            }
        }
        
        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
    
    private fun validateInputs(username: String, email: String, password: String, fullName: String, phone: String): Boolean {
        when {
            username.isEmpty() -> {
                binding.etUsername.error = "Username required"
                return false
            }
            email.isEmpty() -> {
                binding.etEmail.error = "Email required"
                return false
            }
            password.isEmpty() -> {
                binding.etPassword.error = "Password required"
                return false
            }
            password.length < 6 -> {
                binding.etPassword.error = "Password minimal 6 karakter"
                return false
            }
            fullName.isEmpty() -> {
                binding.etFullName.error = "Nama lengkap required"
                return false
            }
            phone.isEmpty() -> {
                binding.etPhone.error = "Nomor telepon required"
                return false
            }
            selectedRole == "MAHASISWA" && binding.etNim.text.toString().isEmpty() -> {
                binding.etNim.error = "NIM required untuk mahasiswa"
                return false
            }
        }
        return true
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.registerState.collect { state ->
                when (state) {
                    is AuthState.Loading -> showLoading(true)
                    is AuthState.Success -> {
                        showLoading(false)
                        
                        // Check user role
                        when (state.role) {
                            "TUTOR" -> {
                                // TUTOR needs admin approval
                                androidx.appcompat.app.AlertDialog.Builder(this@RegisterActivity)
                                    .setTitle("Registrasi Berhasil")
                                    .setMessage("Akun tutor Anda berhasil didaftarkan.\n\nSilakan tunggu verifikasi dari admin sebelum dapat login.\n\nAnda akan dihubungi melalui email setelah akun disetujui.")
                                    .setCancelable(false)
                                    .setPositiveButton("OK") { _, _ ->
                                        navigateToLogin()
                                    }
                                    .show()
                            }
                            "MAHASISWA" -> {
                                // MAHASISWA can login immediately
                                Toast.makeText(this@RegisterActivity, "Registrasi berhasil!", Toast.LENGTH_SHORT).show()
                                navigateToMain()
                            }
                            else -> {
                                // Default: redirect to login
                                Toast.makeText(this@RegisterActivity, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show()
                                navigateToLogin()
                            }
                        }
                    }
                    is AuthState.Error -> {
                        showLoading(false)
                        Toast.makeText(this@RegisterActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                    else -> showLoading(false)
                }
            }
        }
    }
    
    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !isLoading
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
