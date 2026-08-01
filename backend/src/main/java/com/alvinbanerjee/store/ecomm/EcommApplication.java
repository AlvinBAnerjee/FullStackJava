package com.alvinbanerjee.store.ecomm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// The main class sits in com.alvinbanerjee.store.ecomm, so default COMPONENT
// scanning would not reach the sibling com.alvinbanerjee.social package. Widen it
// to com.alvinbanerjee so the social controller is discovered (it is @Profile-gated,
// so it stays inert unless the social-only profile is active).
//
// Entity + repository scanning is intentionally NOT widened here: doing so
// unconditionally would break @WebMvcTest slices (they have no EntityManagerFactory).
// It is handled by SocialJpaConfig, which is gated to the social-only profile.
@SpringBootApplication(scanBasePackages = "com.alvinbanerjee")
public class EcommApplication {

	public static void main(String[] args) {
		SpringApplication.run(EcommApplication.class, args);
	}

}
