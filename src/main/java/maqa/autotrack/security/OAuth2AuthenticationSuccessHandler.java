package maqa.autotrack.security;

import maqa.autotrack.entity.User;
import maqa.autotrack.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

/**
 * Google OAuth uğurlu olduqda JWT token yaradıb frontend-ə göndərir
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        if (response.isCommitted()) {
            log.debug("Cavab artıq göndərilib");
            return;
        }

        try {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String email = oAuth2User.getAttribute("email");

            // İstifadəçini tap
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("İstifadəçi tapılmadı"));

            // JWT token yarat
            String token = tokenProvider.generateTokenFromUser(user);

            log.info("Google OAuth uğurlu: {}", email);

            // Frontend-ə redirect et (token ilə)
            String targetUrl = UriComponentsBuilder.fromUriString("http://192.168.0.102:3000/oauth2/redirect")
                    .queryParam("token", token)
                    .build().toUriString();

            getRedirectStrategy().sendRedirect(request, response, targetUrl);

        } catch (Exception ex) {
            log.error("OAuth2 success handler xətası: {}", ex.getMessage());
            getRedirectStrategy().sendRedirect(request, response,
                    "http://192.168.0.102:3000/login?error=oauth_failed");
        }
    }
}