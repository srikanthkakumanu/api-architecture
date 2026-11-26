package com.arch.design.cleancode.entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Immutable amount of money. Part of the innermost ring: no framework imports. */
public record Money(BigDecimal amount, String currency) {

    public Money {
        if (amount == null || amount.signum() < 0) {
            throw new BusinessRuleException("Money amount must be zero or positive");
        }
        if (currency == null || currency.isBlank()) {
            throw new BusinessRuleException("Currency is required");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money usd(String amount) {
        return new Money(new BigDecimal(amount), "USD");
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        if (!currency.equals(other.currency)) {
            throw new BusinessRuleException("Currency mismatch: " + currency + " vs " + other.currency);
        }
        return new Money(amount.add(other.amount), currency);
    }

    public Money times(int quantity) {
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
    }
}
