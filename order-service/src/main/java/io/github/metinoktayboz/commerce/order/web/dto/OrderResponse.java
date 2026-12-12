package io.github.metinoktayboz.commerce.order.web.dto;

import io.github.metinoktayboz.commerce.order.domain.Order;
import io.github.metinoktayboz.commerce.order.domain.OrderLine;
import io.github.metinoktayboz.commerce.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        UUID customerId,
        Currency currency,
        OrderStatus status,
        BigDecimal totalAmount,
        List<Line> lines,
        Instant createdAt,
        Instant updatedAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getCurrency(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getLines().stream().map(Line::from).toList(),
                order.getCreatedAt(),
                order.getUpdatedAt());
    }

    public record Line(String productCode, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

        static Line from(OrderLine line) {
            return new Line(line.productCode(), line.quantity(), line.unitPrice(), line.lineTotal());
        }
    }
}
