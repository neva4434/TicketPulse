package com.ticketapp.backend.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticketapp.backend.dto.OrderDto.OrderItem;
import com.ticketapp.backend.dto.OrderDto.OrderReceipt;
import com.ticketapp.backend.dto.OrderDto.TicketHistoryItem;
import com.ticketapp.backend.entity.Event;
import com.ticketapp.backend.entity.TicketOrderItem;
import com.ticketapp.backend.entity.TicketOrderItemId;
import com.ticketapp.backend.exception.BadRequestException;
import com.ticketapp.backend.exception.ConflictException;
import com.ticketapp.backend.repository.EventRepository;
import com.ticketapp.backend.repository.TicketOrderItemRepository;

@Service
public class OrderService {

    private final EventRepository events;
    private final TicketOrderItemRepository orderItems;

    public OrderService(EventRepository events, TicketOrderItemRepository orderItems) {
        this.events = events;
        this.orderItems = orderItems;
    }

    /** Sepeti tek işlemde (transaction) onaylar: biri başarısız olursa hiçbir bilet satılmaz. */
    @Transactional
    public OrderReceipt confirm(String userUid, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new BadRequestException("Your cart is empty.");
        }

        Map<Long, OrderItem> itemsByEvent = new TreeMap<>();
        for (OrderItem item : items) {
            if (item == null
                    || item.eventId() == null
                    || item.eventId() < 1
                    || item.quantity() < 1
                    || !("standard".equals(item.type()) || "student".equals(item.type()))) {
                throw new BadRequestException("One of the ticket selections is invalid.");
            }
            if (itemsByEvent.putIfAbsent(item.eventId(), item) != null) {
                throw new BadRequestException("An event appears twice in the cart.");
            }
        }

        UUID orderId = UUID.randomUUID();
        OffsetDateTime purchasedAt = OffsetDateTime.now(ZoneOffset.UTC);
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : itemsByEvent.values()) {
            int reserved = events.reserveTickets(item.eventId(), item.quantity());

            if (reserved == 0) {
                String title = events.findById(item.eventId())
                        .map(Event::getTitle)
                        .orElse("Event #" + item.eventId());
                throw new ConflictException(
                        "Tickets are unavailable in that quantity for " + title + ".");
            }

            Event event = events.findById(item.eventId()).orElseThrow();
            BigDecimal price = "student".equals(item.type())
                    ? event.getStudentPrice()
                    : event.getRegularPrice();

            orderItems.save(new TicketOrderItem(
                    new TicketOrderItemId(orderId, event.getId()),
                    userUid,
                    event.getTitle(),
                    item.type(),
                    item.quantity(),
                    price,
                    purchasedAt));

            total = total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
        }

        return new OrderReceipt(orderId, total);
    }

    @Transactional(readOnly = true)
    public List<TicketHistoryItem> findTickets(String userUid) {
        return orderItems.findTicketHistory(userUid)
                .stream()
                .map(row -> new TicketHistoryItem(
                        row.orderId(),
                        row.eventTitle(),
                        row.ticketType(),
                        row.unitPrice(),
                        row.purchasedAt(),
                        "TP-" + row.ticketId(),
                        row.ticketNumber(),
                        row.imageUrl()))
                .toList();
    }
}
