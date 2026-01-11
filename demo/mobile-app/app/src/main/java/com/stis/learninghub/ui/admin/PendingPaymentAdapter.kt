package com.stis.learninghub.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.EnrollmentResponse
import com.stis.learninghub.databinding.ItemPendingPaymentBinding
import java.text.SimpleDateFormat
import java.util.*

class PendingPaymentAdapter(
    private val onViewProofClick: (EnrollmentResponse) -> Unit,
    private val onVerifyClick: (EnrollmentResponse) -> Unit,
    private val onRejectClick: (EnrollmentResponse) -> Unit
) : ListAdapter<EnrollmentResponse, PendingPaymentAdapter.PendingPaymentViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendingPaymentViewHolder {
        val binding = ItemPendingPaymentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PendingPaymentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PendingPaymentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PendingPaymentViewHolder(
        private val binding: ItemPendingPaymentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(enrollment: EnrollmentResponse) {
            binding.apply {
                tvCourseName.text = enrollment.courseName ?: "Kursus"
                tvStudentName.text = "Mahasiswa" // Will be populated from backend
                tvEnrollmentDate.text = "Tanggal: ${formatDate(enrollment.createdAt)}"

                btnViewPaymentProof.setOnClickListener {
                    onViewProofClick(enrollment)
                }

                btnVerify.setOnClickListener {
                    onVerifyClick(enrollment)
                }

                btnReject.setOnClickListener {
                    onRejectClick(enrollment)
                }
            }
        }
        
        private fun formatDate(dateStr: String): String {
            return try {
                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val date = format.parse(dateStr)
                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date!!)
            } catch (e: Exception) {
                dateStr
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EnrollmentResponse>() {
            override fun areItemsTheSame(
                oldItem: EnrollmentResponse,
                newItem: EnrollmentResponse
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: EnrollmentResponse,
                newItem: EnrollmentResponse
            ): Boolean {
                return oldItem == newItem
            }
        }
    }
}
