package com.smartparking.strategy;

import com.smartparking.model.ParkingTicket;
import com.smartparking.model.VehicleType;
import java.time.Duration;

public class HourlyPricingStrategy implements PricingStrategy {
    private static final double MOTORCYCLE_RATE = 10.0;
    private static final double CAR_RATE = 20.0;
    private static final double BUS_RATE = 50.0;

    @Override
    public double calculateFee(ParkingTicket ticket) {
        long hours = Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toHours();
        // If a vehicle stayed less than an hour, we still charge for 1 hour.
        // If it stayed 1.5 hours, we charge for 2 hours.
        long billableHours = Math.max(1, (long) Math.ceil(Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toMinutes() / 60.0));

        VehicleType type = ticket.getVehicle().getType();
        switch (type) {
            case MOTORCYCLE:
                return billableHours * MOTORCYCLE_RATE;
            case CAR:
                return billableHours * CAR_RATE;
            case BUS:
                return billableHours * BUS_RATE;
            default:
                throw new IllegalArgumentException("Unknown vehicle type");
        }
    }
}
