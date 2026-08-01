package com.alvinbanerjee.social.model;

import jakarta.validation.constraints.NotBlank;

public record UpsertProfileRequest(
		@NotBlank(message = "displayName must not be blank") String displayName,
		String bio
) {
}
