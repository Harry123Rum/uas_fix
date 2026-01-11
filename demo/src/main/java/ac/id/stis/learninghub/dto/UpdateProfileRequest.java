package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    @Size(message = "Nama lengkap tidak boleh kosong")
    private String fullName;

    @Email(message = "Format email tidak valid")
    private String email;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Format nomor telepon tidak valid")
    private String phoneNumber;

    @Size(min = 1, message = "NIM tidak boleh kosong jika diisi")
    private String nim; // Untuk Mahasiswa

    @Size(min = 1, message = "Keahlian tidak boleh kosong jika diisi")
    private String expertise; // Untuk Tutor
}
