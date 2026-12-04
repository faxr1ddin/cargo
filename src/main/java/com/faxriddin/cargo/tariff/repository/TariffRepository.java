package com.faxriddin.cargo.tariff.repository;

import com.faxriddin.cargo.tariff.entity.Tariff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TariffRepository extends JpaRepository<Tariff, Long> {

    Optional<Tariff> findByRouteIdAndActiveTrue(Long routeId);

    List<Tariff> findByActiveTrueAndRouteIdIn(Collection<Long> routeIds);

    List<Tariff> findByRouteIdOrderByIdDesc(Long routeId);

    @Modifying(flushAutomatically = true)
    @Query("""
            update Tariff t set t.active = false where t.route.id = :route_id and t.active = true 
            """)
    int deactivateActiveByRoute(@Param("route_id") Long route_id);
}
