package com.parkinglot.model;

import java.util.ArrayList;
import java.util.List;

public class ParkingLot {

    private final List<ParkingFloor> floors;

    public ParkingLot() {
        this.floors = new ArrayList<>();
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    public int getTotalSpotCount() {
        int total = 0;
        for (ParkingFloor floor : floors) {
            total += floor.getSpots().size();
        }
        return total;
    }
}
