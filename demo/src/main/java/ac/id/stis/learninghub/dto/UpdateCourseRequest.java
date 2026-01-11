package ac.id.stis.learninghub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCourseRequest {
    private String name;
    private String description;
    private Long tutorId;
    private BigDecimal price;
    private String semester;
    private String status;
    private Integer maxStudents;
}