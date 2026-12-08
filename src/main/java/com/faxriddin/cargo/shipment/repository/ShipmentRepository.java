package com.faxriddin.cargo.shipment.repository;

import com.faxriddin.cargo.shipment.entity.Shipment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    @Override
    @EntityGraph(attributePaths = {"client", "client.user", "route", "route.fromWarehouse", "route.toWarehouse", "receivedBy"})
    Optional<Shipment> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shipment s where s.id = :id")
    Optional<Shipment> findByIdForUpdate(@Param("id") Long id);
}