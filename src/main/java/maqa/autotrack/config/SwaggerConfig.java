package maqa.autotrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${app.server.url}")
    private String serverUrl;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()
                .info(new Info()
                        .title("autoTrack API")
                        .version("1.0.0")
                        .description("""
                                **autoTrack REST API Documentation**
                                
                                Bu API avtomobil izleme sistemi ucun hazirlanib.
                                
                                === Istifade Qaydasi ===
                                1. `/api/auth/register` ile qeydiyyatdan kecin
                                2. Email-e gonderilen 6 reqemli kodu `/api/auth/verify-email` ile tesdiqleyin
                                3. `/api/auth/login` ile giris edin ve JWT token alin
                                4. Swagger-da sag yuxaridaki **Authorize** duymesine basin
                                5. Token-i daxil edin (yalniz token, "Bearer" yazmayin)
                                6. Artiq butun endpoint-lerden istifade ede bilersiniz
                                
                                === Xarici Cihazlardan Erisim ===
                                - Backend URL: %s
                                - CORS aktivdir, frontend ferqli cihazlardan qosula biler
                                """.formatted(serverUrl))
                        .contact(new Contact()
                                .name("autoTrack Team")
                                .email("info@autotrack.com")
                                .url("https://autotrack.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))


                .servers(List.of(
                        new Server()
                                .url(serverUrl)
                                .description("Backend Server (Network Accessible)")
                ))


                .addSecurityItem(new SecurityRequirement()
                        .addList(securitySchemeName))


                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token-i buraya daxil edin (yalniz token deyerini)")));
    }
}
