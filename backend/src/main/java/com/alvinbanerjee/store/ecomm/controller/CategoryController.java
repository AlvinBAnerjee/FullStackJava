package com.alvinbanerjee.store.ecomm.controller;

import com.alvinbanerjee.store.ecomm.model.CategoryDto;
import com.alvinbanerjee.store.ecomm.model.CategoryPageResponse;
import com.alvinbanerjee.store.ecomm.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
// Complement of SocialController's @Profile("social-only"): under the social-only
// profile the ecomm endpoints switch off, making the profile truly "social only".
@Profile("!social-only")
public class CategoryController {

	private final CategoryService categoryService;

	@GetMapping("/public/categories")
	public ResponseEntity<CategoryPageResponse> getCategories(
			@RequestParam(defaultValue = "0") int pageNumber,
			@RequestParam(defaultValue = "20") int pageSize,
			@RequestParam(defaultValue = "categoryId") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		return ResponseEntity.ok(categoryService.getCategories(pageNumber, pageSize, sortBy, sortDir));
	}

	@PostMapping("/admin/categories")
	public ResponseEntity<CategoryDto> addCategory(@RequestBody @Valid CategoryDto categoryRequest) {
		CategoryDto created = categoryService.createCategory(categoryRequest.categoryName());
		return new ResponseEntity<>(created, HttpStatus.CREATED);
	}

	@PutMapping("/admin/categories/{categoryId}")
	public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long categoryId, @RequestBody @Valid CategoryDto categoryRequest) {
		CategoryDto updated = categoryService.updateCategory(categoryId, categoryRequest.categoryName());
		return ResponseEntity.ok(updated);
	}

	@DeleteMapping("/admin/categories/{categoryId}")
	public ResponseEntity<CategoryDto> deleteCategory(@PathVariable Long categoryId) {
		CategoryDto deleted = categoryService.deleteCategory(categoryId);
		return ResponseEntity.ok(deleted);
	}

}
