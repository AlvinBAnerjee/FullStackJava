package com.alvinbanerjee.store.ecomm.exception;

public class CategoryNameAlreadyExistsException extends RuntimeException {

	public CategoryNameAlreadyExistsException(String categoryName) {
		super("Category already exists with name: " + categoryName);
	}

}
