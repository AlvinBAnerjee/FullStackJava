package com.alvinbanerjee.store.ecomm.model;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ErrorResponse {

	private final int status;
	private final String message;
	private final List<String> details;

}
