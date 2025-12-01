package com.buyticket.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "service_trips")
public class ServiceTrip {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uniqueidentifier")
    private UUID id;

    private String firmName;
    private String fromCity;
    private String toCity;

    private LocalDate travelDate;
    private LocalTime departureTime;
    private LocalTime arrivalTime;

    private int durationMinutes;
    private int price;
    private double rating;
    private int totalSeats;

    @ElementCollection
    @CollectionTable(name = "service_trip_amenities", joinColumns = @JoinColumn(name = "service_trip_id"))
    @Column(name = "amenity")
    private List<String> amenities = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "service_trip_occupied_seats", joinColumns = @JoinColumn(name = "service_trip_id"))
    @Column(name = "seat_number")
    private Set<Integer> occupiedSeats = new HashSet<>();

    public ServiceTrip() {
    }

    public ServiceTrip(String firmName,
                       String fromCity,
                       String toCity,
                       LocalDate travelDate,
                       LocalTime departureTime,
                       LocalTime arrivalTime,
                       int durationMinutes,
                       int price,
                       double rating,
                       int totalSeats,
                       List<String> amenities) {
        this.firmName = firmName;
        this.fromCity = fromCity;
        this.toCity = toCity;
        this.travelDate = travelDate;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.durationMinutes = durationMinutes;
        this.price = price;
        this.rating = rating;
        this.totalSeats = totalSeats;
        if (amenities != null) {
            this.amenities.addAll(amenities);
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirmName() {
        return firmName;
    }

    public void setFirmName(String firmName) {
        this.firmName = firmName;
    }

    public String getFromCity() {
        return fromCity;
    }

    public void setFromCity(String fromCity) {
        this.fromCity = fromCity;
    }

    public String getToCity() {
        return toCity;
    }

    public void setToCity(String toCity) {
        this.toCity = toCity;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }

    public Set<Integer> getOccupiedSeats() {
        return occupiedSeats;
    }

    public void setOccupiedSeats(Set<Integer> occupiedSeats) {
        this.occupiedSeats = occupiedSeats;
    }

    public int getAvailableSeatCount() {
        return totalSeats - occupiedSeats.size();
    }
}

