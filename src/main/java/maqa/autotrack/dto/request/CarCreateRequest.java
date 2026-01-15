package maqa.autotrack.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Araç oluşturma isteği için DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarCreateRequest {

    @NotBlank(message = "Marka boş olamaz")
    @Size(max = 50, message = "Marka en fazla 50 karakter olabilir")
    private String brand;

    @NotBlank(message = "Model boş olamaz")
    @Size(max = 50, message = "Model en fazla 50 karakter olabilir")
    private String model;

    @NotNull(message = "Yıl boş olamaz")
    @Min(value = 1900, message = "Yıl 1900'den küçük olamaz")
    @Max(value = 2100, message = "Yıl 2100'den büyük olamaz")
    private Integer year;

    @Size(max = 20, message = "Plaka en fazla 20 karakter olabilir")
    private String plateNumber;

    @Size(max = 20, message = "Renk en fazla 20 karakter olabilir")
    private String color;

    @Min(value = 0, message = "Kilometre negatif olamaz")
    private Integer mileage;
}