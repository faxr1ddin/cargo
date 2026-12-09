package com.faxriddin.cargo.client.repository;

import com.faxriddin.cargo.client.entity.Client;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "route", "route.fromWarehouse", "route.toWarehouse"})
    Page<Client> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"user", "route", "route.fromWarehouse", "route.toWarehouse"})
    Optional<Client> findById(Long id);

    @EntityGraph(attributePaths = {"user", "route", "route.fromWarehouse", "route.toWarehouse"})
    Optional<Client> findByClientCode(String clientCode);

    @EntityGraph(attributePaths = {"user", "route", "route.fromWarehouse", "route.toWarehouse"})
    Optional<Client> findByUserId(Long id);

    @Query(value = "select nextval('client_code_seq')", nativeQuery = true)
    Long nextClientNumber();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Client c where c.id = :id")
    Optional<Client> findByIdForUpdate(@Param("id") Long id);

    @EntityGraph(attributePaths = "user")
    Optional<Client> findByTelegramChatId(Long telegramChatId);
}
