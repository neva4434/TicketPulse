package com.ticketapp.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ticketapp.backend.dto.OrderDto.OrderReceipt;
import com.ticketapp.backend.dto.OrderDto.OrderRequest;
import com.ticketapp.backend.dto.OrderDto.TicketHistoryItem;
import com.ticketapp.backend.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderReceipt confirm(
            @AuthenticationPrincipal Jwt user, @RequestBody OrderRequest request) {
        return orders.confirm(user.getSubject(), request == null ? null : request.items());
    }

    /** Tarihli satın alma geçmişi. */
    @GetMapping("/my")
    public List<TicketHistoryItem> myTickets(@AuthenticationPrincipal Jwt user) {
        return orders.findTickets(user.getSubject());
    }
}
