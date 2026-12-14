package com.parkinglot.model;

import com.parkinglot.enums.SpotType;

public class ParkingSpot {

    private final String spotId;
    private final int floorNumber;
    private final SpotType spotType;
    private boolean occupied;

    public ParkingSpot(String spotId, int floorNumber, SpotType spotType) {
        this.spotId = spotId;
        this.floorNumber = floorNumber;
        this.spotType = spotType;
        this.occupied = false;
    }

    public String getSpotId() {
        return spotId;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public boolean isCompatibleWith(SpotType requiredType) {
        return this.spotType == requiredType;
    }

    public void occupy() {
        this.occupied = true;
    }

    public void release() {
        this.occupied = false;
    }

    @Override
    public String toString() {
        return spotId + " (" + spotType + (occupied ? ", OCCUPIED" : ", FREE") + ")";
    }
}
