package com.smartparking.strategy;

import com.smartparking.model.ParkingTicket;

public interface PricingStrategy {
    double calculateFee(ParkingTicket ticket);
}
