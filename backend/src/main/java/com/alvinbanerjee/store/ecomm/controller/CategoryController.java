package com.alvinbanerjee.store.ecomm.controller;

import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CategoryController {

	private final CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		this.categoryService = categoryService;
	}

	@GetMapping("/public/categories")
	public List<CategoryDto> getCategories() {
		return categoryService.getCategories();
	}

	@PostMapping("/admin/categories")
	public ResponseEntity<CategoryDto> addCategory(@RequestBody CategoryDto categoryRequest) {
		CategoryDto created = categoryService.createCategory(categoryRequest.categoryName());
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@DeleteMapping("/admin/categories/{categoryId}")
	public ResponseEntity<CategoryDto> deleteCategory(@PathVariable Long categoryId) {
		CategoryDto deleted = categoryService.deleteCategory(categoryId);
		return ResponseEntity.ok(deleted);
	}

}
