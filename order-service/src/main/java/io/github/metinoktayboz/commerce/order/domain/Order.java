package io.github.metinoktayboz.commerce.order.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Order {

    private UUID id;
    private UUID customerId;
    private Currency currency;
    private List<OrderLine> lines;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    private Order(UUID customerId, Currency currency, List<OrderLine> lines, Instant now) {
        this.id = UUID.randomUUID();
        this.customerId = customerId;
        this.currency = currency;
        this.lines = new ArrayList<>(lines);
        this.totalAmount = lines.stream()
                .map(OrderLine::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.status = OrderStatus.CREATED;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public static Order create(UUID customerId, Currency currency, List<OrderLine> lines, Instant now) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        Objects.requireNonNull(now, "now must not be null");
        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException("order must have at least one line");
        }
        return new Order(customerId, currency, List.copyOf(lines), now);
    }

    public void confirm(Instant now) {
        transitionTo(OrderStatus.CONFIRMED, now);
    }

    public void cancel(Instant now) {
        transitionTo(OrderStatus.CANCELLED, now);
    }

    private void transitionTo(OrderStatus target, Instant now) {
        Objects.requireNonNull(now, "now must not be null");
        if (!status.canTransitionTo(target)) {
            throw new OrderStateTransitionException(status, target);
        }
        this.status = target;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public Currency getCurrency() {
        return currency;
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines);
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
