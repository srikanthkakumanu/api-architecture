package com.arch.design.cleancode.adapter.persistence;

import com.arch.design.cleancode.entity.OrderStatus;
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

/** JPA model. A detail of the outer ring, unknown to entities and use cases. */
@Entity
@Table(name = "clean_orders")
public class CleanOrderEntity {

    @Id
    private UUID id;

    private String customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private List<CleanOrderLineEntity> lines = new ArrayList<>();

    protected CleanOrderEntity() {}

    public CleanOrderEntity(UUID id, String customerId, OrderStatus status, List<CleanOrderLineEntity> lines) {
        this.id = id;
        this.customerId = customerId;
        this.status = status;
        this.lines = new ArrayList<>(lines);
    }

    public UUID getId() { return id; }
    public String getCustomerId() { return customerId; }
    public OrderStatus getStatus() { return status; }
    public List<CleanOrderLineEntity> getLines() { return lines; }
}
