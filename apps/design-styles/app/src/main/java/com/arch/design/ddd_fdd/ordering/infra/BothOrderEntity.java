package com.arch.design.ddd_fdd.ordering.infra;

import com.arch.design.ddd_fdd.ordering.domain.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Persistence model, separate from the domain Order. */
@Entity
@Table(name = "both_orders")
public class BothOrderEntity {

    @Id
    private UUID id;

    private String customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<BothOrderLineEntity> lines = new ArrayList<>();

    protected BothOrderEntity() {}

    public BothOrderEntity(UUID id, String customerId, OrderStatus status, List<BothOrderLineEntity> lines) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.lines = new ArrayList<>(lines);
    }

    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public List<BothOrderLineEntity> getLines() { return lines; }
}
