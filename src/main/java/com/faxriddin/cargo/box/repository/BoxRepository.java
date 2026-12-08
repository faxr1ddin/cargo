package com.faxriddin.cargo.box.repository;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoxRepository extends JpaRepository<Box, Long> {

    @EntityGraph(attributePaths = {"shipment", "shipment.client", "shipment.client.user", "currentWarehouse"})
    Optional<Box> findByTrackingNumber(String trackingNumber);

    long countByShipmentIdAndStatus(Long shipmentId, BoxStatus status);

    @EntityGraph(attributePaths = "currentWarehouse")
    List<Box> findByShipmentIdAndStatusNotOrderById(Long shipmentId, BoxStatus status);

    List<Box> findByShipmentId(Long shipmentId);
}
