package com.alvinbanerjee.store.ecomm.service;

import com.alvinbanerjee.store.ecomm.entity.Category;
import com.alvinbanerjee.store.ecomm.exception.CategoryNotFoundException;
import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
	void getCategories_returnsAllCategoriesMappedToDtos() {
		Category electronics = categoryWithId(1L, "Electronics");
		Category books = categoryWithId(2L, "Books");
		when(categoryRepository.findAll()).thenReturn(List.of(electronics, books));

		List<CategoryDto> result = categoryService.getCategories();

		assertThat(result).containsExactly(
				new CategoryDto(1L, "Electronics"),
				new CategoryDto(2L, "Books")
		);
	}

	@Test
	void getCategories_returnsEmptyListWhenNoCategoriesExist() {
		when(categoryRepository.findAll()).thenReturn(List.of());

		List<CategoryDto> result = categoryService.getCategories();

		assertThat(result).isEmpty();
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
