package com.ecommerce.catalog.interface_.dto.response;

import com.ecommerce.catalog.domain.Money;

import java.math.BigDecimal;

public record MoneyResponse(BigDecimal amount, String currency) {

    public static MoneyResponse from(Money money) {
        return new MoneyResponse(money.getAmount(), money.getCurrency());
    }
}
