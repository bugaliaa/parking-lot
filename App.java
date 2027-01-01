import enums.VehicleType;
import exception.ParkingFullException;
import model.Ticket;
import service.ParkingEntryService;
import service.ParkingLotService;
import service.SpotAllocatorService;
import service.TicketService;
import strategy.HourlyPricingStrategy;
import strategy.PricingStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class App {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        runSequentialDemo();
        runConcurrencyDemo();
    }

    private static void runSequentialDemo() {
        System.out.println("\n=== Sequential Demo ===");

        ParkingLotService parkingLot = new ParkingLotService();
        parkingLot.addParkingSpots(1, VehicleType.CAR, 2);
        parkingLot.addParkingSpots(1, VehicleType.BIKE, 2);
        parkingLot.addParkingSpots(2, VehicleType.CAR, 2);
        parkingLot.addParkingSpots(2, VehicleType.TRUCK, 1);

        PricingStrategy pricing = new HourlyPricingStrategy(Map.of(
                VehicleType.BIKE, new BigDecimal("10.00"),
                VehicleType.CAR, new BigDecimal("20.00"),
                VehicleType.TRUCK, new BigDecimal("40.00")
        ));

        SpotAllocatorService allocator = new SpotAllocatorService(parkingLot);
        TicketService ticketService = new TicketService(pricing);
        ParkingEntryService entryService = new ParkingEntryService(allocator, ticketService);

        Ticket t1 = entryService.enter(VehicleType.CAR);
        System.out.println("Entered: " + t1.getId()
                + " | CAR | spot=(" + t1.getSpot().getFloorNo() + "," + t1.getSpot().getId() + ")");

        Ticket t2 = entryService.enter(VehicleType.CAR);
        System.out.println("Entered: " + t2.getId()
                + " | CAR | spot=(" + t2.getSpot().getFloorNo() + "," + t2.getSpot().getId() + ")");

        Ticket t3 = entryService.enter(VehicleType.BIKE);
        System.out.println("Entered: " + t3.getId()
                + " | BIKE | spot=(" + t3.getSpot().getFloorNo() + "," + t3.getSpot().getId() + ")");

        // Exit + settle
        BigDecimal price1 = entryService.exit(t1);
        System.out.println("Exited: " + t1.getId()
                + " | price=" + price1 + " | status=" + t1.getStatus());

        // Full lot
        entryService.enter(VehicleType.CAR);
        entryService.enter(VehicleType.CAR);
        try {
            entryService.enter(VehicleType.CAR);
        } catch (ParkingFullException e) {
            System.out.println("Expected failure: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Demo 2: concurrent entry from many gates
    // ---------------------------------------------------------------
    private static void runConcurrencyDemo() throws InterruptedException, ExecutionException {
        System.out.println("\n=== Concurrency Demo ===");

        ParkingLotService parkingLot = new ParkingLotService();
        parkingLot.addParkingSpots(1, VehicleType.CAR, 5);
        parkingLot.addParkingSpots(2, VehicleType.CAR, 5);

        PricingStrategy pricing = new HourlyPricingStrategy(
                Map.of(VehicleType.CAR, new BigDecimal("20.00")));
        SpotAllocatorService allocator = new SpotAllocatorService(parkingLot);
        TicketService ticketService = new TicketService(pricing);
        ParkingEntryService entryService = new ParkingEntryService(allocator, ticketService);

        int vehicleCount = 20;
        ExecutorService pool = Executors.newFixedThreadPool(vehicleCount);
        CyclicBarrier startGate = new CyclicBarrier(vehicleCount);

        try {
            List<Future<Ticket>> futures = new ArrayList<>();
            for (int i = 0; i < vehicleCount; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    try {
                        return entryService.enter(VehicleType.CAR);
                    } catch (ParkingFullException e) {
                        return null;
                    }
                }));
            }

            Set<String> allocatedSpotKeys = ConcurrentHashMap.newKeySet();
            Set<Long> ticketIds = ConcurrentHashMap.newKeySet();
            AtomicInteger success = new AtomicInteger();
            AtomicInteger full = new AtomicInteger();

            for (Future<Ticket> f : futures) {
                Ticket t = f.get();
                if (t == null) {
                    full.incrementAndGet();
                    continue;
                }
                success.incrementAndGet();
                String spotKey = t.getSpot().getFloorNo() + ":" + t.getSpot().getId();
                if (!allocatedSpotKeys.add(spotKey)) {
                    throw new AssertionError("DOUBLE ALLOCATION: " + spotKey);
                }
                if (!ticketIds.add(t.getId())) {
                    throw new AssertionError("DUPLICATE TICKET ID: " + t.getId());
                }
            }

            System.out.println("Successes: " + success.get());
            System.out.println("Full:      " + full.get());
            System.out.println("Distinct spots:   " + allocatedSpotKeys.size());
            System.out.println("Distinct tickets: " + ticketIds.size());

            if (success.get() != 10) throw new AssertionError("Expected 10 successes");
            if (full.get() != 10) throw new AssertionError("Expected 10 full");
            if (allocatedSpotKeys.size() != 10) throw new AssertionError("Expected 10 distinct spots");
            if (ticketIds.size() != 10) throw new AssertionError("Expected 10 distinct tickets");

            System.out.println("✅ No double allocation, no duplicate ticket IDs.");
        } finally {
            pool.shutdown();
        }
    }
}