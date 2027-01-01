# Parking Lot

A Java parking lot system that demonstrates vehicle entry and exit, vehicle-specific parking spots, ticket creation, hourly pricing, and concurrency-safe spot allocation.

## Features

- Manages parking spots across multiple floors
- Supports bikes, cars, and trucks
- Allocates and releases vehicle-compatible spots
- Generates unique tickets for entries
- Calculates exit charges with configurable hourly rates
- Handles a full parking lot with `ParkingFullException`
- Includes a concurrent entry demo that verifies unique spot and ticket allocation

## Project Structure

```text
App.java                         Entry point and demo programs
enums/                          Vehicle, spot, and ticket states
exception/                      Parking-specific exceptions
model/                          Parking spot and ticket models
service/                        Parking lot, entry, allocation, and ticket services
strategy/                       Pricing strategy and hourly implementation
```

## Requirements

- Java 9 or later

The project uses Java package directories and no external dependencies.

## Run the Demo

From the repository root, compile every Java source file:

```bash
mkdir -p out
javac -d out $(find . -name "*.java")
java -cp out App
```

The demo prints a sequential parking scenario and a concurrent scenario:

```text
=== Sequential Demo ===
=== Concurrency Demo ===
```

The concurrency demo starts 20 simultaneous parking entries against 10 car spots and verifies that no spot or ticket is allocated twice.

## Example Usage

```java
ParkingLotService parkingLot = new ParkingLotService();
parkingLot.addParkingSpots(1, VehicleType.CAR, 2);

PricingStrategy pricing = new HourlyPricingStrategy(
        Map.of(VehicleType.CAR, new BigDecimal("20.00")));

SpotAllocatorService allocator = new SpotAllocatorService(parkingLot);
TicketService ticketService = new TicketService(pricing);
ParkingEntryService entryService =
        new ParkingEntryService(allocator, ticketService);

Ticket ticket = entryService.enter(VehicleType.CAR);
BigDecimal charge = entryService.exit(ticket);
```
