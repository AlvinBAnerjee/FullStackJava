package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.entity.Category;
import com.alvinbanerjee.store.ecomm.exception.CategoryNotFoundException;
import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.model.CategoryPageResponse;
import com.alvinbanerjee.store.ecomm.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

	@Mock
	private CategoryRepository categoryRepository;

	@InjectMocks
	private CategoryServiceImpl categoryService;

	@Test
	void getCategories_returnsPageOfCategoriesMappedToDtos() {
		Category electronics = categoryWithId(1L, "Electronics");
		Category books = categoryWithId(2L, "Books");
		Pageable pageable = PageRequest.of(0, 20, Sort.by("categoryId").ascending());
		Page<Category> page = new PageImpl<>(List.of(electronics, books), pageable, 2);
		when(categoryRepository.findAll(any(Pageable.class))).thenReturn(page);

		CategoryPageResponse result = categoryService.getCategories(0, 20, "categoryId", "asc");

		assertThat(result.content()).containsExactly(
				new CategoryDto(1L, "Electronics"),
				new CategoryDto(2L, "Books")
		);
		assertThat(result.pageNumber()).isZero();
		assertThat(result.pageSize()).isEqualTo(20);
		assertThat(result.totalElements()).isEqualTo(2);
		assertThat(result.totalPages()).isEqualTo(1);
		assertThat(result.lastPage()).isTrue();
	}

	@Test
	void getCategories_returnsEmptyContentWhenNoCategoriesExist() {
		Pageable pageable = PageRequest.of(0, 20, Sort.by("categoryId").ascending());
		when(categoryRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(), pageable, 0));

		CategoryPageResponse result = categoryService.getCategories(0, 20, "categoryId", "asc");

		assertThat(result.content()).isEmpty();
	}

	@Test
	void createCategory_savesAndReturnsNewCategory() {
		Category saved = categoryWithId(1L, "Electronics");
		when(categoryRepository.save(any(Category.class))).thenReturn(saved);

		CategoryDto result = categoryService.createCategory("Electronics");

		assertThat(result).isEqualTo(new CategoryDto(1L, "Electronics"));
		verify(categoryRepository).save(argThat(category -> "Electronics".equals(category.getCategoryName())));
	}

	@Test
	void updateCategory_updatesNameAndReturnsUpdatedCategory() {
		Category existing = categoryWithId(1L, "Electronics");
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));

		CategoryDto result = categoryService.updateCategory(1L, "Updated Electronics");

		assertThat(result).isEqualTo(new CategoryDto(1L, "Updated Electronics"));
		assertThat(existing.getCategoryName()).isEqualTo("Updated Electronics");
	}

	@Test
	void updateCategory_throwsWhenCategoryDoesNotExist() {
		when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> categoryService.updateCategory(99L, "Anything"))
				.isInstanceOf(CategoryNotFoundException.class)
				.hasMessage("Category not found with id: 99");
	}

	@Test
	void deleteCategory_deletesAndReturnsDeletedCategory() {
		Category existing = categoryWithId(1L, "Electronics");
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));

		CategoryDto result = categoryService.deleteCategory(1L);

		assertThat(result).isEqualTo(new CategoryDto(1L, "Electronics"));
		verify(categoryRepository).delete(existing);
	}

	@Test
	void deleteCategory_throwsWhenCategoryDoesNotExist() {
		when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> categoryService.deleteCategory(99L))
				.isInstanceOf(CategoryNotFoundException.class)
				.hasMessage("Category not found with id: 99");

		verify(categoryRepository, never()).delete(any());
	}

	private static Category categoryWithId(Long id, String name) {
		Category category = new Category(name);
		ReflectionTestUtils.setField(category, "categoryId", id);
		return category;
	}

}
