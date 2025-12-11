package com.mycompany.co2210_quest02;

import java.util.ArrayList;
import java.util.List;

public class Train {
    private String trainId;
    private String route;
    private String name;
    private List<Carriage> carriages;

    public Train(String trainId, String name, String route) {
        this.trainId = trainId;
        this.route = route;
        this.name = name;
        this.carriages = new ArrayList<>();
    }

    public String getTrainId() { return trainId; }
    public String getRoute() { return route; }
    public String getName() { return name; }
    public List<Carriage> getCarriages() { return carriages; }

    public void addCarriage(Carriage c) { carriages.add(c); }

    @Override
    public String toString() {
        return name + " (" + trainId + ")";
    }

    Iterable<String> getSeats() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

