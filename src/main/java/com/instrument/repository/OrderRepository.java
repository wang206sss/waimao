package com.instrument.repository;

import com.instrument.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    /**
     * 根据创建时间查询订单数量
     */
    long countByCreatedAtAfter(LocalDateTime createdAt);

    /**
     * 根据状态查询订单数量
     */
    long countByStatus(Order.OrderStatus status);

    /**
     * 根据订单编号查询订单
     */
    Order findByOrderNumber(String orderNumber);

    /**
     * 根据用户ID查询订单列表
     */
    List<Order> findByUserId(Long userId);

    /**
     * 根据状态和创建时间范围查询订单
     */
    List<Order> findByStatusAndCreatedAtBetween(
            Order.OrderStatus status, 
            LocalDateTime start, 
            LocalDateTime end);
}