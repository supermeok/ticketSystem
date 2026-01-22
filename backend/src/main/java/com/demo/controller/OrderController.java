package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Order;
import com.demo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public Result<List<Order>> getOrders() {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            List<Order> orders = orderService.getByUserId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{orderId}")
    public Result<Order> getOrderDetail(@PathVariable Long orderId) {
        try {
            Order order = orderService.getById(orderId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Order> createOrder(@RequestBody Order order) {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            order.setUserId(userId); // 确保只能为自己创建订单
            Order newOrder = orderService.createOrder(order);
            return Result.success(newOrder);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderId}/pay")
    public Result<Order> payOrder(@PathVariable Long orderId) {
        try {
            Order order = orderService.payOrder(orderId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderId}/cancel")
    public Result<Order> cancelOrder(@PathVariable Long orderId) {
        try {
            Order order = orderService.cancelOrder(orderId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{orderId}")
    public Result<Void> deleteOrder(@PathVariable Long orderId) {
        try {
            orderService.deleteOrder(orderId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
