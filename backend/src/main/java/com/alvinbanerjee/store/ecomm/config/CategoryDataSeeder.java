package com.alvinbanerjee.store.ecomm.config;

import com.alvinbanerjee.store.ecomm.entity.Category;
import com.alvinbanerjee.store.ecomm.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("dev")
public class CategoryDataSeeder implements CommandLineRunner {

	private final CategoryRepository categoryRepository;

	public CategoryDataSeeder(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	@Override
	public void run(String... args) {
		if (categoryRepository.count() > 0) {
			return;
		}

		categoryRepository.saveAll(List.of(
				new Category("Electronics"),
				new Category("Books"),
				new Category("Clothing")
		));
	}

}
