package com.project.safedrive.repository.user;

import com.project.safedrive.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUserId(Long userId);
    List<Driver> findByStatus(Driver.DriverStatus status);
    List<Driver> findByStatusAndVerified(Driver.DriverStatus status, Boolean verified);
}