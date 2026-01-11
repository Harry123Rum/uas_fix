package ac.id.stis.learninghub.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank(message = "Username tidak boleh kosong")
    @Size(min = 3, max = 50, message = "Username harus 3-50 karakter")
    private String username;

    @NotBlank(message = "Email tidak boleh kosong")
    @Email(message = "Format email tidak valid")
    private String email;

    @NotBlank(message = "Password tidak boleh kosong")
    @Size(min = 6, message = "Password minimal 6 karakter")
    private String password;

    @NotBlank(message = "Nama lengkap tidak boleh kosong")
    private String fullName;

    @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Format nomor telepon tidak valid")
    private String phoneNumber;

    @NotBlank(message = "Role harus dipilih")
    @Pattern(regexp = "MAHASISWA|TUTOR", message = "Role harus MAHASISWA atau TUTOR")
    private String role;

    private String nim;
    private String expertise;
}