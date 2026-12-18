package com.ticketapp.backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ticketapp.backend.dto.AdminDto.Message;
import com.ticketapp.backend.dto.AdminDto.NewEvent;
import com.ticketapp.backend.dto.AdminDto.Reply;
import com.ticketapp.backend.dto.AdminDto.Stock;
import com.ticketapp.backend.dto.AdminDto.StockUpdate;
import com.ticketapp.backend.entity.Event;
import com.ticketapp.backend.exception.BadRequestException;
import com.ticketapp.backend.exception.ConflictException;
import com.ticketapp.backend.exception.ResourceNotFoundException;
import com.ticketapp.backend.repository.EventQuestionRepository;
import com.ticketapp.backend.repository.EventRepository;

/** Admin paneli iş kuralları. Yetki kontrolü security katmanında (ROLE_ADMIN) yapılır. */
@Service
public class AdminService {

    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final EventRepository events;
    private final EventQuestionRepository questions;

    public AdminService(EventRepository events, EventQuestionRepository questions) {
        this.events = events;
        this.questions = questions;
    }

    // ---- Mesajlar (ürün soruları) ----

    @Transactional(readOnly = true)
    public List<Message> listMessages() {
        return questions.findAllWithEvent()
                .stream()
                .map(q -> new Message(
                        q.getId(), q.getEvent().getTitle(), q.getQuestion(), q.getAnswer()))
                .toList();
    }

    @Transactional
    public void reply(long id, Reply body) {
        String answer = body == null ? "" : clean(body.answer());
        if (answer.isEmpty() || answer.length() > 500) {
            throw new BadRequestException("Answer must be 1 to 500 characters.");
        }

        if (questions.answerIfPending(id, answer) == 0) {
            throw new ConflictException("Question is no longer pending.");
        }
    }

    @Transactional
    public void deleteMessage(long id) {
        questions.deleteById(id);
    }

    // ---- Stok ----

    @Transactional(readOnly = true)
    public List<Stock> listStock() {
        return events.findAllByArchivedFalseOrderByTitleAsc()
                .stream()
                .map(e -> new Stock(e.getId(), e.getTitle(), e.getRemainingTickets()))
                .toList();
    }

    @Transactional
    public void updateStock(long id, StockUpdate body) {
        if (body == null
                || body.expected() == null
                || body.remaining() == null
                || body.expected() < 0
                || body.remaining() < 0) {
            throw new BadRequestException("Stock must be a non-negative whole number.");
        }

        if (events.updateStock(id, body.expected(), body.remaining()) == 0) {
            throw new ConflictException("Stock changed. Reload stock and try again.");
        }
    }

    // ---- Ürün (etkinlik) ekleme / düzenleme ----

    @Transactional
    public void createEvent(NewEvent body) {
        validate(body, true);
        events.save(new Event(
                clean(body.title()),
                clean(body.category()),
                clean(body.venue()),
                body.startsAt(),
                body.regularPrice(),
                body.studentPrice(),
                body.remainingTickets(),
                clean(body.imageUrl())));
    }

    @Transactional
    public void editEvent(long id, NewEvent body) {
        validate(body, false);
        Event event = events.findByIdAndArchivedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event is unavailable."));
        // Entity yönetilen durumda: değişiklikler transaction sonunda otomatik kaydedilir.
        event.updateDetails(
                clean(body.title()),
                clean(body.category()),
                clean(body.venue()),
                body.startsAt(),
                body.regularPrice(),
                body.studentPrice(),
                clean(body.imageUrl()));
    }

    @Transactional
    public void archiveEvent(long id) {
        events.findById(id).ifPresent(Event::archive);
    }

    private static void validate(NewEvent body, boolean creating) {
        if (body == null) {
            throw new BadRequestException("Check the event fields.");
        }
        String title = clean(body.title());
        String category = clean(body.category());
        String venue = clean(body.venue());
        String imageUrl = clean(body.imageUrl());

        if (title.isEmpty()
                || title.length() > 255
                || category.isEmpty()
                || category.length() > 255
                || venue.isEmpty()
                || venue.length() > 255
                || imageUrl.length() > 255
                || body.startsAt() == null
                || (creating && (body.remainingTickets() == null || body.remainingTickets() < 0))
                || !validPrice(body.regularPrice())
                || !validPrice(body.studentPrice())
                || body.studentPrice().compareTo(body.regularPrice()) >= 0) {
            throw new BadRequestException(
                    "Check the event fields. Student price must be lower than standard price.");
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static boolean validPrice(BigDecimal price) {
        return price != null
                && price.signum() >= 0
                && price.compareTo(MAX_PRICE) <= 0
                && price.stripTrailingZeros().scale() <= 2;
    }
}
