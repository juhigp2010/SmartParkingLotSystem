package com.smartparking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ParkingFloor {
    private final String floorId;
    private final Map<ParkingSpotType, List<ParkingSpot>> parkingSpots;

    public ParkingFloor(String floorId) {
        this.floorId = floorId;
        this.parkingSpots = new ConcurrentHashMap<>();
        for (ParkingSpotType type : ParkingSpotType.values()) {
            parkingSpots.put(type, new ArrayList<>());
        }
    }

    public String getFloorId() {
        return floorId;
    }

    public void addParkingSpot(ParkingSpot spot) {
        parkingSpots.get(spot.getType()).add(spot);
    }

    public List<ParkingSpot> getSpotsByType(ParkingSpotType type) {
        return parkingSpots.get(type);
    }
}
