package com.ticketapp.backend;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class OrderController {

    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping("/api/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderReceipt confirm(@AuthenticationPrincipal Jwt user,
                                @RequestBody OrderRequest request) {
        return orders.confirm(user.getSubject(), request.items());
    }
@GetMapping("/api/orders/my")
public List<OrderService.TicketHistoryItem> myTickets(
        @AuthenticationPrincipal Jwt user) {
    return orders.findTickets(user.getSubject());
}
    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail orderError(ResponseStatusException error) {
        return error.getBody();
    }

    public record OrderRequest(List<OrderItem> items) {}

    public record OrderItem(Long eventId, String type, int quantity) {}

    public record OrderReceipt(UUID orderId, BigDecimal total) {}
}