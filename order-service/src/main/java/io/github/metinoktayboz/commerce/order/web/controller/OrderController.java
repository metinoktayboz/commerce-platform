package io.github.metinoktayboz.commerce.order.web.controller;

import io.github.metinoktayboz.commerce.order.domain.Order;
import io.github.metinoktayboz.commerce.order.domain.OrderLine;
import io.github.metinoktayboz.commerce.order.service.OrderService;
import io.github.metinoktayboz.commerce.order.web.dto.CreateOrderRequest;
import io.github.metinoktayboz.commerce.order.web.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        Order order = orderService.create(
                request.customerId(), request.currency(), toOrderLines(request.lines()));
        URI location = URI.create("/orders/" + order.getId());
        return ResponseEntity.created(location).body(OrderResponse.from(order));
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable UUID id) {
        return OrderResponse.from(orderService.getById(id));
    }

    @GetMapping
    public PagedModel<OrderResponse> list(Pageable pageable) {
        Pageable newestFirst = PageRequest.of(
                pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST);
        return new PagedModel<>(orderService.list(newestFirst).map(OrderResponse::from));
    }

    @PostMapping("/{id}/confirm")
    public OrderResponse confirm(@PathVariable UUID id) {
        return OrderResponse.from(orderService.confirm(id));
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id) {
        return OrderResponse.from(orderService.cancel(id));
    }

    private static List<OrderLine> toOrderLines(List<CreateOrderRequest.Line> lines) {
        return lines.stream()
                .map(line -> new OrderLine(line.productCode(), line.quantity(), line.unitPrice()))
                .toList();
    }
}
