package com.alvinbanerjee.social.repository;

import com.alvinbanerjee.social.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

	boolean existsByUsernameIgnoreCase(String username);

	Optional<User> findByUsernameIgnoreCase(String username);

	/*
	 * A JPQL JOIN across the many-to-many. "join u.groups g" walks the join table
	 * (user_group) and lets us filter by a group's id -- i.e. "who is in group X".
	 * distinct guards against duplicate User rows when a user matches via the join.
	 */
	@Query("select distinct u from User u join u.groups g where g.groupId = :groupId")
	List<User> findMembersOfGroup(@Param("groupId") Long groupId);

	/*
	 * fetch join: eagerly initialises the LAZY groups collection in one query so
	 * the result can be serialised outside the session without extra selects.
	 */
	@Query("select distinct u from User u left join fetch u.groups where u.userId = :userId")
	Optional<User> findByIdWithGroups(@Param("userId") Long userId);
}
