package ac.id.stis.learninghub.dto;

import lombok.Data;

@Data
public class UpdateSessionRequest {
    private String topic;
    private String scheduledDate; // Format: "2025-10-01 14:00:00"
    private String materialLink;   // Link Google Drive
    private String recordingLink;  // Link Zoom/YouTube
}
