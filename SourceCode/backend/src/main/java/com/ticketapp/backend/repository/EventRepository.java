package com.ticketapp.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ticketapp.backend.entity.Event;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByArchivedFalseOrderByStartsAtAscIdAsc();

    List<Event> findAllByArchivedFalseOrderByTitleAsc();

    Optional<Event> findByIdAndArchivedFalse(Long id);

    /** Stok yeterliyse tek sorguda düşer; aynı anda gelen siparişlerde fazla satışı önler. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Event e
            SET e.remainingTickets = e.remainingTickets - :quantity
            WHERE e.id = :id AND e.archived = false AND e.remainingTickets >= :quantity
            """)
    int reserveTickets(@Param("id") long id, @Param("quantity") int quantity);

    /** Admin stok değişikliği: başka biri değiştirmediyse (expected) günceller. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            UPDATE Event e
            SET e.remainingTickets = :remaining
            WHERE e.id = :id AND e.remainingTickets = :expected
            """)
    int updateStock(
            @Param("id") long id,
            @Param("expected") int expected,
            @Param("remaining") int remaining);
}
