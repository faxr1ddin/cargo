package com.faxriddin.cargo.warehouse.repository;

import com.faxriddin.cargo.warehouse.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    Iterable<Long> id(Long id);
}