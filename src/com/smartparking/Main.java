package com.smartparking;

import com.smartparking.model.*;
import com.smartparking.service.ParkingLotService;
import com.smartparking.strategy.HourlyPricingStrategy;
import com.smartparking.strategy.NearestSpotAssignmentStrategy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        // Initialize Parking Lot
        ParkingLot parkingLot = new ParkingLot("SmartCity Parking");

        // Add Floors and Spots
        for (int i = 1; i <= 2; i++) {
            ParkingFloor floor = new ParkingFloor("Floor-" + i);
            floor.addParkingSpot(new ParkingSpot(floor.getFloorId() + "-M1", ParkingSpotType.MOTORCYCLE));
            floor.addParkingSpot(new ParkingSpot(floor.getFloorId() + "-C1", ParkingSpotType.COMPACT));
            floor.addParkingSpot(new ParkingSpot(floor.getFloorId() + "-C2", ParkingSpotType.COMPACT));
            floor.addParkingSpot(new ParkingSpot(floor.getFloorId() + "-L1", ParkingSpotType.LARGE));
            parkingLot.addFloor(floor);
        }

        // Initialize Service
        ParkingLotService service = new ParkingLotService(
                parkingLot,
                new NearestSpotAssignmentStrategy(),
                new HourlyPricingStrategy()
        );

        // Test Concurrent Check-in
        ExecutorService executor = Executors.newFixedThreadPool(5);
        
        Vehicle[] vehicles = {
            new Motorcycle("M-1234"),
            new Car("C-5678"),
            new Bus("B-9012"),
            new Car("C-1111"),
            new Motorcycle("M-2222"),
            new Bus("B-3333"), // This might fail as we only have 2 large spots and 1 is taken by B-9012. Wait, actually M-1234 takes M1, M-2222 takes M1 on floor 2.
                               // C-5678 takes C1, C-1111 takes C2.
        };

        for (Vehicle v : vehicles) {
            executor.submit(() -> {
                ParkingTicket ticket = service.checkIn(v);
                
                if (ticket != null) {
                    try {
                        // Simulate parking duration (sleep for some time)
                        // Note: For real tests, you could manipulate ticket.setExitTime or sleep.
                        // Since fees are by hour, and we sleep for just milliseconds, 
                        // the HourlyPricingStrategy has Math.max(1, ceil(...)) so it will charge 1 hour.
                        Thread.sleep((long) (Math.random() * 2000));
                        
                        service.checkOut(ticket.getId());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        System.out.println("Parking Lot simulation completed.");
    }
}
