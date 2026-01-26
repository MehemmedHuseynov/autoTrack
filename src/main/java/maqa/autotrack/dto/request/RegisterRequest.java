package maqa.autotrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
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
@Schema(name = "RegisterRequest", description = "Qeydiyyat üçün request modeli")
public class RegisterRequest {

    @Schema(
            description = "İstifadəçinin email ünvanı",
            example = "maqa@example.com",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Email boş ola bilməz")
    @Email(message = "Zəhmət olmasa, düzgün e-poçt ünvanı daxil edin")
    private String email;

    @Schema(
            description = "Şifrə (ən az 8 simvol; 1 böyük, 1 kiçik, 1 rəqəm, 1 xüsusi simvol)",
            example = "Aa1@aaaa",
            format = "password",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Şifrə boş ola bilməz")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[\\W_]).{8,}$",
            message = "Şifrə ən az 8 simvol olmalı, 1 böyük hərf, 1 kiçik hərf, 1 rəqəm və 1 xüsusi simvol daxil etməlidir"
    )
    private String password;

    @Schema(
            description = "İstifadəçinin adı",
            example = "Maqa",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Ad boş ola bilməz")
    @Size(min = 2, max = 50, message = "Ad 2–50 simvol arasında olmalıdır")
    @Pattern(regexp = "^[\\p{L}]+$", message = "Ad yalnız hərflərdən ibarət olmalıdır")
    private String firstName;

    @Schema(
            description = "İstifadəçinin soyadı",
            example = "Quseynov",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Soyad boş ola bilməz")
    @Size(min = 2, max = 50, message = "Soyad 2–50 simvol arasında olmalıdır")
    @Pattern(regexp = "^[\\p{L}]+$", message = "Soyad yalnız hərflərdən ibarət olmalıdır")
    private String lastName;

    @Schema(
            description = "Telefon nömrəsi (+994 ilə başlayır və 9 rəqəm)",
            example = "+994501234567",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "Telefon nömrəsi boş ola bilməz")
    @Pattern(
            regexp = "^\\+994\\d{9}$",
            message = "Telefon nömrəsi +994 ilə başlamalı və sonra 9 rəqəm olmalıdır. Məs: +994501234567"
    )
    private String phone;
}
