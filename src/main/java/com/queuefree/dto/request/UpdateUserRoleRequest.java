package com.queuefree.dto.request;

import com.queuefree.model.User;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull User.Role role
) {}