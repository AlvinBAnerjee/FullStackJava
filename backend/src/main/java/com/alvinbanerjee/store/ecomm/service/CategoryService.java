package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.model.CategoryDto;

import java.util.List;

public interface CategoryService {

	List<CategoryDto> getCategories();

	CategoryDto createCategory(String categoryName);

	CategoryDto updateCategory(Long categoryId, String categoryName);

	CategoryDto deleteCategory(Long categoryId);

}
