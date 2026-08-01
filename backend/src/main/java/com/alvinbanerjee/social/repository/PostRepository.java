package com.alvinbanerjee.social.repository;

import com.alvinbanerjee.social.entity.Post;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostRepository extends JpaRepository<Post, Long> {

	/*
	 * Derived query that navigates the @ManyToOne by nested property: author.userId.
	 * Spring Data turns "Author_UserId" into an implicit join on the author_id FK.
	 */
	List<Post> findByAuthor_UserIdOrderByCreatedAtDesc(Long userId);

	/*
	 * Explicit JPQL JOIN from Post to its author, filtering by username. Shows the
	 * many-to-one traversal in JPQL rather than via a derived method name.
	 */
	@Query("select p from Post p join p.author a where a.username = :username order by p.createdAt desc")
	List<Post> findByAuthorUsername(@Param("username") String username);
}
