package maqa.autotrack.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Email boş ola bilmez")
    @Email(message = "Zəhmət olmasa, düzgün e‑poçt ünvanı daxil edin")
    private String email;

    @NotBlank(message = "Şifre boş ola bilmez")
    @Size(min = 6, message = "Şifrə ən az 6 simvol olmalıdır")
    private String password;

    @NotBlank(message = "Ad boş ola bilmez")
    @Size(min = 2, max = 100, message = "Ad 2–100 simvol arasında olmalıdır")
    private String firstName;

    @NotBlank(message = "Soyad boş ola bilmez")
    @Size(min = 2, max = 100, message = "Soyad 2–100 simvol arasında olmalıdır")
    private String lastName;

    @Size(max = 20, message = "Telefon nömrəsi maksimum 20 simvol ola bilər")
    private String phone;
}