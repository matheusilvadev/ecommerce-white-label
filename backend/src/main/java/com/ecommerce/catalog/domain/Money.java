package com.ecommerce.catalog.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value Object que representa um valor monetário.
 * Imutável — toda operação retorna uma nova instância.
 */
public final class Money {

    private final BigDecimal amount;
    private final String     currency;

    private Money(BigDecimal amount, String currency) {
        this.amount   = amount;
        this.currency = currency;
    }

    public static Money of(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("O valor monetário não pode ser nulo ou negativo");
        }
        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("A moeda não pode ser nula ou vazia");
        }
        return new Money(amount, currency.trim().toUpperCase());
    }

    // ── operações ─────────────────────────────────────────────────────────────

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                "Não é possível somar valores em moedas diferentes: %s e %s"
                    .formatted(this.currency, other.currency));
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money multiply(int factor) {
        if (factor < 0) {
            throw new IllegalArgumentException("O fator de multiplicação não pode ser negativo");
        }
        return new Money(this.amount.multiply(BigDecimal.valueOf(factor)), this.currency);
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public BigDecimal getAmount()   { return amount; }
    public String    getCurrency()  { return currency; }

    // ── equals / hashCode ─────────────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money other)) return false;
        return amount.compareTo(other.amount) == 0 && currency.equals(other.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + currency;
    }
}
