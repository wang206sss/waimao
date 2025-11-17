package com.instrument.service.impl;

import com.instrument.entity.Order;
import com.instrument.repository.OrderRepository;
import com.instrument.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    public Page<Order> findWithFilters(Map<String, Object> params, Pageable pageable) {
        // 创建基础的Example查询
        Order probe = new Order();
        ExampleMatcher matcher = ExampleMatcher.matchingAll()
                .withIgnoreCase()
                .withStringMatcher(ExampleMatcher.StringMatcher.CONTAINING);

        // 安全地设置基本查询条件
        try {
            if (params.containsKey("orderNumber") && params.get("orderNumber") != null) {
                probe.setOrderNumber(String.valueOf(params.get("orderNumber")));
            }
            if (params.containsKey("status") && params.get("status") != null) {
                try {
                    probe.setStatus(Order.OrderStatus.valueOf(String.valueOf(params.get("status")).toUpperCase()));
                } catch (IllegalArgumentException e) {
                    // 忽略无效的状态值
                }
            }
        } catch (Exception e) {
            // 如果参数转换出错，继续执行基本查询
        }

        Example<Order> example = Example.of(probe, matcher);
        return orderRepository.findAll(example, pageable);
    }

    @Override
    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid order ID: " + id));
    }

    @Override
    @Transactional
    public void updateOrderStatus(Long id, Order.OrderStatus status) {
        Order order = findById(id);
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        
        // 根据状态设置对应的时间戳
        if (status == Order.OrderStatus.SHIPPED) {
            order.setShippedAt(LocalDateTime.now());
        } else if (status == Order.OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {
        Order order = findById(id);
        
        // 检查是否可以取消订单
        if (order.getStatus() == Order.OrderStatus.DELIVERED || 
            order.getStatus() == Order.OrderStatus.REFUNDED) {
            throw new IllegalStateException("该订单状态不允许取消");
        }
        
        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new IllegalArgumentException("订单不存在: ID = " + id);
        }
        orderRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> getOrderStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取订单总数
        long totalOrders = orderRepository.count();
        statistics.put("totalOrders", totalOrders);
        
        // 获取今日订单数
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long todayOrders = orderRepository.countByCreatedAtAfter(startOfDay);
        statistics.put("todayOrders", todayOrders);
        
        // 获取各状态订单数
        for (Order.OrderStatus status : Order.OrderStatus.values()) {
            long count = orderRepository.countByStatus(status);
            statistics.put(status.name().toLowerCase() + "Count", count);
        }
        
        return statistics;
    }
}