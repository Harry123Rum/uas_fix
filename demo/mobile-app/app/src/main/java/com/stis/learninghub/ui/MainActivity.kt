package com.stis.learninghub.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.stis.learninghub.R
import com.stis.learninghub.databinding.ActivityMainBinding
import com.stis.learninghub.utils.TokenManager
import com.stis.learninghub.ui.admin.AdminFragment
import com.stis.learninghub.ui.auth.LoginActivity
import com.stis.learninghub.ui.courses.HomeFragment
import com.stis.learninghub.ui.enrollments.MyEnrollmentsFragment
import com.stis.learninghub.ui.profile.ProfileFragment
import com.stis.learninghub.ui.tutor.TutorFragment
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var tokenManager: TokenManager
    private var userRole: String? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            tokenManager = TokenManager(this)
            
            // Get user role
            lifecycleScope.launch {
                userRole = tokenManager.getRole()
                
                // Check if user is logged in
                if (userRole == null) {
                    navigateToLogin()
                    return@launch
                }
                
                setupRoleBasedNavigation()
                
                // Load default fragment
                if (savedInstanceState == null) {
                    loadFragment(HomeFragment())
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate: ${e.message}", e)
            navigateToLogin()
        }
    }
    
    private fun setupRoleBasedNavigation() {
        val menu = binding.bottomNavigation.menu
        menu.clear()
        
        when (userRole) {
            "MAHASISWA" -> {
                // Mahasiswa: Beranda, Kelas Saya, Profil
                menu.add(Menu.NONE, R.id.nav_home, 0, "Beranda").setIcon(android.R.drawable.ic_menu_view)
                menu.add(Menu.NONE, R.id.nav_my_enrollments, 1, "Kelas Saya").setIcon(android.R.drawable.ic_menu_my_calendar)
                menu.add(Menu.NONE, R.id.nav_profile, 2, "Profil").setIcon(android.R.drawable.ic_menu_preferences)
            }
            "TUTOR" -> {
                // Tutor: Beranda, Dashboard, Profil
                menu.add(Menu.NONE, R.id.nav_home, 0, "Beranda").setIcon(android.R.drawable.ic_menu_view)
                menu.add(Menu.NONE, 1001, 1, "Dashboard").setIcon(android.R.drawable.ic_menu_my_calendar)
                menu.add(Menu.NONE, R.id.nav_profile, 2, "Profil").setIcon(android.R.drawable.ic_menu_preferences)
            }
            "ADMIN" -> {
                // Admin: Beranda, Admin Panel, Profil
                menu.add(Menu.NONE, R.id.nav_home, 0, "Beranda").setIcon(android.R.drawable.ic_menu_view)
                menu.add(Menu.NONE, 1002, 1, "Admin").setIcon(android.R.drawable.ic_menu_manage)
                menu.add(Menu.NONE, R.id.nav_profile, 2, "Profil").setIcon(android.R.drawable.ic_menu_preferences)
            }
        }
        
        setupBottomNavigation()
    }
    
    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            try {
                when (item.itemId) {
                    R.id.nav_home -> {
                        loadFragment(HomeFragment())
                        true
                    }
                    R.id.nav_my_enrollments -> {
                        loadFragment(MyEnrollmentsFragment())
                        true
                    }
                    1001 -> { // nav_tutor_dashboard
                        loadFragment(TutorFragment())
                        true
                    }
                    1002 -> { // nav_admin
                        loadFragment(AdminFragment())
                        true
                    }
                    R.id.nav_profile -> {
                        loadFragment(ProfileFragment())
                        true
                    }
                    else -> false
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "Error switching fragment: ${e.message}", e)
                false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commitAllowingStateLoss()  // Changed from commit() to commitAllowingStateLoss()
        } catch (e: Exception) {
            Log.e("MainActivity", "Error loading fragment: ${e.message}", e)
        }
    }
    
    private fun navigateToLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
