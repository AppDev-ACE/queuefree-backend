package com.queuefree.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
        String name,

        @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone must be 7 to 15 digits (optional leading +)")
        String phone
) {}