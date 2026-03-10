package com.ecommerce.user.interface_.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres")
    String name,

    @Size(max = 30, message = "Telefone deve ter no máximo 30 caracteres")
    String phone
) {}
