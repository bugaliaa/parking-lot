package strategy;

import model.Ticket;

import java.math.BigDecimal;

public interface PricingStrategy {
    BigDecimal calculate(Ticket ticket);
}
