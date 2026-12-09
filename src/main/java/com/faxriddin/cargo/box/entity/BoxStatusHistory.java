package com.faxriddin.cargo.box.entity;

import com.faxriddin.cargo.truck.entity.Truck;
import com.faxriddin.cargo.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

@Entity
@Table(name = "box_status_history")
@Immutable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BoxStatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "box_id")
    private Box box;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private BoxStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", length = 30)
    private BoxStatus toStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "changed_by")
    private User changedBy;

    @CreationTimestamp
    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;

    @Column(length = 500)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "truck_id")
    private Truck truck;

    public static BoxStatusHistory of(Box box, BoxStatus fromStatus, BoxStatus toStatus, User changedBy, String comment, Truck truck) {
        BoxStatusHistory boxStatusHistory = new BoxStatusHistory();
        boxStatusHistory.box = box;
        boxStatusHistory.fromStatus = fromStatus;
        boxStatusHistory.toStatus = toStatus;
        boxStatusHistory.changedBy = changedBy;
        boxStatusHistory.comment = comment;
        boxStatusHistory.truck = truck;
        return boxStatusHistory;
    }
}
