package com.alvinbanerjee.store.ecomm.model;

import jakarta.validation.constraints.NotBlank;

public record CategoryDto(
		Long categoryId,
		@NotBlank(message = "categoryName must not be blank") String categoryName
) {
}
