package io.github.metinoktayboz.commerce.order.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    private static final UUID CUSTOMER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final Currency TRY = Currency.getInstance("TRY");
    private static final Instant CREATED_AT = Instant.parse("2026-12-06T10:00:00Z");
    private static final Instant LATER = Instant.parse("2026-12-06T11:00:00Z");

    private static OrderLine line(String productCode, int quantity, String unitPrice) {
        return new OrderLine(productCode, quantity, new BigDecimal(unitPrice));
    }

    private static Order newOrder() {
        return Order.create(CUSTOMER_ID, TRY, List.of(line("SKU-1", 1, "10.00")), CREATED_AT);
    }

    @Test
    void newOrderStartsInCreatedStatus() {
        Order order = newOrder();

        assertThat(order.getId()).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.getCurrency()).isEqualTo(TRY);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CREATED);
        assertThat(order.getCreatedAt()).isEqualTo(CREATED_AT);
        assertThat(order.getUpdatedAt()).isEqualTo(CREATED_AT);
    }

    @Test
    void totalAmountIsSumOfLineTotals() {
        Order order = Order.create(CUSTOMER_ID, TRY,
                List.of(line("SKU-1", 2, "10.50"), line("SKU-2", 1, "5.25")), CREATED_AT);

        assertThat(order.getTotalAmount()).isEqualByComparingTo("26.25");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void orderWithoutLinesIsRejected(List<OrderLine> lines) {
        assertThatThrownBy(() -> Order.create(CUSTOMER_ID, TRY, lines, CREATED_AT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void customerIdIsRequired() {
        assertThatThrownBy(() -> Order.create(null, TRY, List.of(line("SKU-1", 1, "10.00")), CREATED_AT))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void currencyIsRequired() {
        assertThatThrownBy(() -> Order.create(CUSTOMER_ID, null, List.of(line("SKU-1", 1, "10.00")), CREATED_AT))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void confirmingCreatedOrderMovesToConfirmed() {
        Order order = newOrder();

        order.confirm(LATER);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.getUpdatedAt()).isEqualTo(LATER);
        assertThat(order.getCreatedAt()).isEqualTo(CREATED_AT);
    }

    @Test
    void cancellingConfirmedOrderMovesToCancelled() {
        Order order = newOrder();
        order.confirm(LATER);

        order.cancel(LATER);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void confirmingCancelledOrderIsRejected() {
        Order order = newOrder();
        order.cancel(LATER);

        assertThatThrownBy(() -> order.confirm(LATER))
                .isInstanceOfSatisfying(OrderStateTransitionException.class, ex -> {
                    assertThat(ex.getCurrent()).isEqualTo(OrderStatus.CANCELLED);
                    assertThat(ex.getTarget()).isEqualTo(OrderStatus.CONFIRMED);
                });
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void confirmingTwiceIsRejected() {
        Order order = newOrder();
        order.confirm(LATER);

        assertThatThrownBy(() -> order.confirm(LATER))
                .isInstanceOf(OrderStateTransitionException.class);
    }

    @Test
    void laterChangesToInputListDoNotAffectOrder() {
        List<OrderLine> input = new ArrayList<>(List.of(line("SKU-1", 1, "10.00")));
        Order order = Order.create(CUSTOMER_ID, TRY, input, CREATED_AT);

        input.add(line("SKU-2", 1, "99.00"));

        assertThat(order.getLines()).hasSize(1);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("10.00");
    }

    @Test
    void returnedLinesCannotBeModified() {
        Order order = newOrder();

        assertThatThrownBy(() -> order.getLines().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
