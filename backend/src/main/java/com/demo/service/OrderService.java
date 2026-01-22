package com.demo.service;

import com.demo.entity.Order;
import com.demo.entity.SeatType;
import com.demo.entity.Ticket;
import com.demo.entity.Train;
import com.demo.mapper.OrderMapper;
import com.demo.mapper.TicketMapper;
import com.demo.util.RedisLockUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private TrainService trainService;

    @Autowired
    private RedisLockUtil redisLockUtil;

    public Order getById(Long orderId) {
        return orderMapper.selectById(orderId);
    }

    public List<Order> getByUserId(Long userId) {
        List<Order> orders = orderMapper.selectByUserId(userId);
        return orders;
    }

    /**
     * 创建订单（订单和车票一对一）
     */
    @Transactional
    public Order createOrder(Order order) {
        // 生成锁的唯一值
        String lockValue = UUID.randomUUID().toString();
        String lockKey = "order:train:" + order.getTrainId() + ":seat:" + order.getSeatType();
        
        // 尝试获取分布式锁，锁超时时间30秒
        boolean lockAcquired = false;
        try {
            lockAcquired = redisLockUtil.lockWithRetry(lockKey, lockValue, 30, 3, 100);
            if (!lockAcquired) {
                throw new RuntimeException("获取锁失败，请稍后重试");
            }

            // 查询车次信息
            Train train = trainService.getTrainById(order.getTrainId());
            if (train == null) {
                throw new RuntimeException("车次不存在");
            }

            // 解析座位类型JSON
            List<SeatType> seatTypes = train.getSeatTypes();
            if (seatTypes == null || seatTypes.isEmpty()) {
                throw new RuntimeException("车次座位信息不存在");
            }

            // 查找对应的座位类型并检查可用数量
            SeatType targetSeatType = null;
            for (SeatType seatType : seatTypes) {
                if (order.getSeatType().equals(seatType.getType())) {
                    targetSeatType = seatType;
                    break;
                }
            }

            if (targetSeatType == null) {
                throw new RuntimeException("座位类型不存在: " + order.getSeatType());
            }

            // 检查可用数量
            if (targetSeatType.getAvailable() == null || targetSeatType.getAvailable() <= 0) {
                throw new RuntimeException("该座位类型已售罄");
            }

            // 减少可用数量
            targetSeatType.setAvailable(targetSeatType.getAvailable() - 1);

            // 更新车次的座位类型JSON
            train.setSeatTypes(seatTypes);
            trainService.updateTrain(train);

            // 创建订单
            order.setOrderTime(LocalDateTime.now());
            order.setOrderStatus("待支付");
            orderMapper.insert(order);

            // 创建对应的车票（未使用状态）
            Ticket ticket = new Ticket();
            ticket.setOrderId(order.getOrderId());
            ticket.setTrainId(order.getTrainId());
            ticket.setPassengerId(order.getPassengerId());
            ticket.setTrainNumber(order.getTrainNumber());
            ticket.setDepartureStation(order.getDepartureStation());
            ticket.setArrivalStation(order.getArrivalStation());
            ticket.setDepartureTime(order.getDepartureTime());
            ticket.setPassengerName(order.getPassengerName());
            ticket.setSeatNumber(order.getSeatNumber());
            ticket.setSeatType(order.getSeatType());
            ticket.setTicketPrice(order.getTotalAmount());
            ticket.setTicketStatus("未使用");
            ticket.setTicketType("成人票");
            ticket.setArrivalTime(order.getArrivalTime());

            ticketMapper.insert(ticket);

            return order;
        } finally {
            // 释放锁
            if (lockAcquired) {
                redisLockUtil.releaseLock(lockKey, lockValue);
            }
        }
    }

    /**
     * 支付订单
     */
    @Transactional
    public Order payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"待支付".equals(order.getOrderStatus())) {
            throw new RuntimeException("订单状态不正确");
        }

        order.setOrderStatus("已支付");
        orderMapper.update(order);

        return order;
    }

    /**
     * 取消订单
     */
    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!"待支付".equals(order.getOrderStatus())) {
            throw new RuntimeException("只能取消待支付订单");
        }

        // 生成锁的唯一值
        String lockValue = UUID.randomUUID().toString();
        String lockKey = "order:train:" + order.getTrainId() + ":seat:" + order.getSeatType();
        
        // 尝试获取分布式锁，锁超时时间30秒
        boolean lockAcquired = false;
        try {
            lockAcquired = redisLockUtil.lockWithRetry(lockKey, lockValue, 30, 3, 100);
            if (!lockAcquired) {
                throw new RuntimeException("获取锁失败，请稍后重试");
            }

            // 查询车次信息
            Train train = trainService.getTrainById(order.getTrainId());
            if (train != null) {
                // 解析座位类型JSON
                List<SeatType> seatTypes = train.getSeatTypes();
                if (seatTypes != null && !seatTypes.isEmpty()) {
                    // 查找对应的座位类型并增加可用数量
                    for (SeatType seatType : seatTypes) {
                        if (order.getSeatType().equals(seatType.getType())) {
                            // 增加可用数量
                            if (seatType.getAvailable() == null) {
                                seatType.setAvailable(0);
                            }
                            seatType.setAvailable(seatType.getAvailable() + 1);
                            break;
                        }
                    }

                    // 更新车次的座位类型JSON
                    train.setSeatTypes(seatTypes);
                    trainService.updateTrain(train);
                }
            }

            // 更新订单状态
            order.setOrderStatus("已取消");
            orderMapper.update(order);

            // 删除对应的车票
            Ticket ticket = ticketMapper.selectByOrderId(orderId);
            if (ticket != null) {
                ticketMapper.delete(ticket.getTicketId());
            }

            return order;
        } finally {
            // 释放锁
            if (lockAcquired) {
                redisLockUtil.releaseLock(lockKey, lockValue);
            }
        }
    }

    public void deleteOrder(Long orderId) {
        // 先删除对应的车票
        Ticket ticket = ticketMapper.selectByOrderId(orderId);
        if (ticket != null) {
            ticketMapper.delete(ticket.getTicketId());
        }
        // 删除订单
        orderMapper.delete(orderId);
    }
}
