# Smart Parking Lot System 🚗

A robust and scalable Low-Level Design (LLD) implementation of a backend system for managing an urban smart parking lot. This project handles vehicle entry/exit, automated parking space allocation, dynamic fee calculation, and real-time spot availability updates—all while being completely thread-safe to support high concurrency.

## 📋 Table of Contents
- [Project Objective](#project-objective)
- [Key Features & Requirements Met](#key-features--requirements-met)
- [Architecture & Design Patterns](#architecture--design-patterns)
- [Project Structure](#project-structure)
- [How to Run](#how-to-run)

---

## 🎯 Project Objective
To design the low-level architecture for a backend system of a multi-floor, multi-spot smart parking lot. The system efficiently assigns parking spots based on the size of the incoming vehicle, tracks the exact time spent in the lot, and calculates accurate parking fees upon check-out.

---

## ⚡ Key Features & Requirements Met

1. **Intelligent Spot Allocation**
   - Automatically assigns the nearest available parking spot when a vehicle enters.
   - Size-aware allocation: Supports `MOTORCYCLE`, `CAR`, and `BUS` vehicle types mapping to `MOTORCYCLE`, `COMPACT`, and `LARGE` spots. (e.g., A motorcycle can take a larger spot if smaller ones are full).

2. **Check-In and Check-Out Management**
   - Accurately generates a `ParkingTicket` stamping the exact `LocalDateTime` of entry.
   - Calculates the exit time dynamically when the vehicle leaves.

3. **Dynamic Fee Calculation**
   - Fees are calculated based on the precise duration of stay rounded up to billable hours.
   - Differentiated rates based on vehicle type (e.g., $10/hr for Motorcycles, $20/hr for Cars, $50/hr for Buses).

4. **Real-Time Availability**
   - Spot availability toggles instantly as vehicles are assigned and removed, ensuring no double-booking.

5. **Thread-Safe Concurrency**
   - Uses `ReentrantLock` and `ConcurrentHashMap` to safely process multiple vehicles checking in or checking out at the exact same millisecond without racing conditions.

---

## 🏗 Architecture & Design Patterns

The project strongly adheres to **SOLID** principles and object-oriented design methodologies. 

* **Strategy Pattern:** Used to encapsulate algorithms. We have interfaces for `SpotAssignmentStrategy` and `PricingStrategy`. This allows the system to easily swap out "Nearest Spot" allocation for a "Random Spot" allocation, or "Hourly Pricing" for "Flat Rate Pricing" without modifying the core system logic.
* **Facade Pattern:** The `ParkingLotService` acts as a unified facade covering the complex sub-systems of spot allocation, ticketing, and pricing.
* **In-Memory Data Models:** The structure maps perfectly to an Entity-Relationship database model (`Vehicles`, `Spots`, `Tickets`, `Floors`), prepared for a seamless transition to a relational database like PostgreSQL.

---

## 📂 Project Structure

```text
src/main/java/com/smartparking/
│
├── model/                          # Core entities / Database Schema equivalents
│   ├── Vehicle.java                # Abstract base class
│   ├── Motorcycle.java
│   ├── Car.java
│   ├── Bus.java
│   ├── VehicleType.java            # Enum
│   ├── ParkingSpot.java
│   ├── ParkingSpotType.java        # Enum
│   ├── ParkingFloor.java
│   ├── ParkingLot.java
│   ├── ParkingTicket.java
│   └── ParkingTicketStatus.java    # Enum
│
├── strategy/                       # Algorithms & Logic rules
│   ├── SpotAssignmentStrategy.java # Interface
│   ├── NearestSpotAssignmentStrategy.java
│   ├── PricingStrategy.java        # Interface
│   └── HourlyPricingStrategy.java
│
├── service/                        # Business Logic & Concurrency 
│   └── ParkingLotService.java      # Facade handling locks & processing
│
└── Main.java                       # Driver code for Simulation
```

---

## 🚀 How to Run

Since this is a standard Java project, it requires no external dependencies. 

1. **Compile the code:**
   From the root of the project, compile the Java files into an output directory (e.g., `out`):
   ```bash
   javac -d out $(find src -name "*.java")
   ```

2. **Run the simulation:**
   Execute the `Main` class which contains a multi-threaded simulation demonstrating vehicles checking in, waiting, and checking out concurrently.
   ```bash
   java -cp out com.smartparking.Main
   ```
   
### Expected Output
The simulation output will trace the exact spot assignments, the checking out of vehicles, and the calculated fees:
```text
Assigned spot Floor-1-M1 to vehicle M-1234
Assigned spot Floor-1-C1 to vehicle C-5678
Assigned spot Floor-1-L1 to vehicle B-9012
Vehicle C-5678 checking out. Spot Floor-1-C1 is now free. Fee: $20.0
Vehicle M-1234 checking out. Spot Floor-1-M1 is now free. Fee: $10.0
...
Parking Lot simulation completed.
```
