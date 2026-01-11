package com.stis.learninghub.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.CourseResponse
import com.stis.learninghub.databinding.ItemAdminCourseBinding
import com.stis.learninghub.utils.FormatUtils

class AdminCourseAdapter(
    private var courses: List<CourseResponse>,
    private val onCourseClick: (CourseResponse) -> Unit,
    private val onEditClick: (CourseResponse) -> Unit,
    private val onDeleteClick: (CourseResponse) -> Unit
) : RecyclerView.Adapter<AdminCourseAdapter.ViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminCourseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(courses[position])
    }
    
    override fun getItemCount(): Int = courses.size
    
    fun updateCourses(newCourses: List<CourseResponse>) {
        courses = newCourses
        notifyDataSetChanged()
    }
    
    inner class ViewHolder(
        private val binding: ItemAdminCourseBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(course: CourseResponse) {
            binding.tvCourseName.text = course.name
            binding.tvTutorName.text = "Tutor: ${course.tutor?.fullName ?: "-"}"
            binding.tvPrice.text = FormatUtils.formatPrice(course.price)
            binding.tvSemester.text = course.semester
            binding.tvEnrollment.text = "${course.enrolledStudents}/${course.maxStudents} mahasiswa"
            binding.tvStatus.text = course.status
            
            // Status color
            val statusColor = when (course.status) {
                "ACTIVE" -> android.graphics.Color.parseColor("#4CAF50")
                "ARCHIVED" -> android.graphics.Color.parseColor("#9E9E9E")
                else -> android.graphics.Color.parseColor("#FF9800")
            }
            binding.tvStatus.setTextColor(statusColor)
            
            // Click listeners
            binding.root.setOnClickListener {
                onCourseClick(course)
            }
            
            binding.btnEdit.setOnClickListener {
                onEditClick(course)
            }
            
            binding.btnDelete.setOnClickListener {
                // Confirm before delete
                AlertDialog.Builder(binding.root.context)
                    .setTitle("Hapus Kelas")
                    .setMessage("Apakah Anda yakin ingin menghapus kelas \"${course.name}\"?")
                    .setPositiveButton("Hapus") { _, _ ->
                        onDeleteClick(course)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }
}
