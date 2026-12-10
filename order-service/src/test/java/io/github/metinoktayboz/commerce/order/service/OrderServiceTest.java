package io.github.metinoktayboz.commerce.order.service;

import io.github.metinoktayboz.commerce.order.domain.Order;
import io.github.metinoktayboz.commerce.order.domain.OrderLine;
import io.github.metinoktayboz.commerce.order.domain.OrderStateTransitionException;
import io.github.metinoktayboz.commerce.order.domain.OrderStatus;
import io.github.metinoktayboz.commerce.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-10T10:00:00Z");
    private static final Instant NOW = Instant.parse("2026-12-10T10:30:00Z");
    private static final UUID CUSTOMER_ID = UUID.fromString("3f2b8c1e-7a4d-4e2b-9c1a-5d6e7f8a9b0c");
    private static final Currency USD = Currency.getInstance("USD");
    private static final List<OrderLine> LINES =
            List.of(new OrderLine("SKU-1", 2, new BigDecimal("10.00")));

    @Mock
    private OrderRepository orderRepository;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createSavesNewOrderWithCurrentTime() {
        when(orderRepository.save(any(Order.class))).then(returnsFirstArg());

        Order order = orderService.create(CUSTOMER_ID, USD, LINES);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getCreatedAt()).isEqualTo(NOW);
        verify(orderRepository).save(order);
    }

    @Test
    void getByIdReturnsExistingOrder() {
        Order order = existingOrder();

        assertThat(orderService.getById(order.getId())).isSameAs(order);
    }

    @Test
    void getByIdThrowsWhenOrderDoesNotExist() {
        UUID unknownId = UUID.randomUUID();
        when(orderRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getById(unknownId))
                .isInstanceOfSatisfying(OrderNotFoundException.class,
                        e -> assertThat(e.getOrderId()).isEqualTo(unknownId));
    }

    @Test
    void confirmUpdatesOrderAndSavesIt() {
        Order order = existingOrder();
        when(orderRepository.save(order)).thenReturn(order);

        Order confirmed = orderService.confirm(order.getId());

        assertThat(confirmed.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(confirmed.getUpdatedAt()).isEqualTo(NOW);
        verify(orderRepository).save(order);
    }

    @Test
    void cancelUpdatesOrderAndSavesIt() {
        Order order = existingOrder();
        when(orderRepository.save(order)).thenReturn(order);

        Order cancelled = orderService.cancel(order.getId());

        assertThat(cancelled.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(cancelled.getUpdatedAt()).isEqualTo(NOW);
        verify(orderRepository).save(order);
    }

    @Test
    void rejectedTransitionIsNotSaved() {
        Order order = existingOrder();
        order.cancel(CREATED_AT);

        assertThatThrownBy(() -> orderService.confirm(order.getId()))
                .isInstanceOf(OrderStateTransitionException.class);

        verify(orderRepository, never()).save(any(Order.class));
    }

    private Order existingOrder() {
        Order order = Order.create(CUSTOMER_ID, USD, LINES, CREATED_AT);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        return order;
    }
}
