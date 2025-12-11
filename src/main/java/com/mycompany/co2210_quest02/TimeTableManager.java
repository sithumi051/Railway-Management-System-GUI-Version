package com.mycompany.co2210_quest02;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class TimeTableManager {
    private Map<String, Train> trains = new LinkedHashMap<>();
    private static final String TIMETABLE_FILE = "timetables.csv";

    public TimeTableManager() {
        try {
            if (Files.notExists(Paths.get(TIMETABLE_FILE))) {
                createSampleTimetable();
            }
            loadFromFile();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void createSampleTimetable() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("TCK001,Colombo-Kandy Express,Colombo-Kandy,C1:4|C2:6");
        lines.add("TCG002,Colombo-Galle Express,Colombo-Galle,C1:6|C2:6|C3:4");
        lines.add("TCKS03,Colombo-Kankasanthure Express,Colombo-Kankasanthure,C1:8|C2:8");
        Files.write(Paths.get(TIMETABLE_FILE), lines);
    }

    private void loadFromFile() throws IOException {
        List<String> lines = Files.readAllLines(Paths.get(TIMETABLE_FILE));
        for (String ln : lines) {
            if (ln.trim().isEmpty()) continue;

            String[] parts = ln.split(",", 4);
            if (parts.length < 4) continue;

            String id = parts[0].trim();
            String name = parts[1].trim();
            String route = parts[2].trim();
            String spec = parts[3].trim();

            Train t = new Train(id, name, route);
            String[] carriageSpecs = spec.split("\\|");

            for (String cs : carriageSpecs) {
                String[] a = cs.split(":");
                String cid = a[0];
                int seats = Integer.parseInt(a[1]);
                t.addCarriage(new Carriage(cid, seats));
            }

            trains.put(id, t);
        }
    }

    public Collection<Train> getAllTrains() {
        return trains.values();
    }

    public Train findTrainById(String id) {
        return trains.get(id);
    }

    public List<Train> getTrainsByRoute(String route) {
        List<Train> res = new ArrayList<>();
        for (Train t : trains.values()) {
            if (t.getRoute().equalsIgnoreCase(route)) {
                res.add(t);
            }
        }
        return res;
    }

    public Set<String> getRoutes() {
        Set<String> s = new LinkedHashSet<>();
        for (Train t : trains.values()) s.add(t.getRoute());
        return s;
    }

    // ✔ FIXED version
    public Train getTrainById(String trainId) {
        for (Train t : trains.values()) {
            if (t.getTrainId().equalsIgnoreCase(trainId)) {
                return t;
            }
        }
        return null;
    }
}

