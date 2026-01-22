package com.demo.service;

import com.demo.entity.Ticket;
import com.demo.mapper.OrderMapper;
import com.demo.mapper.TicketMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private OrderMapper orderMapper;

    public Ticket getById(Long ticketId) {
        return ticketMapper.selectById(ticketId);
    }

    public Ticket getByOrderId(Long orderId) {
        return ticketMapper.selectByOrderId(orderId);
    }

    public List<Ticket> getMyTickets(Long userId) {
        return ticketMapper.selectByUserId(userId);
    }

    /**
     * 退票
     */
    @Transactional
    public Ticket refundTicket(Long ticketId) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new RuntimeException("车票不存在");
        }
        if (!"未使用".equals(ticket.getTicketStatus())) {
            throw new RuntimeException("只能退未使用的车票");
        }

        ticket.setTicketStatus("已退票");
        ticketMapper.update(ticket);

        // 更新对应订单状态
        if (ticket.getOrderId() != null) {
            var order = orderMapper.selectById(ticket.getOrderId());
            if (order != null) {
                order.setOrderStatus("已退票");
                orderMapper.update(order);
            }
        }

        return ticket;
    }

    public void deleteTicket(Long ticketId) {
        //先查询是否符合车票删除条件
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new RuntimeException("车票不存在");
        }
        if (!"已退票".equals(ticket.getTicketStatus())) {
            throw new RuntimeException("只能删除已退票的车票");
        }
        ticketMapper.delete(ticketId);
    }


}
