package com.alvinbanerjee.social.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

public record CreateUserRequest(
		@NotBlank(message = "username must not be blank") String username,
		@Valid UpsertProfileRequest profile
) {
}
