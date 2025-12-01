package com.buyticket.repository;

import com.buyticket.model.ServiceTrip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ServiceTripRepository extends JpaRepository<ServiceTrip, UUID> {
    List<ServiceTrip> findByFromCityIgnoreCaseAndToCityIgnoreCaseAndTravelDate(String from, String to, LocalDate date);
}

