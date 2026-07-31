package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.model.CategoryPageResponse;

public interface CategoryService {

	CategoryPageResponse getCategories(int pageNumber, int pageSize, String sortBy, String sortDirection);

	CategoryDto createCategory(String categoryName);

	CategoryDto updateCategory(Long categoryId, String categoryName);

	CategoryDto deleteCategory(Long categoryId);

}
