package io.github.metinoktayboz.commerce.order.service;

import io.github.metinoktayboz.commerce.order.domain.Order;
import io.github.metinoktayboz.commerce.order.domain.OrderLine;
import io.github.metinoktayboz.commerce.order.repository.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final Clock clock;

    public OrderService(OrderRepository orderRepository, Clock clock) {
        this.orderRepository = orderRepository;
        this.clock = clock;
    }

    public Order create(UUID customerId, Currency currency, List<OrderLine> lines) {
        Order order = Order.create(customerId, currency, lines, clock.instant());
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getById(UUID id) {
        return findOrThrow(id);
    }

    @Transactional(readOnly = true)
    public Page<Order> list(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    public Order confirm(UUID id) {
        Order order = findOrThrow(id);
        order.confirm(clock.instant());
        return orderRepository.save(order);
    }

    public Order cancel(UUID id) {
        Order order = findOrThrow(id);
        order.cancel(clock.instant());
        return orderRepository.save(order);
    }

    private Order findOrThrow(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }
}
