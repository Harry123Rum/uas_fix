package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadPaymentRequest {
    @NotBlank(message = "URL bukti pembayaran tidak boleh kosong")
    private String paymentProofUrl;
}