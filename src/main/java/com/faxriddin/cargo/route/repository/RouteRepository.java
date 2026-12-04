package com.faxriddin.cargo.route.repository;

import com.faxriddin.cargo.route.entity.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RouteRepository extends JpaRepository<Route, Long> {

    @Override
    @EntityGraph(attributePaths = {"fromWarehouse", "toWarehouse"})
    Page<Route> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"fromWarehouse", "toWarehouse"})
    Page<Route> findByActive(boolean active, Pageable pageable);

    Optional<Route> findByFromWarehouseIdAndToWarehouseId(Long fromWarehouseId, Long toWarehouseId);

    @Query("""
                select count(r) > 0 from Route r
                where r.active = true 
                and (r.fromWarehouse.id = :warehouseId or r.toWarehouse.id = :warehouseId)
            """)
    boolean existsActiveRouteByWarehouse(@Param("warehouseId") Long warehouseId);
}