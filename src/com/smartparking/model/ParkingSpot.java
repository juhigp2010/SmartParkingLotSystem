package com.smartparking.model;

public class ParkingSpot {
    private final String id;
    private final ParkingSpotType type;
    private boolean isFree;
    private Vehicle vehicle;

    public ParkingSpot(String id, ParkingSpotType type) {
        this.id = id;
        this.type = type;
        this.isFree = true;
    }

    public String getId() {
        return id;
    }

    public ParkingSpotType getType() {
        return type;
    }

    public boolean isFree() {
        return isFree;
    }

    public void assignVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
        this.isFree = false;
    }

    public void removeVehicle() {
        this.vehicle = null;
        this.isFree = true;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}
