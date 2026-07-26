package com.smartparking.strategy;

import com.smartparking.model.ParkingFloor;
import com.smartparking.model.ParkingLot;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingSpotType;
import com.smartparking.model.Vehicle;
import com.smartparking.model.VehicleType;

import java.util.List;
import java.util.Optional;

public class NearestSpotAssignmentStrategy implements SpotAssignmentStrategy {

    @Override
    public Optional<ParkingSpot> findSpot(ParkingLot parkingLot, Vehicle vehicle) {
        ParkingSpotType requiredType = getRequiredSpotType(vehicle.getType());

        for (ParkingFloor floor : parkingLot.getFloors()) {
            List<ParkingSpot> spots = floor.getSpotsByType(requiredType);
            for (ParkingSpot spot : spots) {
                if (spot.isFree()) {
                    return Optional.of(spot);
                }
            }
            
            // If it's a motorcycle, it can also fit in a compact or large spot
            if (vehicle.getType() == VehicleType.MOTORCYCLE) {
                 List<ParkingSpot> compactSpots = floor.getSpotsByType(ParkingSpotType.COMPACT);
                 for (ParkingSpot spot : compactSpots) {
                    if (spot.isFree()) return Optional.of(spot);
                 }
                 List<ParkingSpot> largeSpots = floor.getSpotsByType(ParkingSpotType.LARGE);
                 for (ParkingSpot spot : largeSpots) {
                    if (spot.isFree()) return Optional.of(spot);
                 }
            }
            // If it's a car, it can also fit in a large spot
            else if (vehicle.getType() == VehicleType.CAR) {
                List<ParkingSpot> largeSpots = floor.getSpotsByType(ParkingSpotType.LARGE);
                 for (ParkingSpot spot : largeSpots) {
                    if (spot.isFree()) return Optional.of(spot);
                 }
            }
        }
        return Optional.empty();
    }

    private ParkingSpotType getRequiredSpotType(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return ParkingSpotType.MOTORCYCLE;
            case CAR:
                return ParkingSpotType.COMPACT;
            case BUS:
                return ParkingSpotType.LARGE;
            default:
                throw new IllegalArgumentException("Unknown vehicle type");
        }
    }
}
