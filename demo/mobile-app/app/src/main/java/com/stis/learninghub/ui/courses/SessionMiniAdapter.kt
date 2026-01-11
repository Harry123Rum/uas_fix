package com.stis.learninghub.ui.courses

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.CourseSessionResponse
import com.stis.learninghub.databinding.ItemSessionMiniBinding
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class SessionMiniAdapter : RecyclerView.Adapter<SessionMiniAdapter.SessionViewHolder>() {
    
    private var sessions = listOf<CourseSessionResponse>()
    
    fun submitList(list: List<CourseSessionResponse>) {
        sessions = list
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemSessionMiniBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SessionViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        holder.bind(sessions[position])
    }
    
    override fun getItemCount() = sessions.size
    
    class SessionViewHolder(private val binding: ItemSessionMiniBinding) : 
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(session: CourseSessionResponse) {
            binding.apply {
                tvSessionNumber.text = session.sessionNumber.toString()
                tvTopic.text = session.topic ?: "Belum ada topik"
                
                // Format date
                try {
                    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
                    val dateTime = LocalDateTime.parse(session.scheduledDate)
                    tvDate.text = dateTime.format(formatter)
                } catch (e: Exception) {
                    tvDate.text = session.scheduledDate?.substring(0, 16)?.replace("T", " ") ?: "-"
                }
            }
        }
    }
}
