package model;

import enums.TicketStatus;
import enums.VehicleType;

import java.math.BigDecimal;
import java.time.Instant;

public class Ticket {
    private Long id;
    private VehicleType vehicleType;
    private BigDecimal price;
    private Instant entryTime;
    private Instant exitTime;
    private Spot spot;
    private TicketStatus status;

    public Ticket(Long id,
                  VehicleType vehicleType,
                  Instant entryTime,
                  Spot spot,
                  TicketStatus status) {
        this.id = id;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
        this.spot = spot;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(Instant entryTime) {
        this.entryTime = entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public void setExitTime(Instant exitTime) {
        this.exitTime = exitTime;
    }

    public Spot getSpot() {
        return spot;
    }

    public void setSpot(Spot spot) {
        this.spot = spot;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void markClosed(Instant exitTime, BigDecimal price) {
        this.status = TicketStatus.CLOSED;
        this.price = price;
        this.exitTime = exitTime;
    }
}
