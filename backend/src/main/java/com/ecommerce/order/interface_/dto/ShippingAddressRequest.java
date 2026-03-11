package com.ecommerce.order.interface_.dto;

import jakarta.validation.constraints.NotBlank;

public record ShippingAddressRequest(
    @NotBlank String street,
    @NotBlank String number,
              String complement,
    @NotBlank String city,
    @NotBlank String state,
    @NotBlank String zipCode,
    @NotBlank String country
) {}
