package com.ticketapp.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ticketapp.backend.dto.AdminDto.Message;
import com.ticketapp.backend.dto.AdminDto.NewEvent;
import com.ticketapp.backend.dto.AdminDto.Reply;
import com.ticketapp.backend.dto.AdminDto.Stock;
import com.ticketapp.backend.dto.AdminDto.StockUpdate;
import com.ticketapp.backend.service.AdminService;

/** Admin paneli sekmeleri: mesajlar, stok, ürün ekleme/düzenleme. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/messages")
    public List<Message> listMessages() {
        return service.listMessages();
    }

    @PatchMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reply(@PathVariable("id") long id, @RequestBody Reply body) {
        service.reply(id, body);
    }

    @DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable("id") long id) {
        service.deleteMessage(id);
    }

    @GetMapping("/stock")
    public List<Stock> listStock() {
        return service.listStock();
    }

    @PatchMapping("/stock/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStock(@PathVariable("id") long id, @RequestBody StockUpdate body) {
        service.updateStock(id, body);
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.CREATED)
    public void createEvent(@RequestBody NewEvent body) {
        service.createEvent(body);
    }

    @PatchMapping("/events/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void editEvent(@PathVariable("id") long id, @RequestBody NewEvent body) {
        service.editEvent(id, body);
    }

    @DeleteMapping("/events/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archiveEvent(@PathVariable("id") long id) {
        service.archiveEvent(id);
    }
}
