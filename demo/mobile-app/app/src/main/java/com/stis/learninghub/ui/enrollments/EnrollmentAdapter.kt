package com.stis.learninghub.ui.enrollments

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.R
import com.stis.learninghub.data.model.EnrollmentResponse
import com.stis.learninghub.databinding.ItemEnrollmentBinding
import com.stis.learninghub.ui.courses.DigitalClassroomActivity
import com.stis.learninghub.ui.reviews.CreateReviewActivity
import com.stis.learninghub.utils.FormatUtils

class EnrollmentAdapter(
    private var enrollments: List<EnrollmentResponse>
) : RecyclerView.Adapter<EnrollmentAdapter.EnrollmentViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EnrollmentViewHolder {
        val binding = ItemEnrollmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EnrollmentViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: EnrollmentViewHolder, position: Int) {
        holder.bind(enrollments[position])
    }
    
    override fun getItemCount(): Int = enrollments.size
    
    fun updateEnrollments(newEnrollments: List<EnrollmentResponse>) {
        enrollments = newEnrollments
        notifyDataSetChanged()
    }
    
    class EnrollmentViewHolder(
        private val binding: ItemEnrollmentBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(enrollment: EnrollmentResponse) {
            // Use courseName from enrollment (not nested course object)
            binding.tvCourseName.text = enrollment.courseName ?: "Mata Kuliah"
            binding.tvAmount.text = FormatUtils.formatPrice(enrollment.amount)
            binding.tvStatus.text = FormatUtils.getPaymentStatusText(enrollment.paymentStatus)
            binding.tvDate.text = "Daftar: ${FormatUtils.formatDateOnly(enrollment.createdAt)}"
            
            // Set status color
            val colorRes = FormatUtils.getPaymentStatusColor(enrollment.paymentStatus)
            binding.tvStatus.setTextColor(ContextCompat.getColor(binding.root.context, colorRes))
            
            // Show "Akses Materi" button if verified AND courseId exists
            if (enrollment.paymentStatus == "VERIFIED" && enrollment.courseId != null) {
                binding.btnAccessMaterial.visibility = View.VISIBLE
                binding.btnAccessMaterial.setOnClickListener {
                    val context = binding.root.context
                    val intent = Intent(context, DigitalClassroomActivity::class.java).apply {
                        putExtra("COURSE_ID", enrollment.courseId)
                        putExtra("ENROLLMENT_ID", enrollment.id)
                    }
                    context.startActivity(intent)
                }
            } else {
                binding.btnAccessMaterial.visibility = View.GONE
            }
            
            // REMOVED: Review button - user should access material first, 
            // then review specific sessions from DigitalClassroom
            binding.btnReview.visibility = View.GONE
            
            // Show upload button if pending
            if (enrollment.paymentStatus == "PENDING") {
                binding.btnUpload.visibility = View.VISIBLE
                binding.btnUpload.setOnClickListener {
                    val context = binding.root.context
                    val intent = Intent(context, EnrollmentActivity::class.java).apply {
                        putExtra("ENROLLMENT_ID", enrollment.id)
                    }
                    context.startActivity(intent)
                }
            } else {
                binding.btnUpload.visibility = View.GONE
            }
        }
    }
}
