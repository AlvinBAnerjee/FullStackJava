package com.alvinbanerjee.social.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePostRequest(
		@NotNull(message = "authorId must not be null") Long authorId,
		@NotBlank(message = "content must not be blank") String content
) {
}
