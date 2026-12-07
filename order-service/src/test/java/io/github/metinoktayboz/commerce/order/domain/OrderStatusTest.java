package io.github.metinoktayboz.commerce.order.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource({
            "CREATED,   CREATED,   false",
            "CREATED,   CONFIRMED, true",
            "CREATED,   CANCELLED, true",
            "CONFIRMED, CREATED,   false",
            "CONFIRMED, CONFIRMED, false",
            "CONFIRMED, CANCELLED, true",
            "CANCELLED, CREATED,   false",
            "CANCELLED, CONFIRMED, false",
            "CANCELLED, CANCELLED, false"
    })
    void transitionRules(OrderStatus from, OrderStatus to, boolean allowed) {
        assertThat(from.canTransitionTo(to)).isEqualTo(allowed);
    }
}
