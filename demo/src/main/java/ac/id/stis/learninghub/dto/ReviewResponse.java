package ac.id.stis.learninghub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long sessionId; // Add session ID for tracking
    private String studentName;
    private Integer sessionNumber;
    private String sessionTopic;
    private Integer rating;
    private String comment;
    private String status;
    private LocalDateTime createdAt;
}