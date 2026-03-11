package com.ecommerce.order.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ShippingAddressTest {

    @Test
    void shouldCreateValidShippingAddress() {
        ShippingAddress address = new ShippingAddress(
            "Rua das Flores", "123", null, "São Paulo", "SP", "01310-100", "BR");

        assertThat(address.street()).isEqualTo("Rua das Flores");
        assertThat(address.number()).isEqualTo("123");
        assertThat(address.complement()).isNull();
        assertThat(address.city()).isEqualTo("São Paulo");
        assertThat(address.state()).isEqualTo("SP");
        assertThat(address.zipCode()).isEqualTo("01310-100");
        assertThat(address.country()).isEqualTo("BR");
    }

    @Test
    void shouldThrowWhenStreetIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("", "123", null, "São Paulo", "SP", "01310-100", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenStreetIsNull() {
        assertThatThrownBy(() ->
            new ShippingAddress(null, "123", null, "São Paulo", "SP", "01310-100", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenNumberIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("Rua A", "", null, "São Paulo", "SP", "01310-100", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCityIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("Rua A", "1", null, "", "SP", "01310-100", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenStateIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("Rua A", "1", null, "São Paulo", "", "01310-100", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenZipCodeIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("Rua A", "1", null, "São Paulo", "SP", "", "BR"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCountryIsBlank() {
        assertThatThrownBy(() ->
            new ShippingAddress("Rua A", "1", null, "São Paulo", "SP", "01310-100", ""))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptComplementAsNull() {
        assertThatCode(() ->
            new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"))
            .doesNotThrowAnyException();
    }
}
