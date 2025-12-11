package com.mycompany.co2210_quest02;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;


public class BookingManager {
    private static final String BOOKING_FILE = "bookings.csv";
    private final Map<String, Booking> bookings = new LinkedHashMap<>();

    public BookingManager() {
        try {
            if (Files.notExists(Paths.get(BOOKING_FILE))) {
                Files.createFile(Paths.get(BOOKING_FILE));
            }
            load();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void load() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(BOOKING_FILE));
        bookings.clear();
        for (String ln : lines) {
            if (ln.trim().isEmpty()) continue;
            // split into 6 parts at most (customer name may contain spaces)
            String[] p = ln.split(",", 6);
            if (p.length < 6) continue;
            String bid = p[0];
            String trainId = p[1];
            String cname = p[2];
            String cid = p[3];
            String contact = p[4];
            List<String> seats = Arrays.stream(p[5].split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            bookings.put(bid, new Booking(bid, trainId, cname, cid, contact, seats));
        }
    }

    // create booking - ensures unique id
    public synchronized Booking createBooking(String trainId, String customerName, String customerId, String contact, List<String> seatIds) throws IOException {
        String bid;
        do {
            bid = "B" + (1000 + new Random().nextInt(9000));
        } while (bookings.containsKey(bid));
        Booking b = new Booking(bid, trainId, customerName, customerId, contact, new ArrayList<>(seatIds));
        bookings.put(bid, b);
        persist();
        return b;
    }

    public synchronized void deleteBooking(String bookingId) throws IOException {
        if (bookings.remove(bookingId) != null) {
            persist();
        }
    }

    public synchronized boolean updateBooking(String bookingId, String newName, String newContact, List<String> newSeats) throws IOException {
        Booking old = bookings.get(bookingId);
        if (old == null) return false;

        Booking updated = new Booking(
                old.getBookingId(),
                old.getTrainId(),
                newName,
                old.getCustomerId(),
                newContact,
                new ArrayList<>(newSeats)
        );

        bookings.put(bookingId, updated);
        persist();
        return true;
    }

    public synchronized void persist() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings.values()) {
            String seats = String.join(";", b.getSeatIds());
            // replace commas in name so CSV stays well-formed
            String safeName = b.getCustomerName().replace(",", " ");
            String ln = String.join(",", b.getBookingId(), b.getTrainId(), safeName, b.getCustomerId(), b.getContact(), seats);
            lines.add(ln);
        }
        Files.write(Paths.get(BOOKING_FILE), lines);
    }

    // Return a single booking (first match) for customerId — keep for compatibility
    public Booking findByCustomerId(String customerId) {
        for (Booking b : bookings.values()) {
            if (b.getCustomerId().equalsIgnoreCase(customerId)) return b;
        }
        return null;
    }

    public Booking findByBookingId(String bookingId) {
        if (bookingId == null) return null;
        return bookings.get(bookingId.trim());
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings.values());
    }

    // check whether seat is booked on given train
    public boolean isSeatBooked(String trainId, String seatId) {
        for (Booking b : bookings.values()) {
            if (b.getTrainId().equals(trainId) && b.getSeatIds().contains(seatId)) {
                return true;
            }
        }
        return false;
    }
}

