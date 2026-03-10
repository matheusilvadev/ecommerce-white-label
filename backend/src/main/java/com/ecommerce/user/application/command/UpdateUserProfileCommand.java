package com.ecommerce.user.application.command;

import java.util.UUID;

public record UpdateUserProfileCommand(UUID userId, String name, String phone) {}
