package com.demo.mapper;

import com.demo.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface TicketMapper {
    Ticket selectById(Long ticketId);
    Ticket selectByOrderId(Long orderId);
    List<Ticket> selectByUserId(Long userId);
    int insert(Ticket ticket);
    int update(Ticket ticket);
    int delete(Long ticketId);
}
