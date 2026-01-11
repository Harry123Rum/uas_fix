package com.stis.learninghub.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.UserResponse
import com.stis.learninghub.databinding.ItemPendingTutorBinding

class PendingTutorAdapter(
    private val onApproveClick: (UserResponse) -> Unit,
    private val onRejectClick: (UserResponse) -> Unit
) : ListAdapter<UserResponse, PendingTutorAdapter.PendingTutorViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PendingTutorViewHolder {
        val binding = ItemPendingTutorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PendingTutorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PendingTutorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PendingTutorViewHolder(
        private val binding: ItemPendingTutorBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(tutor: UserResponse) {
            binding.apply {
                tvTutorName.text = tutor.fullName
                tvTutorEmail.text = tutor.email
                tvTutorPhone.text = tutor.phoneNumber ?: "-"

                btnApprove.setOnClickListener {
                    onApproveClick(tutor)
                }

                btnReject.setOnClickListener {
                    onRejectClick(tutor)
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
