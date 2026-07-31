package com.alvinbanerjee.store.ecomm.model;

import java.util.List;

public record CategoryPageResponse(
		List<CategoryDto> content,
		int pageNumber,
		int pageSize,
		long totalElements,
		int totalPages,
		boolean lastPage
) {
}
