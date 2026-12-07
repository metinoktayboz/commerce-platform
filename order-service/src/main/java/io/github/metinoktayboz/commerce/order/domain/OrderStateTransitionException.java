package io.github.metinoktayboz.commerce.order.domain;

public class OrderStateTransitionException extends RuntimeException {

    private final OrderStatus current;
    private final OrderStatus target;

    public OrderStateTransitionException(OrderStatus current, OrderStatus target) {
        super("Order cannot move from " + current + " to " + target);
        this.current = current;
        this.target = target;
    }

    public OrderStatus getCurrent() {
        return current;
    }

    public OrderStatus getTarget() {
        return target;
    }
}
