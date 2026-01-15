package maqa.autotrack.security;

import maqa.autotrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Security üçün istifadəçi yükləmə servisi.
 * Email vasitəsilə istifadəçini verilənlər bazasından tapır.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Email (username) vasitəsilə istifadəçini yükləyir.
     * User entity artıq UserDetails implement etdiyi üçün birbaşa qaytarıla bilər.
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Istifadeci tapilmadi: " + email));
    }
}
