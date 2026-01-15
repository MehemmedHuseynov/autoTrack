package maqa.autotrack.dto.Response;

import maqa.autotrack.entity.Car;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarResponse {

    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private String plateNumber;
    private String color;
    private Integer mileage;
    private Long ownerId;
    private String ownerName; // Sahibin adı soyadı
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CarResponse fromEntity(Car car) {
        return CarResponse.builder()
                .id(car.getId())
                .brand(car.getBrand())
                .model(car.getModel())
                .year(car.getYear())
                .plateNumber(car.getPlateNumber())
                .color(car.getColor())
                .mileage(car.getMileage())
                .ownerId(car.getOwner().getId())
                .ownerName(car.getOwner().getFirstName() + " " + car.getOwner().getLastName())
                .createdAt(car.getCreatedAt())
                .updatedAt(car.getUpdatedAt())
                .build();
    }
}