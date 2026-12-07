package io.github.metinoktayboz.commerce.order.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderLineTest {

    private static final BigDecimal VALID_PRICE = new BigDecimal("10.00");

    @Test
    void lineTotalMultipliesUnitPriceByQuantity() {
        OrderLine line = new OrderLine("SKU-1", 3, new BigDecimal("10.50"));

        assertThat(line.lineTotal()).isEqualByComparingTo("31.50");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void productCodeMustNotBeBlank(String productCode) {
        assertThatThrownBy(() -> new OrderLine(productCode, 1, VALID_PRICE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void quantityMustBePositive(int quantity) {
        assertThatThrownBy(() -> new OrderLine("SKU-1", quantity, VALID_PRICE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "-0.01"})
    void unitPriceMustBePositive(String unitPrice) {
        assertThatThrownBy(() -> new OrderLine("SKU-1", 1, new BigDecimal(unitPrice)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void unitPriceMustNotBeNull() {
        assertThatThrownBy(() -> new OrderLine("SKU-1", 1, null))
                .isInstanceOf(NullPointerException.class);
    }
}
