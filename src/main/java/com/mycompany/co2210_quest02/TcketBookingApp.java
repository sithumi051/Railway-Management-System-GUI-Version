package com.mycompany.co2210_quest02;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TcketBookingApp {
    private JFrame frame;
    private JComboBox<String> routeCombo;
    private JComboBox<Train> trainCombo;
    private JPanel seatMapPanel;
    private TimeTableManager timetableManager;
    private BookingManager bookingManager;
    private Map<String, JToggleButton> seatButtons = new HashMap<>();
    private List<String> selectedSeats = new ArrayList<>();
    private static final int MAX_SEATS_PER_BOOKING = 4;

    public TcketBookingApp() {
        timetableManager = new TimeTableManager();
        bookingManager = new BookingManager();
        buildGui();
    }

    private void buildGui() {
        frame = new JFrame("Train Ticket Booking - CO2210 Quest 02");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(950, 650);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(new Color(245, 245, 250));

        // --- TOP PANEL ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBackground(new Color(60, 120, 215));
        top.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel routeLabel = new JLabel("Route:");
        routeLabel.setForeground(Color.WHITE);
        routeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(routeLabel);

        routeCombo = new JComboBox<>();
        routeCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        for (String r : timetableManager.getRoutes()) routeCombo.addItem(r);
        top.add(routeCombo);

        JLabel trainLabel = new JLabel("Train:");
        trainLabel.setForeground(Color.WHITE);
        trainLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        top.add(trainLabel);

        trainCombo = new JComboBox<>();
        trainCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        updateTrainCombo();
        top.add(trainCombo);

        top.add(createStyledButton("Make Booking", e -> openBookingForm(), new Color(34, 139, 34)));
        top.add(createStyledButton("Modify Booking", e -> openModifyDialog(), new Color(255, 140, 0)));
        top.add(createStyledButton("Cancel Booking", e -> openCancelDialog(), new Color(178, 34, 34)));
        top.add(createStyledButton("View All Bookings", e -> showAllBookings(), new Color(70, 130, 180)));

        routeCombo.addActionListener(e -> updateTrainCombo());
        trainCombo.addActionListener(e -> {
            Train t = (Train) trainCombo.getSelectedItem();
            renderSeatMap(t);
        });

        // --- SEAT MAP PANEL ---
        seatMapPanel = new JPanel();
        seatMapPanel.setLayout(new BoxLayout(seatMapPanel, BoxLayout.Y_AXIS));
        seatMapPanel.setBackground(new Color(245, 245, 250));
        JScrollPane centerScroll = new JScrollPane(seatMapPanel);
        centerScroll.setBorder(BorderFactory.createTitledBorder("Seat Map"));
        centerScroll.getViewport().setBackground(new Color(245, 245, 250));

        frame.add(top, BorderLayout.NORTH);
        frame.add(centerScroll, BorderLayout.CENTER);

        // Initial render
        if (trainCombo.getItemCount() > 0) {
            Train t = (Train) trainCombo.getItemAt(0);
            renderSeatMap(t);
        }

        frame.setVisible(true);
    }

    // -------------------- UTILITY METHODS --------------------
    private JButton createStyledButton(String text, ActionListener action, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        btn.addActionListener(action);

        // hover effect
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bgColor.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bgColor); }
        });
        return btn;
    }

    private JLabel createLegendLabel(String text, Color color) {
        JLabel lbl = new JLabel(" " + text + " ");
        lbl.setOpaque(true);
        lbl.setBackground(color);
        lbl.setForeground(Color.BLACK);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        return lbl;
    }

    private void updateTrainCombo() {
        trainCombo.removeAllItems();
        String route = (String) routeCombo.getSelectedItem();
        if (route == null) return;
        for (Train t : timetableManager.getTrainsByRoute(route)) trainCombo.addItem(t);
    }

    private void renderSeatMap(Train t) {
        seatMapPanel.removeAll();
        seatButtons.clear();
        selectedSeats.clear();

        if (t == null) {
            seatMapPanel.revalidate();
            seatMapPanel.repaint();
            return;
        }

        Set<String> bookedSeatIds = new HashSet<>();
        for (Booking b : bookingManager.getAllBookings()) {
            if (b.getTrainId().equals(t.getTrainId())) bookedSeatIds.addAll(b.getSeatIds());
        }

        // Legend panel
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        legend.setBackground(new Color(245, 245, 250));
        legend.add(createLegendLabel("Available", Color.GREEN));
        legend.add(createLegendLabel("Booked", Color.RED));
        legend.add(createLegendLabel("Selected", Color.YELLOW));
        seatMapPanel.add(legend);

        for (Carriage c : t.getCarriages()) {
            JPanel carPanel = new JPanel(new BorderLayout());
            carPanel.setBorder(BorderFactory.createTitledBorder("Carriage " + c.getCarriageId()));
            carPanel.setBackground(new Color(245, 245, 250));
            JPanel seatsPanel = new JPanel(new GridLayout(0, 8, 6, 6));
            seatsPanel.setBackground(new Color(245, 245, 250));

            for (Seat s : c.getSeats()) {
                JToggleButton btn = new JToggleButton(s.getSeatId());
                btn.setFont(new Font("SansSerif", Font.BOLD, 12));
                btn.setOpaque(true);
                btn.setBorderPainted(false);

                if (bookedSeatIds.contains(s.getSeatId())) {
                    btn.setEnabled(false);
                    btn.setBackground(Color.RED);
                    btn.setToolTipText("Booked");
                } else {
                    btn.setBackground(Color.GREEN);
                    btn.setToolTipText("Available");
                }

                btn.addActionListener(evt -> {
                    JToggleButton tb = (JToggleButton) evt.getSource();
                    if (tb.isSelected()) {
                        if (selectedSeats.size() >= MAX_SEATS_PER_BOOKING) {
                            tb.setSelected(false);
                            JOptionPane.showMessageDialog(frame, "Maximum " + MAX_SEATS_PER_BOOKING + " seats per booking.");
                        } else {
                            selectedSeats.add(tb.getText());
                            tb.setBackground(Color.YELLOW);
                        }
                    } else {
                        selectedSeats.remove(tb.getText());
                        tb.setBackground(Color.GREEN);
                    }
                });

                seatButtons.put(s.getSeatId(), btn);
                seatsPanel.add(btn);
            }
            carPanel.add(seatsPanel, BorderLayout.CENTER);
            seatMapPanel.add(carPanel);
        }

        seatMapPanel.revalidate();
        seatMapPanel.repaint();
    }

    // -------------------- FEATURE METHODS --------------------
    private void openBookingForm() {Train t = (Train) trainCombo.getSelectedItem();
        if (t == null) {
            JOptionPane.showMessageDialog(frame, "Select a train first.");
            return;
        }

        selectedSeats.clear();
        renderSeatMap(t);

        JDialog dialog = new JDialog(frame, "Make Booking", true);
        dialog.setSize(500, 500);
        dialog.setLayout(new BorderLayout());

        // Customer info panel
        JPanel info = new JPanel(new GridLayout(0, 2, 4, 4));
        JTextField nameField = new JTextField();
        JTextField idField = new JTextField();
        JTextField contactField = new JTextField();
        info.add(new JLabel("Customer Name:")); info.add(nameField);
        info.add(new JLabel("Customer ID:")); info.add(idField);
        info.add(new JLabel("Contact No:")); info.add(contactField);

        // Add seat map inside dialog
        JScrollPane seatScroll = new JScrollPane(seatMapPanel);
        seatScroll.setPreferredSize(new Dimension(450, 250));

        JLabel selectedLabel = new JLabel("Selected seats: " + selectedSeats.size());
        Timer seatTimer = new Timer(200, e -> selectedLabel.setText(
                "Selected seats: " + selectedSeats.size() + " -> " + String.join(", ", selectedSeats)
        ));
        seatTimer.start();

        JPanel bottom = new JPanel(new FlowLayout());
        JButton confirmBtn = new JButton("Confirm Booking");
        JButton cancelBtn = new JButton("Cancel");

        confirmBtn.addActionListener(e -> {
            String cname = nameField.getText().trim();
            String cid = idField.getText().trim();
            String contact = contactField.getText().trim();
            if (cname.isEmpty() || cid.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill all customer details.");
                return;
            }
            if (selectedSeats.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please select at least one seat.");
                return;
            }
            // double-check seats are still available
            for (String sId : selectedSeats) {
                if (bookingManager.isSeatBooked(t.getTrainId(), sId)) {
                    JOptionPane.showMessageDialog(dialog, "Seat " + sId + " was just booked by someone else. Please reselect.");
                    renderSeatMap(t);
                    return;
                }
            }
            try {
                Booking b = bookingManager.createBooking(t.getTrainId(), cname, cid, contact, new ArrayList<>(selectedSeats));
                JOptionPane.showMessageDialog(dialog, "Booking saved. Booking ID: " + b.getBookingId());
                dialog.dispose();
                renderSeatMap(t); // Refresh seat map
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error saving booking: " + ex.getMessage());
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        bottom.add(confirmBtn);
        bottom.add(cancelBtn);

        dialog.add(info, BorderLayout.NORTH);
        dialog.add(seatScroll, BorderLayout.CENTER);
        dialog.add(selectedLabel, BorderLayout.SOUTH);
        dialog.add(bottom, BorderLayout.PAGE_END);

        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);

        seatTimer.stop();
    }

    // Render seat map but keep current booking seats selectable (for modify)
    private void renderSeatMapForModify(Train t, Booking oldBooking) {
        seatMapPanel.removeAll();
        seatButtons.clear();
        selectedSeats.clear();
        selectedSeats.addAll(oldBooking.getSeatIds());

        Set<String> booked = new HashSet<>();
        for (Booking b : bookingManager.getAllBookings()) {
            if (!b.getBookingId().equals(oldBooking.getBookingId())) {
                booked.addAll(b.getSeatIds());
            }
        }

        for (Carriage c : t.getCarriages()) {
            JPanel car = new JPanel(new BorderLayout());
            car.setBorder(BorderFactory.createTitledBorder("Carriage " + c.getCarriageId()));
            JPanel seatsPanel = new JPanel(new GridLayout(0, 8, 6, 6));

            for (Seat s : c.getSeats()) {
                JToggleButton btn = new JToggleButton(s.getSeatId());

                if (oldBooking.getSeatIds().contains(s.getSeatId())) {
                    btn.setSelected(true);
                    btn.setBackground(Color.YELLOW);
                } else if (booked.contains(s.getSeatId())) {
                    btn.setEnabled(false);
                    btn.setBackground(Color.RED);
                } else {
                    btn.setBackground(Color.GREEN);
                }

                btn.addActionListener(e -> {
                    if (btn.isSelected()) {
                        if (!selectedSeats.contains(btn.getText())) {
                            if (selectedSeats.size() >= MAX_SEATS_PER_BOOKING) {
                                btn.setSelected(false);
                                JOptionPane.showMessageDialog(frame, "Maximum " + MAX_SEATS_PER_BOOKING + " seats per booking.");
                                return;
                            }
                            selectedSeats.add(btn.getText());
                            btn.setBackground(Color.YELLOW);
                        }
                    } else {
                        selectedSeats.remove(btn.getText());
                        btn.setBackground(Color.GREEN);
                    }
                });

                seatsPanel.add(btn);
            }

            car.add(seatsPanel);
            seatMapPanel.add(car);
        }

        seatMapPanel.revalidate();
        seatMapPanel.repaint();
}
    private void openModifyDialog() {String bookingId = JOptionPane.showInputDialog(frame, "Enter Booking ID:");
        if (bookingId == null || bookingId.trim().isEmpty()) return;

        Booking b = bookingManager.findByBookingId(bookingId.trim());
        if (b == null) {
            JOptionPane.showMessageDialog(frame, "Booking not found!");
            return;
        }

        Train t = timetableManager.getTrainById(b.getTrainId());
        if (t == null) {
            JOptionPane.showMessageDialog(frame, "Train not found.");
            return;
        }

        renderSeatMapForModify(t, b);

        JDialog dialog = new JDialog(frame, "Modify Booking", true);
        dialog.setSize(500, 500);
        dialog.setLayout(new BorderLayout());

        JTextField nameField = new JTextField(b.getCustomerName());
        JTextField contactField = new JTextField(b.getContact());

        JPanel info = new JPanel(new GridLayout(0, 2));
        info.add(new JLabel("Customer Name:"));
        info.add(nameField);
        info.add(new JLabel("Contact No:"));
        info.add(contactField);

        JScrollPane seatPane = new JScrollPane(seatMapPanel);

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.addActionListener(e -> {
            try {
                // double-check seats not taken by others (except the ones the booking already had)
                for (String sId : selectedSeats) {
                    boolean wasInOld = b.getSeatIds().contains(sId);
                    if (!wasInOld && bookingManager.isSeatBooked(b.getTrainId(), sId)) {
                        JOptionPane.showMessageDialog(dialog, "Seat " + sId + " is no longer available.");
                        return;
                    }
                }

                boolean ok = bookingManager.updateBooking(
                        b.getBookingId(),
                        nameField.getText(),
                        contactField.getText(),
                        new ArrayList<>(selectedSeats)
                );
                if (ok) {
                    JOptionPane.showMessageDialog(dialog, "Booking Updated!");
                    dialog.dispose();
                    renderSeatMap(t);
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update booking.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error updating: " + ex.getMessage());
            }
        });

        dialog.add(info, BorderLayout.NORTH);
        dialog.add(seatPane, BorderLayout.CENTER);
        dialog.add(saveBtn, BorderLayout.SOUTH);

        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
}
    private void openCancelDialog() {String bookingId = JOptionPane.showInputDialog(frame, "Enter Booking ID:");
        if (bookingId == null || bookingId.trim().isEmpty()) return;

        Booking b = bookingManager.findByBookingId(bookingId.trim());
        if (b == null) {
            JOptionPane.showMessageDialog(frame, "Booking not found!");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(frame,
                "Cancel booking " + bookingId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                bookingManager.deleteBooking(bookingId.trim());
                JOptionPane.showMessageDialog(frame, "Booking cancelled.");
                // refresh current train seatmap
                Train t = (Train) trainCombo.getSelectedItem();
                if (t != null) renderSeatMap(t);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        }
}
    private void showAllBookings() {List<Booking> all = bookingManager.getAllBookings();
        String[] cols = {"Booking ID", "Train ID", "Customer", "Customer ID", "Contact", "Seats"};
        Object[][] rows = new Object[all.size()][cols.length];
        for (int i = 0; i < all.size(); i++) {
            Booking b = all.get(i);
            rows[i][0] = b.getBookingId();
            rows[i][1] = b.getTrainId();
            rows[i][2] = b.getCustomerName();
            rows[i][3] = b.getCustomerId();
            rows[i][4] = b.getContact();
            rows[i][5] = String.join(";", b.getSeatIds());
        }
        JTable table = new JTable(rows, cols);
        JScrollPane sp = new JScrollPane(table);
        sp.setPreferredSize(new Dimension(700, 400));
        JOptionPane.showMessageDialog(frame, sp, "All Bookings", JOptionPane.PLAIN_MESSAGE);
 }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TcketBookingApp::new);
    }
}


