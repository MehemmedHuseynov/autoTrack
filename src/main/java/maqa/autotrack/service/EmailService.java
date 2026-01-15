package maqa.autotrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Email gonderim servisi
 * @Async: Email gonderimi arxa planda olur, istifadecini gozletmir
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Email tesdiq kodu gonderir
     */
    @Async
    public void sendVerificationEmail(String to, String code, String firstName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("autoTrack - Email Tesdiq Kodu");
            message.setText(String.format(
                    "Salam %s,\n\n" +
                            "autoTrack hesabinizi aktivlesdirmek uchun ashagidaki kodu istifade edin:\n\n" +
                            "Tesdiq Kodu: %s\n\n" +
                            "Bu kod 15 deqiqe etibarlidir.\n\n" +
                            "Eger bu qeydiyyati siz etmemisinizse, bu emaili gozard edin.\n\n" +
                            "Iyi gunler,\n" +
                            "autoTrack Komandasi",
                    firstName, code
            ));

            mailSender.send(message);
            log.info("Tesdiq kodu gonderildi: {}", to);

        } catch (Exception e) {
            log.error("Email gonderme xetasi: {}", e.getMessage());
            throw new RuntimeException("Email gonderilemedi: " + e.getMessage());
        }
    }

    /**
     * Sifre sifirlama linki gonderir
     */
    @Async
    public void sendPasswordResetEmail(String to, String token, String firstName) {
        try {
            String resetLink = "http://localhost:8080/api/auth/reset-password?token=" + token;

            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("autoTrack - Sifre Sifirlama");
            message.setText(String.format(
                    "Salam %s,\n\n" +
                            "Sifrenizi sifirlamaq uchun ashagidaki linke klik edin:\n\n" +
                            "%s\n\n" +
                            "Bu link 1 saat etibarlidir.\n\n" +
                            "Eger sifre sifirlama telebinde bulunmamissinizse, bu emaili gozard edin.\n\n" +
                            "Iyi gunler,\n" +
                            "autoTrack Komandasi",
                    firstName, resetLink
            ));

            mailSender.send(message);
            log.info("Sifre sifirlama emaili gonderildi: {}", to);

        } catch (Exception e) {
            log.error("Email gonderme xetasi: {}", e.getMessage());
            throw new RuntimeException("Email gonderilemedi: " + e.getMessage());
        }
    }

    /**
     *  (email tesdiq edildikden sonra)
     */
    @Async
    public void sendWelcomeEmail(String to, String firstName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject("autoTrack'e Xosh Geldiniz!");
            message.setText(String.format(
                    "Salam %s,\n\n" +
                            "autoTrack ailesine xosh geldiniz! 🎉\n\n" +
                            "Hesabiniz ugurla aktivlesdirildi. Artiq butun funksiyalari istifade ede bilersiniz.\n\n" +
                            "Iyi gunler,\n" +
                            "autoTrack Komandasi",
                    firstName
            ));

            mailSender.send(message);
            log.info("Xosh geldiniz emaili gonderildi: {}", to);

        } catch (Exception e) {
            log.error("Email gonderme xetasi: {}", e.getMessage());
        }
    }
}
