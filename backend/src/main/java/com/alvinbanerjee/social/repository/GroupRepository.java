package com.alvinbanerjee.social.repository;

import com.alvinbanerjee.social.entity.Group;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroupRepository extends JpaRepository<Group, Long> {

	boolean existsByGroupNameIgnoreCase(String groupName);

	Optional<Group> findByGroupNameIgnoreCase(String groupName);
}
