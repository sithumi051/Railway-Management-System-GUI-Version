package com.mycompany.co2210_quest02;

import java.util.List;

public class Booking {
    private String bookingId;
    private String trainId;
    private String customerName;
    private String customerId;
    private String contact;
    private List<String> seatIds; // list of seatId strings

    public Booking(String bookingId, String trainId, String customerName, String customerId, String contact, List<String> seatIds) {
        this.bookingId = bookingId;
        this.trainId = trainId;
        this.customerName = customerName;
        this.customerId = customerId;
        this.contact = contact;
        this.seatIds = seatIds;
    }

    public String getBookingId() { return bookingId; }
    public String getTrainId() { return trainId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerId() { return customerId; }
    public String getContact() { return contact; }
    public List<String> getSeatIds() { return seatIds; }
}
