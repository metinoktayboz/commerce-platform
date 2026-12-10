package io.github.metinoktayboz.commerce.order.repository;

import io.github.metinoktayboz.commerce.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
}
