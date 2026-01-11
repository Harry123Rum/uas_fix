package com.stis.learninghub.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.stis.learninghub.data.model.CourseSessionResponse
import com.stis.learninghub.databinding.ItemAdminSessionBinding
import com.stis.learninghub.utils.FormatUtils

class AdminSessionAdapter(
    private var sessions: List<CourseSessionResponse>,
    private val onEditClick: (CourseSessionResponse) -> Unit,
    private val onDeleteClick: (CourseSessionResponse) -> Unit
) : RecyclerView.Adapter<AdminSessionAdapter.ViewHolder>() {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminSessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(sessions[position])
    }
    
    override fun getItemCount(): Int = sessions.size
    
    fun updateSessions(newSessions: List<CourseSessionResponse>) {
        sessions = newSessions
        notifyDataSetChanged()
    }
    
    inner class ViewHolder(
        private val binding: ItemAdminSessionBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(session: CourseSessionResponse) {
            binding.tvSessionNumber.text = "Pertemuan ${session.sessionNumber}"
            binding.tvTopic.text = session.topic ?: "-"
            binding.tvDate.text = FormatUtils.formatDateTime(session.scheduledDate)
            
            // Material link status
            if (!session.materialLink.isNullOrBlank()) {
                binding.tvMaterialStatus.text = "✅ Materi: Tersedia"
                binding.tvMaterialStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            } else {
                binding.tvMaterialStatus.text = "❌ Materi: Belum ada"
                binding.tvMaterialStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
            }
            
            // Recording link status
            if (!session.recordingLink.isNullOrBlank()) {
                binding.tvRecordingStatus.text = "✅ Rekaman: Tersedia"
                binding.tvRecordingStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            } else {
                binding.tvRecordingStatus.text = "❌ Rekaman: Belum ada"
                binding.tvRecordingStatus.setTextColor(android.graphics.Color.parseColor("#F44336"))
            }
            
            // Click listeners
            binding.btnEdit.setOnClickListener {
                onEditClick(session)
            }
            
            binding.btnDelete.setOnClickListener {
                AlertDialog.Builder(binding.root.context)
                    .setTitle("Hapus Sesi")
                    .setMessage("Apakah Anda yakin ingin menghapus sesi pertemuan ${session.sessionNumber}?")
                    .setPositiveButton("Hapus") { _, _ ->
                        onDeleteClick(session)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }
}
