package com.stis.learninghub.ui.courses

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.ReviewResponse
import com.stis.learninghub.databinding.ItemReviewBinding
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class ReviewAdapter : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {
    
    private var reviews = listOf<ReviewResponse>()
    
    fun submitList(list: List<ReviewResponse>) {
        reviews = list
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReviewViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(reviews[position])
    }
    
    override fun getItemCount() = reviews.size
    
    class ReviewViewHolder(private val binding: ItemReviewBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(review: ReviewResponse) {
            binding.apply {
                tvStudentName.text = review.studentName
                tvSessionInfo.text = "Pertemuan ${review.sessionNumber}: ${review.sessionTopic}"
                tvComment.text = review.comment ?: "Tidak ada komentar"
                ratingBar.rating = review.rating.toFloat()
                
                // Format date
                try {
                    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))
                    val dateTime = LocalDateTime.parse(review.createdAt)
                    tvDate.text = dateTime.format(formatter)
                } catch (e: Exception) {
                    tvDate.text = review.createdAt.substring(0, 10)
                }
            }
        }
    }
}
