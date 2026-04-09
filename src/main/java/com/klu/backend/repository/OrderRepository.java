package com.klu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.backend.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
