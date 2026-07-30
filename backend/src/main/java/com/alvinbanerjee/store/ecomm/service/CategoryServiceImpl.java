package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.entity.Category;
import com.alvinbanerjee.store.ecomm.exception.CategoryNameAlreadyExistsException;
import com.alvinbanerjee.store.ecomm.exception.CategoryNotFoundException;
import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

	private final CategoryRepository categoryRepository;

	@Override
	public List<CategoryDto> getCategories() {
		return categoryRepository.findAll().stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	@Transactional
	public CategoryDto createCategory(String categoryName) {
		if (categoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
			throw new CategoryNameAlreadyExistsException(categoryName);
		}
		Category saved = categoryRepository.save(new Category(categoryName));
		return toDto(saved);
	}

	@Override
	@Transactional
	public CategoryDto updateCategory(Long categoryId, String categoryName) {
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException(categoryId));
		if (categoryRepository.existsByCategoryNameIgnoreCaseAndCategoryIdNot(categoryName, categoryId)) {
			throw new CategoryNameAlreadyExistsException(categoryName);
		}
		category.setCategoryName(categoryName);
		return toDto(category);
	}

	@Override
	@Transactional
	public CategoryDto deleteCategory(Long categoryId) {
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException(categoryId));
		categoryRepository.delete(category);
		return toDto(category);
	}

	private CategoryDto toDto(Category category) {
		return new CategoryDto(category.getCategoryId(), category.getCategoryName());
	}

}
