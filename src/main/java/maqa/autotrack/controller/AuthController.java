package maqa.autotrack.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import maqa.autotrack.dto.Response.AuthResponse;
import maqa.autotrack.dto.request.*;
import maqa.autotrack.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication və Authorization endpoint-ləri
 * PUBLIC endpoint-lər: register, login, verify, forgot, reset
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Qeydiyyat, giriş və şifrə əməliyyatları")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
            summary = "Register",
            description = "Email və şifrə ilə qeydiyyat. Email-ə 6 rəqəmli doğrulama kodu göndərilir."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "Created",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation / Bad Request",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/verify-email")
    @Operation(
            summary = "Verify Email",
            description = "Email-ə göndərilən 6 rəqəmli kodu daxil edərək hesabı aktivləşdirir."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid / Expired code",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.verifyEmail(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/resend-code")
    @Operation(
            summary = "Resend verification code",
            description = "Kod gəlməyibsə və ya vaxtı bitibsə yeni doğrulama kodu göndərir."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Bad Request",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "User not found",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> resendVerificationCode(
            @Valid @RequestBody ResendVerificationRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.resendVerificationCode(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Login",
            description = "Email və şifrə ilə giriş. JWT token qaytarır."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Wrong credentials",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Forgot password",
            description = "Email-ə şifrə sıfırlama linki göndərir (Gmail SMTP)."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation error",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.forgotPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Reset password",
            description = "Email-dən gələn token ilə yeni şifrə təyin edir."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Invalid/Expired token or validation error",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/change-password")
    @Operation(
            summary = "Change password",
            description = "Login olmuş istifadəçi üçün köhnə şifrə + yeni şifrə ilə dəyişir (JWT tələb edir)."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Bad request (wrong old password etc.)",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = maqa.autotrack.dto.Response.ApiResponse.class))
            )
    })
    public ResponseEntity<maqa.autotrack.dto.Response.ApiResponse> changePassword(
            @Valid @RequestBody ChangePasswordRequest request) {
        maqa.autotrack.dto.Response.ApiResponse response = authService.changePassword(request);
        return ResponseEntity.ok(response);
    }
}
