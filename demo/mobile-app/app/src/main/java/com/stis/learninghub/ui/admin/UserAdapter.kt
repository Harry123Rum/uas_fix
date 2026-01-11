package com.stis.learninghub.ui.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.R
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.databinding.ItemUserBinding

class UserAdapter : ListAdapter<UserResponse, UserAdapter.UserViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UserViewHolder(
        private val binding: ItemUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(user: UserResponse) {
            binding.apply {
                tvUserName.text = user.fullName
                tvUserEmail.text = user.email
                tvUserPhone.text = user.phoneNumber ?: "-"
                tvRole.text = user.role
                
                // Set role badge color
                when (user.role) {
                    "ADMIN" -> tvRole.setBackgroundColor(Color.parseColor("#E91E63"))
                    "TUTOR" -> tvRole.setBackgroundColor(Color.parseColor("#FF9800"))
                    "MAHASISWA" -> tvRole.setBackgroundColor(Color.parseColor("#4CAF50"))
                }
                
                // Show approval status for tutors
                if (user.role == "TUTOR" && user.tutorStatus != null) {
                    tvApprovalStatus.visibility = View.VISIBLE
                    when (user.tutorStatus) {
                        "PENDING" -> {
                            tvApprovalStatus.text = "Status: Menunggu Persetujuan"
                            tvApprovalStatus.setTextColor(Color.parseColor("#FF9800"))
                        }
                        "APPROVED" -> {
                            tvApprovalStatus.text = "Status: Disetujui"
                            tvApprovalStatus.setTextColor(Color.parseColor("#4CAF50"))
                        }
                        "REJECTED" -> {
                            tvApprovalStatus.text = "Status: Ditolak"
                            tvApprovalStatus.setTextColor(Color.parseColor("#F44336"))
                        }
                    }
                } else {
                    tvApprovalStatus.visibility = View.GONE
                }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<UserResponse>() {
            override fun areItemsTheSame(oldItem: UserResponse, newItem: UserResponse): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: UserResponse, newItem: UserResponse): Boolean {
                return oldItem == newItem
            }
        }
    }
}
