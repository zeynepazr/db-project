package com.buyticket.controller;

import com.buyticket.dto.service.ServiceResponse;
import com.buyticket.dto.service.ServiceSeatResponse;
import com.buyticket.exception.BadRequestException;
import com.buyticket.service.ServiceTripService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceTripService serviceTripService;

    public ServiceController(ServiceTripService serviceTripService) {
        this.serviceTripService = serviceTripService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> searchServices(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        if (from.isBlank() || to.isBlank()) {
            throw new BadRequestException("From and to city parameters are required.");
        }

        List<ServiceResponse> responses = serviceTripService.search(from.toLowerCase(), to.toLowerCase(), date);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{serviceId}/seats")
    public ResponseEntity<ServiceSeatResponse> getSeatDetails(@PathVariable UUID serviceId) {
        return ResponseEntity.ok(serviceTripService.getSeatDetails(serviceId));
    }
}

