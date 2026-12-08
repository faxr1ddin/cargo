package com.faxriddin.cargo.box.repository;

import com.faxriddin.cargo.box.entity.BoxStatusHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface BoxStatusHistoryRepository extends Repository<BoxStatusHistory, Long> {
    BoxStatusHistory save(BoxStatusHistory entry);

    @EntityGraph(attributePaths = {"changedBy", "box"})
    List<BoxStatusHistory> findByBoxIdOrderById(Long boxId);

    @EntityGraph(attributePaths = {"changedBy", "box"})
    List<BoxStatusHistory> findByBox_Shipment_IdOrderById(Long shipmentId);
}