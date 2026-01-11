package com.stis.learninghub.ui.courses

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.CourseSessionResponse
import com.stis.learninghub.databinding.ItemSessionBinding
import com.stis.learninghub.utils.FormatUtils

class SessionAdapter(
    private var sessions: List<CourseSessionResponse>,
    private val onMaterialClick: (String) -> Unit,
    private val onRecordingClick: (String) -> Unit,
    private val onReviewClick: (Long) -> Unit
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {
    
    private var reviewedSessionIds = setOf<Long>() // Track reviewed sessions
    
    fun updateReviewedSessions(reviewedIds: Set<Long>) {
        reviewedSessionIds = reviewedIds
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemSessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SessionViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(sessions[position])
    }
    
    override fun getItemCount(): Int = sessions.size
    
    fun updateSessions(newSessions: List<CourseSessionResponse>) {
        sessions = newSessions
        notifyDataSetChanged()
    }
    
    inner class SessionViewHolder(
        private val binding: ItemSessionBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(session: CourseSessionResponse) {
            binding.tvSessionNumber.text = "Pertemuan ${session.sessionNumber}"
            binding.tvTopic.text = session.topic ?: "-"
            binding.tvDate.text = FormatUtils.formatDateTime(session.scheduledDate)
            
            // Material link button - always visible with status indicator
            binding.btnMaterial.visibility = View.VISIBLE
            val hasMaterial = !session.materialLink.isNullOrBlank()
            
            if (hasMaterial) {
                binding.btnMaterial.text = "📄 Materi"
                binding.btnMaterial.isEnabled = true
                binding.btnMaterial.alpha = 1.0f
                binding.btnMaterial.setOnClickListener {
                    onMaterialClick(session.materialLink!!)
                }
            } else {
                binding.btnMaterial.text = "📄 Belum Tersedia"
                binding.btnMaterial.isEnabled = false
                binding.btnMaterial.alpha = 0.5f
            }
            
            // Recording link button - always visible with status indicator
            binding.btnRecording.visibility = View.VISIBLE
            val hasRecording = !session.recordingLink.isNullOrBlank()
            
            if (hasRecording) {
                binding.btnRecording.text = "🎥 Rekaman"
                binding.btnRecording.isEnabled = true
                binding.btnRecording.alpha = 1.0f
                binding.btnRecording.setOnClickListener {
                    onRecordingClick(session.recordingLink!!)
                }
            } else {
                binding.btnRecording.text = "🎥 Belum Tersedia"
                binding.btnRecording.isEnabled = false
                binding.btnRecording.alpha = 0.5f
            }
            
            // Review button (available if session date has passed)
            val isPast = session.scheduledDate?.let {
                try {
                    java.time.LocalDateTime.parse(it.replace(" ", "T")).isBefore(java.time.LocalDateTime.now())
                } catch (e: Exception) {
                    false
                }
            } ?: false
            
            val alreadyReviewed = reviewedSessionIds.contains(session.id)
            
            if (isPast) {
                binding.btnReview.visibility = View.VISIBLE
                
                if (alreadyReviewed) {
                    // Already reviewed - show disabled button
                    binding.btnReview.text = "✅ SUDAH DIREVIEW"
                    binding.btnReview.isEnabled = false
                    binding.btnReview.alpha = 0.6f
                } else {
                    // Not yet reviewed - show active button
                    binding.btnReview.text = "⭐ REVIEW"
                    binding.btnReview.isEnabled = true
                    binding.btnReview.alpha = 1.0f
                    binding.btnReview.setOnClickListener {
                        onReviewClick(session.id)
                    }
                }
            } else {
                binding.btnReview.visibility = View.GONE
            }
        }
    }
}
