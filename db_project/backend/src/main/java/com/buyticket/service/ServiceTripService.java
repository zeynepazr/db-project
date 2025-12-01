package com.buyticket.service;

import com.buyticket.dto.service.ServiceResponse;
import com.buyticket.dto.service.ServiceSeatResponse;
import com.buyticket.exception.BadRequestException;
import com.buyticket.exception.ResourceNotFoundException;
import com.buyticket.model.ServiceTrip;
import com.buyticket.repository.ServiceTripRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class ServiceTripService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final ServiceTripRepository serviceTripRepository;

    public ServiceTripService(ServiceTripRepository serviceTripRepository) {
        this.serviceTripRepository = serviceTripRepository;
    }

    public List<ServiceResponse> search(String from, String to, LocalDate date) {
        return serviceTripRepository
                .findByFromCityIgnoreCaseAndToCityIgnoreCaseAndTravelDate(from, to, date)
                .stream()
                .sorted((a, b) -> a.getDepartureTime().compareTo(b.getDepartureTime()))
                .map(this::toResponse)
                .toList();
    }

    public ServiceTrip requireService(UUID id) {
        return serviceTripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found"));
    }

    public ServiceSeatResponse getSeatDetails(UUID serviceId) {
        ServiceTrip trip = requireService(serviceId);
        ServiceSeatResponse response = new ServiceSeatResponse();
        response.setServiceId(trip.getId());
        response.setSeatPrice(trip.getPrice());
        response.setTotalSeats(trip.getTotalSeats());
        response.getTakenSeats().addAll(trip.getOccupiedSeats());
        return response;
    }

    public void ensureSeatsAvailable(ServiceTrip trip, List<Integer> seats) {
        boolean invalidSeat = seats.stream().anyMatch(seat -> seat < 1 || seat > trip.getTotalSeats());
        if (invalidSeat) {
            throw new BadRequestException("One or more seats are not valid for this service.");
        }

        boolean alreadyTaken = seats.stream().anyMatch(seat -> trip.getOccupiedSeats().contains(seat));
        if (alreadyTaken) {
            throw new BadRequestException("Selected seat(s) already booked. Please refresh the seat map.");
        }
    }

    public void occupySeats(ServiceTrip trip, List<Integer> seats) {
        trip.getOccupiedSeats().addAll(seats);
        serviceTripRepository.save(trip);
    }

    private ServiceResponse toResponse(ServiceTrip service) {
        ServiceResponse response = new ServiceResponse();
        response.setId(service.getId());
        response.setFirmName(service.getFirmName());
        response.setFromCity(service.getFromCity());
        response.setToCity(service.getToCity());
        response.setTravelDate(service.getTravelDate().format(DATE_FORMAT));
        response.setDepartureTime(service.getDepartureTime().format(TIME_FORMAT));
        response.setArrivalTime(service.getArrivalTime().format(TIME_FORMAT));
        response.setDurationMinutes(service.getDurationMinutes());
        response.setPrice(service.getPrice());
        response.setAvailableSeats(service.getAvailableSeatCount());
        response.setRating(service.getRating());
        response.getAmenities().addAll(service.getAmenities());
        return response;
    }
}

