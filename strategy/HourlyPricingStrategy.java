package strategy;

import enums.VehicleType;
import model.Ticket;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

public class HourlyPricingStrategy implements PricingStrategy {

    Map<VehicleType, BigDecimal> ratePerHour;

    public HourlyPricingStrategy(Map<VehicleType, BigDecimal> ratePerHour) {
        this.ratePerHour = ratePerHour;
    }

    @Override
    public BigDecimal calculate(Ticket ticket) {
        BigDecimal rate = ratePerHour.get(ticket.getVehicleType());
        if (rate == null) {
            throw new IllegalStateException("No rate configured for " + ticket.getVehicleType());
        }

        long minutes = Duration.between(ticket.getEntryTime(), Instant.now()).toMinutes();
        long hours = (minutes + 59) / 60;

        return rate.multiply(BigDecimal.valueOf(Math.max(1, hours)));
    }
}
