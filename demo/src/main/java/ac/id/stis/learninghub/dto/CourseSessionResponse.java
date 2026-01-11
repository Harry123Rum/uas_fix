package ac.id.stis.learninghub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseSessionResponse {
    private Long id;
    private Integer sessionNumber;
    private LocalDateTime scheduledDate;
    private String topic;
    private String materialLink;
    private String recordingLink;
    private String status;
    private boolean canReview;
}