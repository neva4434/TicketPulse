package com.ticketapp.backend;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
public class AdminMessageController {

    private final JdbcTemplate jdbc;
    private final String adminUid;

    public AdminMessageController(
            JdbcTemplate jdbc,
            @Value("${TICKETPULSE_ADMIN_UID:}") String adminUid) {
        this.jdbc = jdbc;
        this.adminUid = adminUid;
    }

@GetMapping("/messages")
    public List<Map<String, Object>> list(@AuthenticationPrincipal Jwt jwt) {
      System.out.println("ADMIN CHECK | UID set=" + !adminUid.isBlank()
        + " | UID matches=" + (jwt != null && adminUid.equals(jwt.getSubject())));
        requireAdmin(jwt);

        return jdbc.queryForList("""
                SELECT q.id, e.title AS event_title, q.question, q.answer
                FROM event_questions q
                JOIN events e ON e.id = q.event_id
                ORDER BY q.id
                """);
    }

@PatchMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reply(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("id") long id,
            @RequestBody Reply body) {
        requireAdmin(jwt);

        String answer = body.answer() == null ? "" : body.answer().strip();
        if (answer.isEmpty() || answer.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Answer must be 1 to 500 characters.");
        }

        int updated = jdbc.update("""
                UPDATE event_questions
                SET answer = ?
                WHERE id = ? AND answer IS NULL
                """, answer, id);

        if (updated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Question is no longer pending.");
        }
    }
@DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
public void delete(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable("id") long id) {
    requireAdmin(jwt);
    jdbc.update("DELETE FROM event_questions WHERE id = ?", id);
}
@GetMapping("/stock")
public List<Map<String, Object>> listStock(@AuthenticationPrincipal Jwt jwt) {
    System.out.println("STOCK: istege ulasildi");
    requireAdmin(jwt);
    System.out.println("STOCK: admin kontrolu gecti");

    return jdbc.queryForList("""
            SELECT id, title, remaining_tickets
            FROM events
            WHERE archived = FALSE
            ORDER BY title
            """);
}
@PatchMapping("/stock/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void updateStock(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable("id") long id,
        @RequestBody StockUpdate body) {
    requireAdmin(jwt);

    if (body.expected() == null || body.remaining() == null
            || body.expected() < 0 || body.remaining() < 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Stock must be a non-negative whole number.");
    }

    int updated = jdbc.update("""
            UPDATE events
            SET remaining_tickets = ?
            WHERE id = ? AND remaining_tickets = ?
            """, body.remaining(), id, body.expected());

    if (updated == 0) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Stock changed. Reload stock and try again.");
    }
}

public record StockUpdate(Integer expected, Integer remaining) {}
@PostMapping("/events")
@ResponseStatus(HttpStatus.CREATED)
public void createEvent(
        @AuthenticationPrincipal Jwt jwt,
        @RequestBody NewEvent body) {
    requireAdmin(jwt);
    saveEvent(null, body);
}

@PatchMapping("/events/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void editEvent(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable("id") long id,
        @RequestBody NewEvent body) {
    requireAdmin(jwt);
    saveEvent(id, body);
}

@DeleteMapping("/events/{id}")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void archiveEvent(
        @AuthenticationPrincipal Jwt jwt,
        @PathVariable("id") long id) {
    requireAdmin(jwt);
    jdbc.update("UPDATE events SET archived = TRUE WHERE id = ?", id);
}

private void saveEvent(Long id, NewEvent body) {
    String title = clean(body.title());
    String category = clean(body.category());
    String venue = clean(body.venue());
    String imageUrl = clean(body.imageUrl());

    if (title.isEmpty() || title.length() > 255
            || category.isEmpty() || category.length() > 255
            || venue.isEmpty() || venue.length() > 255
            || imageUrl.length() > 255
            || body.startsAt() == null
            || (id == null
                && (body.remainingTickets() == null || body.remainingTickets() < 0))
            || !validPrice(body.regularPrice())
            || !validPrice(body.studentPrice())
            || body.studentPrice().compareTo(body.regularPrice()) >= 0) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Check the event fields. Student price must be lower than standard price.");
    }

    if (id != null) {
        int updated = jdbc.update("""
                UPDATE events
                SET title = ?, category = ?, venue = ?, starts_at = ?,
                    regular_price = ?, student_price = ?, image_url = NULLIF(?, '')
                WHERE id = ? AND archived = FALSE
                """,
                title, category, venue, body.startsAt(), body.regularPrice(),
                body.studentPrice(), imageUrl, id);

        if (updated == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event is unavailable.");
        }
        return;
    }

    jdbc.update("""
            INSERT INTO events (
                title, category, venue, starts_at, regular_price,
                student_price, remaining_tickets, image_url
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, NULLIF(?, ''))
            """,
            title, category, venue, body.startsAt(), body.regularPrice(),
            body.studentPrice(), body.remainingTickets(), imageUrl);
}
private static String clean(String value) {
    return value == null ? "" : value.strip();
}

private static boolean validPrice(BigDecimal price) {
    return price != null
            && price.signum() >= 0
            && price.compareTo(new BigDecimal("99999999.99")) <= 0
            && price.stripTrailingZeros().scale() <= 2;
}

public record NewEvent(
        String title,
        String category,
        String venue,
        OffsetDateTime startsAt,
        BigDecimal regularPrice,
        BigDecimal studentPrice,
        Integer remainingTickets,
        String imageUrl) {}
    private void requireAdmin(Jwt jwt) {
        if (jwt == null || adminUid.isBlank() || !adminUid.equals(jwt.getSubject())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    public record Reply(String answer) {}
}
