package com.queuefree.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateServiceRequest(
        @NotBlank @Size(max = 200) String name,
        @Min(value = 5, message = "Duration must be at least 5 minutes") Integer durationMins
) {}