package com.alvinbanerjee.store.ecomm.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Profile("!social-only")
public class HelloWorldController {

	@GetMapping("/hello")
	public String hello() {
		return "hello";
	}

	@PostMapping("/hello")
	public String helloName(@RequestBody HelloRequest request) {
		return "hello " + request.name();
	}

	public record HelloRequest(String name) {
	}

}
