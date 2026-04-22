package com.project.safedrive.service;

import com.project.safedrive.model.Vehicle;

import java.util.List;

public interface VehicleService {

    Vehicle addVehicle(Vehicle vehicle, Long driverId);

    Vehicle getVehicleById(Long id);

    Vehicle getVehicleByDriverId(Long driverId);

    List<Vehicle> getAllVehicles();

    Vehicle updateVehicle(Long id, Vehicle vehicleDetails);

    Vehicle verifyVehicle(Long id, boolean verified);

    void deleteVehicle(Long id);

    List<Vehicle> getVehiclesByType(Vehicle.VehicleType type);
}