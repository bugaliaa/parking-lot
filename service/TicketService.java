package service;

import enums.TicketStatus;
import enums.VehicleType;
import model.Spot;
import model.Ticket;
import strategy.PricingStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class TicketService {
    private final Map<Long, Ticket> tickets = new ConcurrentHashMap<>();
    private final AtomicLong ticketCounter = new AtomicLong();
    private final PricingStrategy pricingStrategy;

    public TicketService(PricingStrategy pricingStrategy) {
        this.pricingStrategy = Objects.requireNonNull(pricingStrategy);
    }

    public Ticket create(VehicleType vehicleType, Spot spot) {
        Long ticketId = ticketCounter.incrementAndGet();
        Ticket ticket = new Ticket(ticketId, vehicleType, Instant.now(), spot, TicketStatus.CREATED);
        tickets.put(ticketId, ticket);

        return ticket;
    }

    public BigDecimal closeTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalStateException("Ticket is null");
        }

        if (ticket.getStatus().equals(TicketStatus.CLOSED)) {
            return ticket.getPrice();
        }

        BigDecimal price = pricingStrategy.calculate(ticket);
        ticket.markClosed(Instant.now(), price);

        return price;
    }
}
