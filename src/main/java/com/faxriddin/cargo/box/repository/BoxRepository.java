package com.faxriddin.cargo.box.repository;

import com.faxriddin.cargo.box.entity.Box;
import com.faxriddin.cargo.box.entity.BoxStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BoxRepository extends JpaRepository<Box, Long> {

    @EntityGraph(attributePaths = {"shipment", "shipment.client", "shipment.client.user", "currentWarehouse"})
    Optional<Box> findByTrackingNumber(String trackingNumber);

    long countByShipmentIdAndStatus(Long shipmentId, BoxStatus status);

    @EntityGraph(attributePaths = "currentWarehouse")
    List<Box> findByShipmentIdAndStatusNotOrderById(Long shipmentId, BoxStatus status);

    @EntityGraph(attributePaths = "currentWarehouse")
    List<Box> findByTruckIdOrderById(Long truckId);

    @Query("select sum(b.measurement.billableWeightKg) from Box b where b.truck.id = :truckId")
    BigDecimal billableWeightOnTruck(@Param("truckId") Long truckId);

    List<Box> findByShipmentId(Long shipmentId);

    List<Box> findByShipmentIdAndStatus(Long shipmentId, BoxStatus status);

    @EntityGraph(attributePaths = "shipment")
    List<Box> findByShipment_Client_IdAndStatusNot(Long clientId, BoxStatus status);
}
