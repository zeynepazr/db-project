package com.buyticket.dto.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ServiceSeatResponse {
    private UUID serviceId;
    private int seatPrice;
    private int totalSeats;
    private final List<Integer> takenSeats = new ArrayList<>();

    public UUID getServiceId() {
        return serviceId;
    }

    public void setServiceId(UUID serviceId) {
        this.serviceId = serviceId;
    }

    public int getSeatPrice() {
        return seatPrice;
    }

    public void setSeatPrice(int seatPrice) {
        this.seatPrice = seatPrice;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public List<Integer> getTakenSeats() {
        return takenSeats;
    }
}

