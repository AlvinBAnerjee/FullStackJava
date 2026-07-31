package com.alvinbanerjee.store.ecomm.controller;

import com.alvinbanerjee.store.ecomm.exception.CategoryNameAlreadyExistsException;
import com.alvinbanerjee.store.ecomm.exception.CategoryNotFoundException;
import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.model.CategoryPageResponse;
import com.alvinbanerjee.store.ecomm.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
class CategoryControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CategoryService categoryService;

	@Test
	void getCategories_returnsPageOfCategories() throws Exception {
		CategoryPageResponse response = new CategoryPageResponse(
				List.of(new CategoryDto(1L, "Electronics"), new CategoryDto(2L, "Books")),
				0, 20, 2, 1, true
		);
		when(categoryService.getCategories(0, 20, "categoryId", "asc")).thenReturn(response);

		mockMvc.perform(get("/api/public/categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].categoryId").value(1))
				.andExpect(jsonPath("$.content[0].categoryName").value("Electronics"))
				.andExpect(jsonPath("$.content[1].categoryName").value("Books"))
				.andExpect(jsonPath("$.totalElements").value(2))
				.andExpect(jsonPath("$.totalPages").value(1))
				.andExpect(jsonPath("$.lastPage").value(true));
	}

	@Test
	void getCategories_returnsEmptyContentWhenNoneExist() throws Exception {
		CategoryPageResponse response = new CategoryPageResponse(List.of(), 0, 20, 0, 0, true);
		when(categoryService.getCategories(0, 20, "categoryId", "asc")).thenReturn(response);

		mockMvc.perform(get("/api/public/categories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(0));
	}

	@Test
	void addCategory_createsAndReturnsCategory() throws Exception {
		when(categoryService.createCategory("Electronics")).thenReturn(new CategoryDto(1L, "Electronics"));

		mockMvc.perform(post("/api/admin/categories")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"categoryName\":\"Electronics\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.categoryId").value(1))
				.andExpect(jsonPath("$.categoryName").value("Electronics"));

		verify(categoryService).createCategory("Electronics");
	}

	@Test
	void addCategory_returnsConflictWhenCategoryNameAlreadyExists() throws Exception {
		when(categoryService.createCategory("Electronics"))
				.thenThrow(new CategoryNameAlreadyExistsException("Electronics"));

		mockMvc.perform(post("/api/admin/categories")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"categoryName\":\"Electronics\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.message").value("Category name already exists"))
				.andExpect(jsonPath("$.details[0]").value("Category already exists with name: Electronics"));
	}

	@Test
	void updateCategory_updatesAndReturnsCategory() throws Exception {
		when(categoryService.updateCategory(1L, "Updated Electronics"))
				.thenReturn(new CategoryDto(1L, "Updated Electronics"));

		mockMvc.perform(put("/api/admin/categories/{categoryId}", 1L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"categoryName\":\"Updated Electronics\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.categoryId").value(1))
				.andExpect(jsonPath("$.categoryName").value("Updated Electronics"));
	}

	@Test
	void updateCategory_returnsNotFoundWhenCategoryDoesNotExist() throws Exception {
		when(categoryService.updateCategory(eq(99L), any()))
				.thenThrow(new CategoryNotFoundException(99L));

		mockMvc.perform(put("/api/admin/categories/{categoryId}", 99L)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"categoryName\":\"Anything\"}"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Category not found"))
				.andExpect(jsonPath("$.details[0]").value("Category not found with id: 99"));
	}

	@Test
	void deleteCategory_deletesAndReturnsCategory() throws Exception {
		when(categoryService.deleteCategory(1L)).thenReturn(new CategoryDto(1L, "Electronics"));

		mockMvc.perform(delete("/api/admin/categories/{categoryId}", 1L))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.categoryId").value(1))
				.andExpect(jsonPath("$.categoryName").value("Electronics"));
	}

	@Test
	void deleteCategory_returnsNotFoundWhenCategoryDoesNotExist() throws Exception {
		when(categoryService.deleteCategory(99L)).thenThrow(new CategoryNotFoundException(99L));

		mockMvc.perform(delete("/api/admin/categories/{categoryId}", 99L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value("Category not found"))
				.andExpect(jsonPath("$.details[0]").value("Category not found with id: 99"));
	}

}
