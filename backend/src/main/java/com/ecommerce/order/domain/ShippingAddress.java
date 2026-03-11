package com.ecommerce.order.domain;

/**
 * Value Object — endereço de entrega.
 * Imutável, sem dependências de framework.
 */
public record ShippingAddress(
    String street,
    String number,
    String complement,
    String city,
    String state,
    String zipCode,
    String country
) {
    public ShippingAddress {
        if (street  == null || street.isBlank())  throw new IllegalArgumentException("street não pode ser nulo ou vazio");
        if (number  == null || number.isBlank())  throw new IllegalArgumentException("number não pode ser nulo ou vazio");
        if (city    == null || city.isBlank())    throw new IllegalArgumentException("city não pode ser nulo ou vazio");
        if (state   == null || state.isBlank())   throw new IllegalArgumentException("state não pode ser nulo ou vazio");
        if (zipCode == null || zipCode.isBlank()) throw new IllegalArgumentException("zipCode não pode ser nulo ou vazio");
        if (country == null || country.isBlank()) throw new IllegalArgumentException("country não pode ser nulo ou vazio");
    }
}
