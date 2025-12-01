package com.buyticket.config;

import com.buyticket.model.Booking;
import com.buyticket.model.BookingStatus;
import com.buyticket.model.Coupon;
import com.buyticket.model.ServiceTrip;
import com.buyticket.model.User;
import com.buyticket.model.UserRole;
import com.buyticket.repository.BookingRepository;
import com.buyticket.repository.CouponRepository;
import com.buyticket.repository.ServiceTripRepository;
import com.buyticket.repository.UserRepository;
import com.buyticket.service.PasswordService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ServiceTripRepository serviceTripRepository;
    private final BookingRepository bookingRepository;
    private final CouponRepository couponRepository;
    private final PasswordService passwordService;
    private final Random random = new Random();

    public DataInitializer(UserRepository userRepository,
                           ServiceTripRepository serviceTripRepository,
                           BookingRepository bookingRepository,
                           CouponRepository couponRepository,
                           PasswordService passwordService) {
        this.userRepository = userRepository;
        this.serviceTripRepository = serviceTripRepository;
        this.bookingRepository = bookingRepository;
        this.couponRepository = couponRepository;
        this.passwordService = passwordService;
    }

    @Override
    public void run(String... args) {
        if (serviceTripRepository.count() > 0) {
            return;
        }

        seedCoupons();
        List<User> users = seedUsers();
        List<ServiceTrip> trips = seedServiceTrips();
        seedBookings(users, trips);
    }

    private void seedCoupons() {
        couponRepository.saveAll(List.of(
                new Coupon("DISCOUNT10", 10, true),
                new Coupon("DISCOUNT20", 20, true),
                new Coupon("SUMMER25", 15, true),
                new Coupon("WELCOME15", 15, true),
                new Coupon("SPRING30", 30, false)
        ));
    }

    private List<User> seedUsers() {
        List<User> users = new ArrayList<>();
        users.add(new User(
                "Ahmet",
                "Yılmaz",
                "ahmet.yilmaz@email.com",
                "+90 555 123 4567",
                "12345678901",
                passwordService.hash("123456"),
                1500,
                UserRole.CUSTOMER
        ));
        users.add(new User(
                "Ayşe",
                "Kaya",
                "ayse.kaya@email.com",
                "+90 555 987 6543",
                "23456789012",
                passwordService.hash("123456"),
                1850,
                UserRole.CUSTOMER
        ));
        users.add(new User(
                "Mehmet",
                "Demir",
                "mehmet.demir@email.com",
                "+90 533 111 2233",
                "34567890123",
                passwordService.hash("123456"),
                920,
                UserRole.CUSTOMER
        ));
        return userRepository.saveAll(users);
    }

    private List<ServiceTrip> seedServiceTrips() {
        List<ServiceTrip> trips = new ArrayList<>();
        LocalDate baseDate = LocalDate.now().plusDays(1);

        trips.addAll(createTripsForRoute("Metro Tourism", "istanbul", "ankara", baseDate));
        trips.addAll(createTripsForRoute("Pamukkale Tourism", "istanbul", "izmir", baseDate));
        trips.addAll(createTripsForRoute("Kamil Koç", "ankara", "izmir", baseDate.plusDays(1)));
        trips.addAll(createTripsForRoute("Ali Osman Ulusoy", "izmir", "antalya", baseDate.plusDays(2)));

        return serviceTripRepository.saveAll(trips);
    }

    private List<ServiceTrip> createTripsForRoute(String firm, String from, String to, LocalDate startDate) {
        List<ServiceTrip> trips = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            LocalDate date = startDate.plusDays(i);
            trips.add(new ServiceTrip(
                    firm,
                    from,
                    to,
                    date,
                    LocalTime.of(8 + (i * 3), 0),
                    LocalTime.of(13 + (i * 3), 30),
                    330 + (i * 15),
                    300 + (i * 25),
                    4.3 + (i * 0.1),
                    24,
                    pickAmenities()
            ));
        }
        return trips;
    }

    private List<String> pickAmenities() {
        List<String> all = List.of("Wi-Fi", "Refreshments", "Power outlet", "TV", "Entertainment");
        List<String> result = new ArrayList<>();
        all.forEach(item -> {
            if (random.nextBoolean()) {
                result.add(item);
            }
        });
        if (result.isEmpty()) {
            result.add("Wi-Fi");
        }
        return result;
    }

    private void seedBookings(List<User> users, List<ServiceTrip> trips) {
        List<Booking> bookings = new ArrayList<>();
        for (ServiceTrip trip : trips) {
            int bookingCount = 1 + random.nextInt(3);
            for (int i = 0; i < bookingCount; i++) {
                User user = users.get(random.nextInt(users.size()));
                List<Integer> seats = pickSeats(trip, 1 + random.nextInt(3));
                double totalPrice = trip.getPrice() * seats.size();
                user.setCredit(Math.max(0, user.getCredit() - totalPrice));

                Booking booking = new Booking(
                        user,
                        trip,
                        seats,
                        totalPrice,
                        BookingStatus.UPCOMING,
                        LocalDateTime.now().minusDays(random.nextInt(5)),
                        random.nextBoolean() ? "DISCOUNT10" : null
                );

                bookings.add(booking);
                trip.getOccupiedSeats().addAll(seats);
            }
        }
        bookingRepository.saveAll(bookings);
        serviceTripRepository.saveAll(trips);
        userRepository.saveAll(users);
    }

    private List<Integer> pickSeats(ServiceTrip trip, int count) {
        Set<Integer> seats = new HashSet<>();
        while (seats.size() < count) {
            int candidate = 1 + random.nextInt(trip.getTotalSeats());
            if (!trip.getOccupiedSeats().contains(candidate)) {
                seats.add(candidate);
            }
        }
        return new ArrayList<>(seats);
    }
}

