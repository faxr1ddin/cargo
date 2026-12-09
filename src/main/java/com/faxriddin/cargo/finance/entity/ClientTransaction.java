package com.faxriddin.cargo.finance.entity;

import com.faxriddin.cargo.client.entity.Client;
import com.faxriddin.cargo.shipment.entity.Shipment;
import com.faxriddin.cargo.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "client_transactions")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClientTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(name = "request_id", length = 64)
    private String requestId;

    @Column(nullable = false, length = 300)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id")
    private Shipment shipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static ClientTransaction topUp(Client client, BigDecimal amount, String requestId, String comment, User createdBy) {
        ClientTransaction tx = new ClientTransaction();
        tx.client = client;
        tx.type = TransactionType.TOP_UP;
        tx.amount = amount;
        tx.requestId = requestId;
        tx.comment = comment;
        tx.createdBy = createdBy;
        return tx;
    }

    public static ClientTransaction charge(Client client, Shipment shipment, BigDecimal amount, String comment, User createdBy) {
        ClientTransaction tx = new ClientTransaction();
        tx.client = client;
        tx.type = TransactionType.CHARGE;
        tx.amount = amount.negate();
        tx.shipment = shipment;
        tx.comment = comment;
        tx.createdBy = createdBy;
        return tx;
    }
}