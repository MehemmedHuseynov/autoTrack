package maqa.autotrack.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // Frontend reset page (mes: http://localhost:3000/reset-password)
    @Value("${app.frontend.reset-password-url}")
    private String resetPasswordPageUrl;

    @Async
    public void sendVerificationEmail(String to, String code, String firstName) {
        String subject = "autoTrack - Email Tesdiq Kodu";
        String text = String.format(
                "Salam %s,\n\n" +
                        "autoTrack hesabinizi aktivlesdirmek ucun asagidaki kodu daxil edin:\n\n" +
                        "Tesdiq Kodu: %s\n\n" +
                        "Bu kod 15 deqiqe etibarlidir.\n\n" +
                        "Eger bu qeydiyyati siz etmemisinizse, bu emaili nezere almayin.\n\n" +
                        "autoTrack Komandasi",
                firstName, code
        );

        sendSafely(to, subject, text, "Verification");
    }

    @Async
    public void sendPasswordResetEmail(String to, String token, String firstName) {
        // Frontend link: http://localhost:3000/reset-password?token=...
        String resetLink = resetPasswordPageUrl + "?token=" + token;

        String subject = "autoTrack - Sifre Sifirlama";
        String text = String.format(
                "Salam %s,\n\n" +
                        "Sifrenizi sifirlamaq ucun asagidaki linke daxil olun:\n\n" +
                        "%s\n\n" +
                        "Bu link 1 saat etibarlidir.\n\n" +
                        "Eger siz sifre sifirlama teleb etmeyibsinizse, bu emaili nezere almayin.\n\n" +
                        "autoTrack Komandasi",
                firstName, resetLink
        );

        sendSafely(to, subject, text, "PasswordReset");
    }

    @Async
    public void sendWelcomeEmail(String to, String firstName) {
        String subject = "autoTrack'e Xosh Geldiniz!";
        String text = String.format(
                "Salam %s,\n\n" +
                        "autoTrack ailesine xosh geldiniz! 🎉\n\n" +
                        "Hesabiniz ugurla aktivlesdirildi. Artiq butun funksiyalari istifade ede bilersiniz.\n\n" +
                        "autoTrack Komandasi",
                firstName
        );

        sendSafely(to, subject, text, "Welcome");
    }

    /**
     * Mail gonderimini tek yerde toplayiriq:
     * - Hansi mailin getmediyini log-da deqiq gosterir
     * - Exception itmir (MailException + digerleri)
     */
    private void sendSafely(String to, String subject, String text, String mailType) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            log.info("[{}] Email gonderildi -> to={}", mailType, to);

        } catch (MailException ex) {
            // Gmail auth/blocked/connection xetalari adeten burdan gelir
            log.error("[{}] Email gonderilemedi (MailException) -> to={}, message={}",
                    mailType, to, ex.getMessage(), ex);
        } catch (Exception ex) {
            log.error("[{}] Email gonderilemedi (Exception) -> to={}, message={}",
                    mailType, to, ex.getMessage(), ex);
        }
    }
}
