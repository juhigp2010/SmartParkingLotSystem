package com.smartparking.strategy;

import com.smartparking.model.ParkingLot;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.Vehicle;
import java.util.Optional;

public interface SpotAssignmentStrategy {
    Optional<ParkingSpot> findSpot(ParkingLot parkingLot, Vehicle vehicle);
}
