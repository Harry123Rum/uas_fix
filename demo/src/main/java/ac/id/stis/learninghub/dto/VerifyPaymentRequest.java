package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyPaymentRequest {
    @NotBlank(message = "Status tidak boleh kosong")
    @Pattern(regexp = "VERIFIED|REJECTED", message = "Status harus VERIFIED atau REJECTED")
    private String status;

    private String rejectionReason;
}