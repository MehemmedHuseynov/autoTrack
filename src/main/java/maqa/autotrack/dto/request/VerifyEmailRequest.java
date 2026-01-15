package maqa.autotrack.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Email tesdiq kodu telebi
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyEmailRequest {

    @NotBlank(message = "Email bosh ola bilmez")
    @Email(message = "Duzgun bir email adresi daxil edin")
    private String email;

    @NotBlank(message = "Tesdiq kodu bosh ola bilmez")
    @Pattern(regexp = "^[0-9]{6}$", message = "Tesdiq kodu 6 reqemli olmalidir")
    private String code;
}
