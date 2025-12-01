package com.buyticket.controller;

import com.buyticket.dto.booking.BookingRequest;
import com.buyticket.dto.booking.BookingResponse;
import com.buyticket.dto.booking.TicketResponse;
import com.buyticket.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> createBooking(@RequestBody @Valid BookingRequest request) {
        return ResponseEntity.ok(bookingService.createBooking(request));
    }

    @GetMapping("/users/{userId}/tickets")
    public ResponseEntity<List<TicketResponse>> listTickets(@PathVariable UUID userId) {
        return ResponseEntity.ok(bookingService.listTickets(userId));
    }
}

