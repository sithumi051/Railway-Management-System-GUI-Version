package com.mycompany.co2210_quest02;

public class Seat {
    private String seatId;
    private boolean booked;

    public Seat(String seatId) {
        this.seatId = seatId;
        this.booked = false;
    }

    public String getSeatId() { return seatId; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean b) { booked = b; }
}

