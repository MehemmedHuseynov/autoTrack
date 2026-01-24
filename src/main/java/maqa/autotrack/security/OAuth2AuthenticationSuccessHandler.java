package maqa.autotrack.security;

import maqa.autotrack.entity.User;
import maqa.autotrack.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;

    @Value("${app.frontend.oauth2-redirect-url}")
    private String oauth2RedirectUrl;

    @Value("${app.frontend.login-url}")
    private String loginUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        if (response.isCommitted()) return;

        try {
            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
            String email = oAuth2User.getAttribute("email");

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("İstifadəçi tapılmadı"));

            String token = tokenProvider.generateTokenFromUser(user);

            String targetUrl = UriComponentsBuilder.fromUriString(oauth2RedirectUrl)
                    .queryParam("token", token)
                    .build().toUriString();

            getRedirectStrategy().sendRedirect(request, response, targetUrl);

        } catch (Exception ex) {
            log.error("OAuth2 success handler xətası", ex);

            String failUrl = UriComponentsBuilder.fromUriString(loginUrl)
                    .queryParam("error", "oauth_failed")
                    .build().toUriString();

            getRedirectStrategy().sendRedirect(request, response, failUrl);
        }
    }
}
