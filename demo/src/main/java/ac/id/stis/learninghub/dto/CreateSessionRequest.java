package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateSessionRequest {
    @NotNull(message = "Nomor sesi tidak boleh kosong")
    @Min(value = 1, message = "Nomor sesi minimal 1")
    private Integer sessionNumber;

    @NotBlank(message = "Tanggal jadwal tidak boleh kosong")
    private String scheduledDate;

    @NotBlank(message = "Topik tidak boleh kosong")
    private String topic;

    private String materialLink;
    private String recordingLink;
}