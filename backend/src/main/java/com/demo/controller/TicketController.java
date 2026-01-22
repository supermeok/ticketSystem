package com.demo.controller;

import com.demo.common.Result;
import com.demo.entity.Ticket;
import com.demo.service.TicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @GetMapping("/my")
    public Result<List<Ticket>> getMyTickets() {
        try {
            // 从SecurityContext获取当前登录用户ID
            Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            List<Ticket> tickets = ticketService.getMyTickets(userId);
            return Result.success(tickets);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{ticketId}/refund")
    public Result<Ticket> refundTicket(@PathVariable Long ticketId) {
        try {
            Ticket ticket = ticketService.refundTicket(ticketId);
            return Result.success(ticket);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


    @DeleteMapping("/{ticketId}")
    public Result<Void> deleteTicket(@PathVariable Long ticketId) {
        try {
            ticketService.deleteTicket(ticketId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
