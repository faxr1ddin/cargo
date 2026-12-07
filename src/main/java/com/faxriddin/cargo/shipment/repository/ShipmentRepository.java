package com.faxriddin.cargo.shipment.repository;

import com.faxriddin.cargo.shipment.entity.Shipment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {

    @Override
    @EntityGraph(attributePaths = {"client", "client.user", "route", "route.fromWarehouse", "route.toWarehouse", "receivedBy"})
    Optional<Shipment> findById(Long id);
}