package com.ticketapp.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ticketapp.backend.dto.TicketHistoryRow;
import com.ticketapp.backend.entity.TicketOrderItem;
import com.ticketapp.backend.entity.TicketOrderItemId;

public interface TicketOrderItemRepository
        extends JpaRepository<TicketOrderItem, TicketOrderItemId> {

    /** Kullanıcının tarihli satın alma geçmişi, en yeni sipariş en üstte. */
    @Query("""
            SELECT new com.ticketapp.backend.dto.TicketHistoryRow(
                item.id.orderId, item.eventTitle, item.ticketType, item.unitPrice,
                item.purchasedAt, ticket.ticketId, ticket.ticketNumber, event.imageUrl)
            FROM TicketOrderItem item
            JOIN IssuedTicket ticket
              ON ticket.orderId = item.id.orderId AND ticket.eventId = item.id.eventId
            LEFT JOIN Event event ON event.id = item.id.eventId
            WHERE item.userUid = :userUid
            ORDER BY item.purchasedAt DESC, item.id.orderId, item.id.eventId,
                     ticket.ticketNumber
            """)
    List<TicketHistoryRow> findTicketHistory(@Param("userUid") String userUid);
}
