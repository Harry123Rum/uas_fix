package ac.id.stis.learninghub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String name;
    private String description;
    private TutorBasicInfo tutor;
    private BigDecimal price;
    private String semester;
    private String status;
    private Integer totalSessions;
    private Integer enrolledStudents;
    private Integer maxStudents;
    private Double averageRating;
    private LocalDateTime createdAt;
}