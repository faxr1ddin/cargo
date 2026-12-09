package com.faxriddin.cargo.truck.repository;

import com.faxriddin.cargo.truck.entity.Truck;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TruckRepository extends JpaRepository<Truck, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Truck t where t.id = :id")
    Optional<Truck> findByIdForUpdate(@Param("id") Long id);
}