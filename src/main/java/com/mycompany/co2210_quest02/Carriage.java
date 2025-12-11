package com.mycompany.co2210_quest02;

import java.util.ArrayList;
import java.util.List;

public class Carriage {
    private String carriageId;
    private List<Seat> seats;

    public Carriage(String carriageId, int seatCount) {
        this.carriageId = carriageId;
        seats = new ArrayList<>();
        for (int i = 1; i <= seatCount; i++) {
            seats.add(new Seat(carriageId + "-" + i));
        }
    }

    public String getCarriageId() { return carriageId; }
    public List<Seat> getSeats() { return seats; }
}

