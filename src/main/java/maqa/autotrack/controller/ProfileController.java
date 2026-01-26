package maqa.autotrack.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import maqa.autotrack.entity.User;
import maqa.autotrack.repository.UserRepository;
import maqa.autotrack.service.ProfileImageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileImageService profileImageService;
    private final UserRepository userRepository;

    public ProfileController(ProfileImageService profileImageService, UserRepository userRepository) {
        this.profileImageService = profileImageService;
        this.userRepository = userRepository;
    }

    @Operation(
            summary = "Profil şəkli yüklə",
            description = "Hazırda login olmuş istifadəçi üçün profil şəkli (avatar) yükləyir. "
                    + "Yalnız JPG, PNG və WEBP formatları qəbul olunur. Maksimum ölçü: 2MB."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Şəkil uğurla yükləndi, URL qaytarıldı"),
            @ApiResponse(responseCode = "400", description = "Yanlış fayl formatı və ya ölçü"),
            @ApiResponse(responseCode = "401", description = "JWT token yoxdur və ya etibarsızdır"),
            @ApiResponse(responseCode = "500", description = "MinIO və ya server xətası")
    })
    @PostMapping(
            value = "/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadProfileImage(
            Authentication authentication,

            @Parameter(
                    description = "Yüklənəcək şəkil faylı (jpg, png, webp)",
                    required = true
            )
            @RequestPart("file") MultipartFile file
    ) throws Exception {

        User currentUser = (User) authentication.getPrincipal();

        String url = profileImageService.uploadAvatar(currentUser.getId(), file);
        currentUser.setProfileImageUrl(url);
        userRepository.save(currentUser);

        return ResponseEntity.ok(url);
    }

    @Operation(
            summary = "Cari istifadəçi məlumatları",
            description = "JWT token əsasında hazırda login olmuş istifadəçinin profil məlumatlarını qaytarır"
    )
    @GetMapping
    public ResponseEntity<User> me(Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        return ResponseEntity.ok(currentUser);
    }
}
