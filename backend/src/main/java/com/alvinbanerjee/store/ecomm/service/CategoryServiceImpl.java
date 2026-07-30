package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.exception.CategoryNotFoundException;
import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CategoryServiceImpl implements CategoryService {

	private final List<CategoryDto> categories = new ArrayList<>();
	private final AtomicLong idGenerator = new AtomicLong(0);

	@Override
	public synchronized List<CategoryDto> getCategories() {
		return List.copyOf(categories);
	}

	@Override
	public synchronized CategoryDto createCategory(String categoryName) {
		CategoryDto category = new CategoryDto(idGenerator.getAndIncrement(), categoryName);
		categories.add(category);
		return category;
	}

	@Override
	public synchronized CategoryDto deleteCategory(Long categoryId) {
		CategoryDto deleted = categories.stream()
				.filter(category -> category.categoryId().equals(categoryId))
				.findFirst()
				.orElseThrow(() -> new CategoryNotFoundException(categoryId));

		List<CategoryDto> remaining = categories.stream()
				.filter(category -> !category.categoryId().equals(categoryId))
				.toList();
		categories.clear();
		categories.addAll(remaining);

		return deleted;
	}

}
