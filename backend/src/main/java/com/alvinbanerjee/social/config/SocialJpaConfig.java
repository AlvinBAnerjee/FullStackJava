package com.alvinbanerjee.social.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Registers the social entities and repositories with JPA.
 *
 * <p>Why this lives in its own class, gated by {@code @Profile("social-only")}:
 * <ul>
 *   <li>The main app package is {@code com.alvinbanerjee.store.ecomm}, so Boot's
 *       default entity/repository auto-scan does not reach {@code com.alvinbanerjee.social}.
 *   <li>Putting {@code @EntityScan}/{@code @EnableJpaRepositories} on the main class
 *       would make them <em>unconditional</em> and break {@code @WebMvcTest} slices,
 *       which deliberately have no {@code EntityManagerFactory}.
 * </ul>
 * By scoping it to the {@code social-only} profile, the default ecomm run and all the
 * existing slice tests keep Boot's normal auto-configuration untouched. When the
 * profile is active, this takes over scanning for the whole {@code com.alvinbanerjee}
 * tree, so both the social and (now-inert) ecomm repositories are still registered.
 */
@Configuration
@Profile("social-only")
@EntityScan(basePackages = "com.alvinbanerjee")
@EnableJpaRepositories(basePackages = "com.alvinbanerjee")
public class SocialJpaConfig {
}
