package maqa.autotrack.security;

import maqa.autotrack.entity.User;
import maqa.autotrack.exception.BadRequestException;
import maqa.autotrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Google OAuth2 istifadəçi məlumatlarını emal edir
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        try {
            return processOAuth2User(oAuth2User);
        } catch (Exception ex) {
            log.error("OAuth2 xətası: {}", ex.getMessage());
            throw new OAuth2AuthenticationException(ex.getMessage());
        }
    }

    private OAuth2User processOAuth2User(OAuth2User oAuth2User) {
        OAuth2UserInfo userInfo = new OAuth2UserInfo(oAuth2User.getAttributes());

        if (userInfo.getEmail() == null || userInfo.getEmail().isEmpty()) {
            throw new BadRequestException("Google-dan email alına bilmədi");
        }

        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();

            // Əgər LOCAL istifadəçi varsa və Google ilə girməyə çalışırsa
            if (user.getAuthProvider() == User.AuthProvider.LOCAL) {
                log.warn("Bu email artıq email/şifrə ilə qeydiyyatdan keçib: {}", userInfo.getEmail());
                // Yenə də davam et və Google-a bağla
                user.setAuthProvider(User.AuthProvider.GOOGLE);
            }

            // Məlumatları yenilə
            user.setProviderId(userInfo.getId());
            user.setImageUrl(userInfo.getImageUrl());

        } else {
            // Yeni Google istifadəçi
            user = User.builder()
                    .email(userInfo.getEmail())
                    .firstName(userInfo.getFirstName() != null ? userInfo.getFirstName() : "User")
                    .lastName(userInfo.getLastName() != null ? userInfo.getLastName() : "")
                    .authProvider(User.AuthProvider.GOOGLE)
                    .providerId(userInfo.getId())
                    .imageUrl(userInfo.getImageUrl())
                    .enabled(true) // Google istifadəçiləri avtomatik aktiv
                    .build();

            log.info("Yeni Google istifadəçi yaradıldı: {}", user.getEmail());
        }

        userRepository.save(user);
        return oAuth2User;
    }
}