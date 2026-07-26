package com.smartparking.service;

import com.smartparking.model.ParkingLot;
import com.smartparking.model.ParkingSpot;
import com.smartparking.model.ParkingTicket;
import com.smartparking.model.ParkingTicketStatus;
import com.smartparking.model.Vehicle;
import com.smartparking.strategy.PricingStrategy;
import com.smartparking.strategy.SpotAssignmentStrategy;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingLotService {
    private final ParkingLot parkingLot;
    private final SpotAssignmentStrategy spotAssignmentStrategy;
    private final PricingStrategy pricingStrategy;
    private final Lock lock;

    public ParkingLotService(ParkingLot parkingLot,
                             SpotAssignmentStrategy spotAssignmentStrategy,
                             PricingStrategy pricingStrategy) {
        this.parkingLot = parkingLot;
        this.spotAssignmentStrategy = spotAssignmentStrategy;
        this.pricingStrategy = pricingStrategy;
        this.lock = new ReentrantLock();
    }

    public ParkingTicket checkIn(Vehicle vehicle) {
        lock.lock();
        try {
            Optional<ParkingSpot> spotOptional = spotAssignmentStrategy.findSpot(parkingLot, vehicle);
            
            if (spotOptional.isPresent()) {
                ParkingSpot spot = spotOptional.get();
                spot.assignVehicle(vehicle);
                
                ParkingTicket ticket = new ParkingTicket(vehicle, spot);
                parkingLot.addTicket(ticket);
                
                System.out.println("Assigned spot " + spot.getId() + " to vehicle " + vehicle.getLicensePlate());
                return ticket;
            } else {
                System.out.println("No parking spot available for vehicle " + vehicle.getLicensePlate());
                return null;
            }
        } finally {
            lock.unlock();
        }
    }

    public void checkOut(String ticketId) {
        lock.lock();
        try {
            ParkingTicket ticket = parkingLot.getTicket(ticketId);
            if (ticket == null || ticket.getStatus() != ParkingTicketStatus.ACTIVE) {
                System.out.println("Invalid or already processed ticket ID: " + ticketId);
                return;
            }

            ticket.setExitTime(LocalDateTime.now());
            ticket.setStatus(ParkingTicketStatus.PAID);
            
            ParkingSpot spot = ticket.getSpot();
            spot.removeVehicle();

            double fee = pricingStrategy.calculateFee(ticket);
            ticket.setFee(fee);
            
            System.out.println("Vehicle " + ticket.getVehicle().getLicensePlate() + 
                               " checking out. Spot " + spot.getId() + " is now free. Fee: $" + fee);
            
            parkingLot.removeTicket(ticketId);
        } finally {
            lock.unlock();
        }
    }
}
