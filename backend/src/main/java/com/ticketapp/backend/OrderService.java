package com.ticketapp.backend;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final JdbcTemplate jdbc;

    public OrderService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public OrderController.OrderReceipt confirm(
            String userUid, List<OrderController.OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }

        Map<Long, OrderController.OrderItem> itemsByEvent = new TreeMap<>();
        for (OrderController.OrderItem item : items) {
            if (item == null || item.eventId() == null || item.eventId() < 1
                    || item.quantity() < 1
                    || !("standard".equals(item.type()) || "student".equals(item.type()))) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "One of the ticket selections is invalid.");
            }
            if (itemsByEvent.putIfAbsent(item.eventId(), item) != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "An event appears twice in the cart.");
            }
        }

        UUID orderId = UUID.randomUUID();
        OffsetDateTime purchasedAt = OffsetDateTime.now(ZoneOffset.UTC);
        BigDecimal total = BigDecimal.ZERO;

        for (OrderController.OrderItem item : itemsByEvent.values()) {
            List<PurchasedEvent> updated = jdbc.query("""
                    UPDATE events
                    SET remaining_tickets = remaining_tickets - ?
WHERE id = ? AND archived = FALSE AND remaining_tickets >= ?
                    RETURNING title, regular_price, student_price
                    """,
                    (row, number) -> new PurchasedEvent(
                            row.getString("title"),
                            row.getBigDecimal("regular_price"),
                            row.getBigDecimal("student_price")),
                    item.quantity(), item.eventId(), item.quantity());

            if (updated.isEmpty()) {
                List<String> titles = jdbc.queryForList(
                        "SELECT title FROM events WHERE id = ?", String.class, item.eventId());
                String title = titles.isEmpty() ? "Event #" + item.eventId() : titles.get(0);
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Tickets are unavailable in that quantity for " + title + ".");
            }

            PurchasedEvent event = updated.get(0);
            BigDecimal price = "student".equals(item.type())
                    ? event.studentPrice() : event.regularPrice();

            jdbc.update("""
                    INSERT INTO ticket_order_items
                        (order_id, event_id, user_uid, event_title,
                         ticket_type, quantity, unit_price, purchased_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, orderId, item.eventId(), userUid, event.title(),
                    item.type(), item.quantity(), price, purchasedAt);

            total = total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
        }

        return new OrderController.OrderReceipt(orderId, total);
    }
public List<TicketHistoryItem> findTickets(String userUid) {
    return jdbc.query("""
            SELECT item.order_id, item.event_title, item.ticket_type,
                   item.unit_price, item.purchased_at,
                   ticket.ticket_id, ticket.ticket_number
            FROM ticket_order_items AS item
            JOIN issued_tickets AS ticket
              ON ticket.order_id = item.order_id
             AND ticket.event_id = item.event_id
            WHERE item.user_uid = ?
            ORDER BY item.purchased_at DESC, item.order_id,
                     item.event_id, ticket.ticket_number
            """,
            (row, number) -> new TicketHistoryItem(
                    row.getObject("order_id", UUID.class),
                    row.getString("event_title"),
                    row.getString("ticket_type"),
                    row.getBigDecimal("unit_price"),
                    row.getObject("purchased_at", OffsetDateTime.class),
                    "TP-" + row.getObject("ticket_id", UUID.class),
                    row.getInt("ticket_number")),
            userUid);
}

public record TicketHistoryItem(
        UUID orderId,
        String eventTitle,
        String ticketType,
        BigDecimal unitPrice,
        OffsetDateTime purchasedAt,
        String ticketCode,
        int ticketNumber) {}
    private record PurchasedEvent(
            String title, BigDecimal regularPrice, BigDecimal studentPrice) {}
}
