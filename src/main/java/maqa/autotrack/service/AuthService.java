package maqa.autotrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import maqa.autotrack.dto.Response.ApiResponse;
import maqa.autotrack.dto.Response.AuthResponse;
import maqa.autotrack.dto.Response.UserResponse;
import maqa.autotrack.dto.request.*;
import maqa.autotrack.entity.User;
import maqa.autotrack.exception.BadRequestException;
import maqa.autotrack.exception.ResourceNotFoundException;
import maqa.autotrack.repository.UserRepository;
import maqa.autotrack.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    /* ================= REGISTER ================= */

    @Transactional
    public ApiResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Bu email artiq istifade olunur");
        }

        String code = generateVerificationCode();

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .enabled(false)
                .verificationCode(code)
                .verificationCodeExpiry(LocalDateTime.now().plusMinutes(15))
                .build();

        userRepository.save(user);

        emailService.sendVerificationEmail(
                user.getEmail(),
                code,
                user.getFirstName()
        );

        return ApiResponse.success(
                "Qeydiyyat ugurludur. Email-e gonderilen kod ile hesabi aktivlesdirin."
        );
    }

    /* ================= VERIFY EMAIL ================= */

    @Transactional
    public ApiResponse verifyEmail(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Istifadeci tapilmadi"));

        if (user.isEnabled()) {
            throw new BadRequestException("Hesab artiq aktivdir");
        }

        if (user.getVerificationCode() == null ||
                user.getVerificationCodeExpiry() == null ||
                user.getVerificationCodeExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Tesdiq kodu etibarsizdir veya vaxti kecib");
        }

        if (!user.getVerificationCode().equals(request.getCode())) {
            throw new BadRequestException("Tesdiq kodu yanlisdir");
        }

        user.setEnabled(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiry(null);
        userRepository.save(user);

        emailService.sendWelcomeEmail(user.getEmail(), user.getFirstName());

        return ApiResponse.success("Email ugurla tesdiqlendi");
    }

    /* ================= RESEND CODE ================= */

    @Transactional
    public ApiResponse resendVerificationCode(ResendVerificationRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Istifadeci tapilmadi"));

        if (user.isEnabled()) {
            throw new BadRequestException("Hesab artiq aktivdir");
        }

        String code = generateVerificationCode();
        user.setVerificationCode(code);
        user.setVerificationCodeExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        emailService.sendVerificationEmail(
                user.getEmail(),
                code,
                user.getFirstName()
        );

        return ApiResponse.success("Yeni tesdiq kodu gonderildi");
    }

    /* ================= LOGIN ================= */

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Login xetasi"));

        String token = tokenProvider.generateToken(authentication);

        return AuthResponse.builder()
                .token(token)
                //.type("Bearer")
                .user(UserResponse.fromEntity(user))
                .build();
    }

    /* ================= FORGOT PASSWORD ================= */

    @Transactional
    public ApiResponse forgotPassword(ForgotPasswordRequest request) {

        userRepository.findByEmail(request.getEmail()).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
            userRepository.save(user);

            emailService.sendPasswordResetEmail(
                    user.getEmail(),
                    token,
                    user.getFirstName()
            );
        });

        return ApiResponse.success(
                "Eger bu email sistemde varsa, sifre sifirlama linki gonderildi"
        );
    }

    /* ================= RESET PASSWORD ================= */

    @Transactional
    public ApiResponse resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetToken(request.getToken())
                .orElseThrow(() -> new BadRequestException("Token etibarsizdir"));

        if (user.getResetTokenExpiry() == null ||
                user.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Token vaxti kecib");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        return ApiResponse.success("Sifre ugurla deyisdirildi");
    }

    /* ================= CHANGE PASSWORD ================= */

    @Transactional
    public ApiResponse changePassword(ChangePasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new BadRequestException("Yetkilendirme xetasi");
        }

        User user = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Istifadeci tapilmadi"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BadRequestException("Kohne sifre yanlisdir");
        }

        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new BadRequestException("Yeni sifre kohne ile eyni ola bilmez");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return ApiResponse.success("Sifre deyisdirildi");
    }


    private String generateVerificationCode() {
        SecureRandom random = new SecureRandom();
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
