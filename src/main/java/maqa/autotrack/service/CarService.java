package maqa.autotrack.service;

import maqa.autotrack.dto.request.CarCreateRequest;
import maqa.autotrack.dto.request.CarUpdateRequest;
import maqa.autotrack.dto.Response.CarResponse;
import maqa.autotrack.entity.Car;
import maqa.autotrack.entity.User;
import maqa.autotrack.exception.BadRequestException;
import maqa.autotrack.exception.ResourceNotFoundException;
import maqa.autotrack.repository.CarRepository;
import maqa.autotrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CarService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;

    @Transactional
    public CarResponse createCar(CarCreateRequest request) {
        User currentUser = getCurrentUser();

        if (request.getPlateNumber() != null &&
                carRepository.findByPlateNumber(request.getPlateNumber()).isPresent()) {
            throw new BadRequestException("Bu plaka nömrəsi artıq istifadə olunub");
        }

        Car car = Car.builder()
                .brand(request.getBrand())
                .model(request.getModel())
                .year(request.getYear())
                .plateNumber(request.getPlateNumber())
                .color(request.getColor())
                .mileage(request.getMileage())
                .owner(currentUser)
                .build();

        Car savedCar = carRepository.save(car);
        return CarResponse.fromEntity(savedCar);
    }

    @Transactional(readOnly = true)
    public List<CarResponse> getAllUserCars() {
        User currentUser = getCurrentUser();
        List<Car> cars = carRepository.findByOwnerId(currentUser.getId());

        return cars.stream()
                .map(CarResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CarResponse getCarById(Long id) {
        User currentUser = getCurrentUser();

        Car car = carRepository.findByIdAndOwnerId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Maşın tapılmadı və ya sizə aid deyil: ID=" + id));

        return CarResponse.fromEntity(car);
    }

    @Transactional
    public CarResponse updateCar(Long id, CarUpdateRequest request) {
        User currentUser = getCurrentUser();

        Car car = carRepository.findByIdAndOwnerId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Maşın tapılmadı və ya sizə aid deyil: ID=" + id));

        if (request.getPlateNumber() != null &&
                !request.getPlateNumber().equals(car.getPlateNumber())) {

            carRepository.findByPlateNumber(request.getPlateNumber())
                    .ifPresent(existingCar -> {
                        if (!existingCar.getId().equals(id)) {
                            throw new BadRequestException("Bu plaka nömrəsi artıq istifadə olunub");
                        }
                    });
        }

        if (request.getBrand() != null) car.setBrand(request.getBrand());
        if (request.getModel() != null) car.setModel(request.getModel());
        if (request.getYear() != null) car.setYear(request.getYear());
        if (request.getPlateNumber() != null) car.setPlateNumber(request.getPlateNumber());
        if (request.getColor() != null) car.setColor(request.getColor());
        if (request.getMileage() != null) car.setMileage(request.getMileage());

        Car updatedCar = carRepository.save(car);
        return CarResponse.fromEntity(updatedCar);
    }

    @Transactional
    public void deleteCar(Long id) {
        User currentUser = getCurrentUser();

        Car car = carRepository.findByIdAndOwnerId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Maşın tapılmadı və ya sizə aid deyil: ID=" + id));

        carRepository.delete(car);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new BadRequestException("Unauthorized");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("İstifadəçi tapılmadı"));
    }
}
