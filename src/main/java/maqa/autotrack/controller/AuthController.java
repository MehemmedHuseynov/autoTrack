package maqa.autotrack.controller;

import maqa.autotrack.dto.request.*;
import maqa.autotrack.dto.Response.ApiResponse;
import maqa.autotrack.dto.Response.AuthResponse;
import maqa.autotrack.dto.request.*;
import maqa.autotrack.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication və Authorization endpoint-ləri
 * Bu endpoint-lər PUBLIC-dir (token tələb etmir)
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Kullanıcı qeydiyyatı, giriş və şifrə əməliyyatları")
public class AuthController {

    private final AuthService authService;

    /**
     * Yeni istifadəçi qeydiyyatı
     * POST /api/auth/register
     */
    @PostMapping("/register")
    @Operation(
            summary = "Yeni istifadəçi qeydiyyatı",
            description = "Email və şifrə ilə qeydiyyatdan keçin. Email-ə 6 rəqəmli doğrulama kodu göndəriləcək."
    )
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        ApiResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Email doğrulama
     * POST /api/auth/verify-email
     */
    @PostMapping("/verify-email")
    @Operation(
            summary = "Email doğrulama",
            description = "Email-ə göndərilən 6 rəqəmli kodu daxil edərək hesabı aktivləşdirin."
    )
    public ResponseEntity<ApiResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        ApiResponse response = authService.verifyEmail(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Doğrulama kodunu yenidən göndər
     * POST /api/auth/resend-code
     */
    @PostMapping("/resend-code")
    @Operation(
            summary = "Doğrulama kodunu yenidən göndər",
            description = "Əgər kod gəlməyibsə və ya müddəti dolubsa, yeni kod tələb edin."
    )
    public ResponseEntity<ApiResponse> resendVerificationCode(
            @Valid @RequestBody ResendVerificationRequest request) {
        ApiResponse response = authService.resendVerificationCode(request);
        return ResponseEntity.ok(response);
    }

    /**
     * İstifadəçi girişi
     * POST /api/auth/login
     */
    @PostMapping("/login")
    @Operation(
            summary = "İstifadəçi girişi",
            description = "Email və şifrə ilə giriş edin. JWT token qaytarılacaq."
    )
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Şifrəmi unutdum
     * POST /api/auth/forgot-password
     */
    @PostMapping("/forgot-password")
    @Operation(
            summary = "Şifrəmi unutdum",
            description = "Email-ə şifrə sıfırlama linki göndərilir."
    )
    public ResponseEntity<ApiResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        ApiResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Şifrəni sıfırla (token ilə)
     * POST /api/auth/reset-password
     */
    @PostMapping("/reset-password")
    @Operation(
            summary = "Şifrəni sıfırla",
            description = "Email-dən gələn token ilə yeni şifrə təyin edin."
    )
    public ResponseEntity<ApiResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        ApiResponse response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Şifrəni dəyiş (login olmuş istifadəçi üçün)
     * POST /api/auth/change-password
     * Bu endpoint TOKEN tələb edir!
     */
    @PostMapping("/change-password")
    @Operation(
            summary = "Şifrəni dəyiş",
            description = "Login olmuş istifadəçi üçün. Köhnə şifrəni daxil edərək yeni şifrə təyin edin. " +
                    "⚠️ Bu endpoint JWT token tələb edir!"
    )
    public ResponseEntity<ApiResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        ApiResponse response = authService.changePassword(request);
        return ResponseEntity.ok(response);
    }
}