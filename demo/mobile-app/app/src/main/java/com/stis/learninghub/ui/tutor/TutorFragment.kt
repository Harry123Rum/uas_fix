package com.stis.learninghub.ui.tutor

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
import com.stis.learninghub.data.api.RetrofitClient
import com.stis.learninghub.data.repository.CourseRepository
import com.stis.learninghub.utils.TokenManager
import com.stis.learninghub.databinding.FragmentTutorBinding
import com.stis.learninghub.ui.courses.CourseViewModel
import com.stis.learninghub.ui.courses.CourseViewModelFactory
import kotlinx.coroutines.launch

class TutorFragment : Fragment() {

    private var _binding: FragmentTutorBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CourseViewModel by viewModels {
        CourseViewModelFactory(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTutorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        observeViewModel()
        viewModel.getTutorCourses()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.tutorCoursesState.collect { state ->
                    when (state) {
                        is CourseViewModel.TutorCoursesState.Idle -> {
                            binding.progressBar.visibility = View.GONE
                        }
                        
                        is CourseViewModel.TutorCoursesState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        
                        is CourseViewModel.TutorCoursesState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            
                            val courses = state.courses
                            // Hitung total mahasiswa dari semua kursus
                            val totalStudents = courses.sumOf { it.enrolledStudents }
                            
                            binding.tvCourseCount.text = "Total Kursus: ${courses.size}"
                            binding.tvStudentCount.text = "Total Mahasiswa: $totalStudents"
                        }
                        
                        is CourseViewModel.TutorCoursesState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                            Log.e("TutorFragment", "Error: ${state.message}")
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
