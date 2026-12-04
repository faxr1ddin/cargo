package com.faxriddin.cargo.warehouse.repository;

import com.faxriddin.cargo.warehouse.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    Iterable<Long> id(Long id);

    @Override
    @EntityGraph(attributePaths = "country")
    Page<Warehouse> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "country")
    Page<Warehouse> findByActive(boolean active, Pageable pageable);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}