package com.stis.learninghub.ui.courses

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.CourseResponse
import com.stis.learninghub.databinding.ItemCourseBinding
import com.stis.learninghub.utils.FormatUtils

class CourseAdapter(
    private var courses: List<CourseResponse>
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CourseViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(courses[position])
    }
    
    override fun getItemCount(): Int = courses.size
    
    fun updateCourses(newCourses: List<CourseResponse>) {
        courses = newCourses
        notifyDataSetChanged()
    }
    
    class CourseViewHolder(
        private val binding: ItemCourseBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(course: CourseResponse) {
            binding.tvCourseName.text = course.name
            binding.tvTutorName.text = "Tutor: ${course.tutor?.fullName ?: "-"}"
            binding.tvPrice.text = FormatUtils.formatPrice(course.price)
            binding.tvEnrolled.text = "${course.enrolledStudents}/${course.maxStudents} mahasiswa"
            
            binding.root.setOnClickListener {
                val context = binding.root.context
                val intent = Intent(context, CourseDetailActivity::class.java).apply {
                    putExtra("COURSE_ID", course.id)
                }
                context.startActivity(intent)
            }
        }
    }
}
