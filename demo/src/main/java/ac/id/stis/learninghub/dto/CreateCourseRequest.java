package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCourseRequest {
    @NotBlank(message = "Nama mata kuliah tidak boleh kosong")
    private String name;

    @NotBlank(message = "Deskripsi tidak boleh kosong")
    private String description;

    @NotNull(message = "ID Tutor tidak boleh kosong")
    private Long tutorId;

    @NotNull(message = "Harga tidak boleh kosong")
    @DecimalMin(value = "0.0", message = "Harga harus positif")
    private BigDecimal price;

    @NotBlank(message = "Semester tidak boleh kosong")
    private String semester;

    @Min(value = 1, message = "Total sesi minimal 1")
    @Max(value = 12, message = "Total sesi maksimal 12")
    private Integer totalSessions = 6;

    @Min(value = 1, message = "Kapasitas minimal 1")
    private Integer maxStudents = 50;
}