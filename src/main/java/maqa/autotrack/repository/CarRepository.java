package maqa.autotrack.repository;

import maqa.autotrack.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface CarRepository extends JpaRepository<Car, Long> {


    List<Car> findByOwnerId(Long ownerId);


    Optional<Car> findByPlateNumber(String plateNumber);

    Optional<Car> findByIdAndOwnerId(Long id, Long ownerId);
}