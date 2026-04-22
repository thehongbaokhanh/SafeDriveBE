package com.project.safedrive.repository.user;

import com.project.safedrive.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByDriverId(Long driverId);
    Optional<Vehicle> findByPlateNumber(String plateNumber);
}