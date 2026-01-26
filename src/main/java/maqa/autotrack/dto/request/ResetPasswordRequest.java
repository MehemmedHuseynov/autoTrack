package maqa.autotrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "Token boş ola bilməz")
    private String token;

    @NotBlank(message = "Yeni şifrə boş ola bilməz")
    @Size(min = 8, max = 64, message = "Şifrə 8–64 simvol arasında olmalıdır")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[\\.,!\\?]).{8,}$",
            message = "Şifrə ən az 1 böyük hərf və ən az 1 xüsusi simvol (. , ! ?) içərməlidir"
    )
    private String newPassword;
}
