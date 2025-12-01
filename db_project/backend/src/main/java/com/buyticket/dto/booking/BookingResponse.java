package com.buyticket.dto.booking;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingResponse {
    private UUID bookingId;
    private UUID serviceId;
    private List<Integer> seats = new ArrayList<>();
    private double totalPrice;
    private double remainingCredit;
    private String status;

    public UUID getBookingId() {
        return bookingId;
    }

    public void setBookingId(UUID bookingId) {
        this.bookingId = bookingId;
    }

    public UUID getServiceId() {
        return serviceId;
    }

    public void setServiceId(UUID serviceId) {
        this.serviceId = serviceId;
    }

    public List<Integer> getSeats() {
        return seats;
    }

    public void setSeats(List<Integer> seats) {
        this.seats = seats;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getRemainingCredit() {
        return remainingCredit;
    }

    public void setRemainingCredit(double remainingCredit) {
        this.remainingCredit = remainingCredit;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

