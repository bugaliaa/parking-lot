package service;

import enums.VehicleType;
import exception.ParkingFullException;
import model.Spot;
import model.Ticket;

import java.math.BigDecimal;

public class ParkingEntryService {

    private final SpotAllocatorService spotAllocatorService;
    private final TicketService ticketService;

    public ParkingEntryService(SpotAllocatorService spotAllocatorService,
                               TicketService ticketService) {
        this.spotAllocatorService = spotAllocatorService;
        this.ticketService = ticketService;
    }

    public Ticket enter(VehicleType vehicleType) {
        Spot spot = spotAllocatorService.allocate(vehicleType)
                .orElseThrow(() -> new ParkingFullException(vehicleType));

        return ticketService.create(vehicleType, spot);
    }

    public BigDecimal exit(Ticket ticket) {
        BigDecimal price = ticketService.closeTicket(ticket);
        spotAllocatorService.release(ticket.getSpot());
        return price;
    }
}
