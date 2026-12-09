package com.faxriddin.cargo.finance.repository;

import com.faxriddin.cargo.finance.entity.ClientTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ClientTransactionRepository extends Repository<ClientTransaction, Long> {

    ClientTransaction save(ClientTransaction clientTransaction);

    Optional<ClientTransaction> findByRequestId(String requestId);

    @EntityGraph(attributePaths = "createdBy")
    Page<ClientTransaction> findByClientId(Long clientId, Pageable pageable);

    @Query("select sum(t.amount) from ClientTransaction t where t.client.id = :clientId")
    BigDecimal sumOf(@Param("clientId") Long clientId);
}