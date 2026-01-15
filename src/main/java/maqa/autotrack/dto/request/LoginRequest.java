package maqa.autotrack.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    @NotBlank(message = "Email boş ola bilmez")
    @Email(message = "Zəhmət olmasa, düzgün e‑poçt ünvanı daxil edin")
    private String email;

    @NotBlank(message = "Şifre boş ola bilmez")
    private String password;
}