package com.ecommerce.catalog.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

/**
 * Testa os invariantes do Value Object Money.
 * Zero dependências de framework — JUnit puro.
 */
class MoneyTest {

    @Test
    void shouldCreateMoneyWithValidFields() {
        Money money = Money.of(new BigDecimal("99.90"), "BRL");

        assertThat(money.getAmount()).isEqualByComparingTo("99.90");
        assertThat(money.getCurrency()).isEqualTo("BRL");
    }

    @Test
    void shouldAllowZeroAmount() {
        Money money = Money.of(BigDecimal.ZERO, "BRL");

        assertThat(money.getAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void shouldThrowWhenAmountIsNull() {
        assertThatThrownBy(() -> Money.of(null, "BRL"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("valor");
    }

    @Test
    void shouldThrowWhenAmountIsNegative() {
        assertThatThrownBy(() -> Money.of(new BigDecimal("-0.01"), "BRL"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("valor");
    }

    @Test
    void shouldThrowWhenCurrencyIsNull() {
        assertThatThrownBy(() -> Money.of(BigDecimal.TEN, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("moeda");
    }

    @Test
    void shouldThrowWhenCurrencyIsBlank() {
        assertThatThrownBy(() -> Money.of(BigDecimal.TEN, "  "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("moeda");
    }

    @Test
    void shouldAddMoneyOfSameCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), "BRL");
        Money b = Money.of(new BigDecimal("5.50"), "BRL");

        Money sum = a.add(b);

        assertThat(sum.getAmount()).isEqualByComparingTo("15.50");
        assertThat(sum.getCurrency()).isEqualTo("BRL");
    }

    @Test
    void shouldThrowWhenAddingDifferentCurrencies() {
        Money brl = Money.of(new BigDecimal("10.00"), "BRL");
        Money usd = Money.of(new BigDecimal("10.00"), "USD");

        assertThatThrownBy(() -> brl.add(usd))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("moeda");
    }

    @Test
    void shouldMultiplyByPositiveFactor() {
        Money money = Money.of(new BigDecimal("10.00"), "BRL");

        Money result = money.multiply(3);

        assertThat(result.getAmount()).isEqualByComparingTo("30.00");
        assertThat(result.getCurrency()).isEqualTo("BRL");
    }

    @Test
    void shouldThrowWhenMultiplyingByNegativeFactor() {
        Money money = Money.of(new BigDecimal("10.00"), "BRL");

        assertThatThrownBy(() -> money.multiply(-1))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldBeEqualWhenSameAmountAndCurrency() {
        Money a = Money.of(new BigDecimal("10.00"), "BRL");
        Money b = Money.of(new BigDecimal("10.00"), "BRL");

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenDifferentCurrency() {
        Money brl = Money.of(new BigDecimal("10.00"), "BRL");
        Money usd = Money.of(new BigDecimal("10.00"), "USD");

        assertThat(brl).isNotEqualTo(usd);
    }

    @Test
    void shouldNotBeEqualWhenDifferentAmount() {
        Money a = Money.of(new BigDecimal("10.00"), "BRL");
        Money b = Money.of(new BigDecimal("10.01"), "BRL");

        assertThat(a).isNotEqualTo(b);
    }
}
