package com.alvinbanerjee.social.model;

import jakarta.validation.constraints.NotBlank;

public record CreateGroupRequest(
		@NotBlank(message = "groupName must not be blank") String groupName
) {
}
