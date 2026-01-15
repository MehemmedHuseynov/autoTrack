package maqa.autotrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * parolu  deyismek istediyinde DTO.
 * Token ile beraber yeni parol gönderilir.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "Token boş ola bilmez")
    private String token;

    @NotBlank(message = "Yeni şifre boş ola bilmez")
    @Size(min = 6, message = "Şifrə ən az 6 simvol olmalıdır")
    private String newPassword;
}