package com.buyticket.service;

import com.buyticket.dto.booking.BookingRequest;
import com.buyticket.dto.booking.BookingResponse;
import com.buyticket.dto.booking.TicketResponse;
import com.buyticket.exception.BadRequestException;
import com.buyticket.model.Booking;
import com.buyticket.model.BookingStatus;
import com.buyticket.model.ServiceTrip;
import com.buyticket.model.User;
import com.buyticket.repository.BookingRepository;
import com.buyticket.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final ServiceTripService serviceTripService;
    private final CouponService couponService;

    public BookingService(BookingRepository bookingRepository,
                          UserRepository userRepository,
                          AuthService authService,
                          ServiceTripService serviceTripService,
                          CouponService couponService) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.serviceTripService = serviceTripService;
        this.couponService = couponService;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        User user = authService.requireUser(request.getUserId());
        ServiceTrip trip = serviceTripService.requireService(request.getServiceId());

        if (request.getSeats().size() > 5) {
            throw new BadRequestException("You can select up to 5 seats for a single booking.");
        }

        boolean hasDuplicates = request.getSeats().size() != request.getSeats().stream().distinct().count();
        if (hasDuplicates) {
            throw new BadRequestException("Duplicate seats detected. Please pick unique seat numbers.");
        }

        serviceTripService.ensureSeatsAvailable(trip, request.getSeats());

        int discountRate = couponService.resolveDiscountRate(request.getCouponCode());
        double subtotal = trip.getPrice() * request.getSeats().size();
        double totalPrice = subtotal * (1 - discountRate / 100.0);

        if (user.getCredit() < totalPrice) {
            throw new BadRequestException("Insufficient credit. Please top up your balance.");
        }

        user.setCredit(user.getCredit() - totalPrice);
        userRepository.save(user);
        serviceTripService.occupySeats(trip, request.getSeats());

        Booking booking = new Booking(
                user,
                trip,
                request.getSeats(),
                totalPrice,
                BookingStatus.UPCOMING,
                java.time.LocalDateTime.now(),
                request.getCouponCode()
        );

        bookingRepository.save(booking);

        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setServiceId(trip.getId());
        response.setSeats(booking.getSeatNumbers());
        response.setTotalPrice(booking.getTotalPrice());
        response.setRemainingCredit(user.getCredit());
        response.setStatus(booking.getStatus().name());
        return response;
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> listTickets(UUID userId) {
        authService.requireUser(userId);
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toTicketResponse)
                .toList();
    }

    private TicketResponse toTicketResponse(Booking booking) {
        ServiceTrip trip = booking.getServiceTrip();
        TicketResponse response = new TicketResponse();
        response.setBookingId(booking.getId());
        response.setServiceId(trip.getId());
        response.setFirmName(trip.getFirmName());
        response.setFromCity(trip.getFromCity());
        response.setToCity(trip.getToCity());
        response.setTravelDate(trip.getTravelDate().format(DATE_FORMAT));
        response.setDepartureTime(trip.getDepartureTime().format(TIME_FORMAT));
        response.setArrivalTime(trip.getArrivalTime().format(TIME_FORMAT));
        response.setDuration(formatDuration(trip.getDurationMinutes()));
        response.setSeats(booking.getSeatNumbers());
        response.setTotalPrice(booking.getTotalPrice());
        response.setStatus(booking.getStatus().name());
        return response;
    }

    private String formatDuration(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        return String.format("%d hours %d min", hours, mins);
    }
}

