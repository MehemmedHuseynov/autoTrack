package maqa.autotrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(
        name = "ChangePasswordRequest",
        description = "Login olmuş istifadəçi üçün şifrə dəyişmə request modeli"
)
public class ChangePasswordRequest {

    @Schema(
            description = "Cari (köhnə) şifrə",
            example = "******",
            format = "password",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Köhnə şifrə boş ola bilməz")
    private String oldPassword;

    @Schema(
            description = "Yeni şifrə (ən az 1 böyük hərf və 1 xüsusi simvol: . , ! ?)",
            example = "Aa.!aaaa",
            format = "password",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Yeni şifrə boş ola bilməz")
    @Size(min = 8, max = 64, message = "Şifrə 8–64 simvol arasında olmalıdır")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[\\.,!\\?]).{8,}$",
            message = "Şifrə ən az 1 böyük hərf və ən az 1 xüsusi simvol (. , ! ?) içərməlidir"
    )
    private String newPassword;
}
