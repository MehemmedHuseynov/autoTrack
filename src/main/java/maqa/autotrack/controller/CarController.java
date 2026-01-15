package maqa.autotrack.controller;

import maqa.autotrack.dto.request.CarCreateRequest;
import maqa.autotrack.dto.request.CarUpdateRequest;
import maqa.autotrack.dto.Response.ApiResponse;
import maqa.autotrack.dto.Response.CarResponse;
import maqa.autotrack.service.CarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Maşın əməliyyatları endpoint-ləri
 *  Bütün endpoint-lər JWT token tələb edir!
 */
@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Tag(name = "Cars", description = "Maşın idarəetmə əməliyyatları (CRUD)")
@SecurityRequirement(name = "Bearer Authentication")
public class CarController {

    private final CarService carService;

    /**
     * Yeni maşın əlavə et
     * POST /api/cars
     */
    @PostMapping
    @Operation(
            summary = "Yeni maşın əlavə et",
            description = "Login olmuş istifadəçi üçün yeni maşın qeydiyyatı. " +
                    " JWT token tələb olunur!"
    )
    public ResponseEntity<CarResponse> createCar(@Valid @RequestBody CarCreateRequest request) {
        CarResponse response = carService.createCar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Bütün maşınları gətir (istifadəçinin öz maşınları)
     * GET /api/cars
     */
    @GetMapping
    @Operation(
            summary = "Bütün maşınları gətir",
            description = "Login olmuş istifadəçinin bütün maşınlarını göstərir. " +
                    " JWT token tələb olunur!"
    )
    public ResponseEntity<List<CarResponse>> getAllCars() {
        List<CarResponse> cars = carService.getAllUserCars();
        return ResponseEntity.ok(cars);
    }

    /**
     * ID ilə maşın gətir
     * GET /api/cars/{id}
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "ID ilə maşın gətir",
            description = "Müəyyən bir maşının ətraflı məlumatını göstərir. " +
                    "Yalnız öz maşınınızı görə bilərsiniz. " +
                    " JWT token tələb olunur!"
    )
    public ResponseEntity<CarResponse> getCarById(@PathVariable Long id) {
        CarResponse response = carService.getCarById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Maşın məlumatlarını yenilə
     * PUT /api/cars/{id}
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Maşın məlumatlarını yenilə",
            description = "Maşın məlumatlarını yeniləyin (partial update dəstəklənir). " +
                    "Yalnız öz maşınınızı yeniləyə bilərsiniz. " +
                    " JWT token tələb olunur!"
    )
    public ResponseEntity<CarResponse> updateCar(
            @PathVariable Long id,
            @Valid @RequestBody CarUpdateRequest request) {
        CarResponse response = carService.updateCar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Maşını sil
     * DELETE /api/cars/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Maşını sil",
            description = "Maşını sistemdən silin. " +
                    "Yalnız öz maşınınızı silə bilərsiniz. " +
                    " JWT token tələb olunur!"
    )
    public ResponseEntity<ApiResponse> deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
        return ResponseEntity.ok(ApiResponse.success("Maşın uğurla silindi"));
    }
}