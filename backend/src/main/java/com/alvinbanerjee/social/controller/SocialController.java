package com.alvinbanerjee.social.controller;

import com.alvinbanerjee.social.entity.Group;
import com.alvinbanerjee.social.entity.Post;
import com.alvinbanerjee.social.entity.User;
import com.alvinbanerjee.social.entity.UserProfile;
import com.alvinbanerjee.social.model.CreateGroupRequest;
import com.alvinbanerjee.social.model.CreatePostRequest;
import com.alvinbanerjee.social.model.CreateUserRequest;
import com.alvinbanerjee.social.model.UpsertProfileRequest;
import com.alvinbanerjee.social.repository.GroupRepository;
import com.alvinbanerjee.social.repository.PostRepository;
import com.alvinbanerjee.social.repository.UserRepository;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Deliberately a "fat controller": the service layer is skipped and repository
 * calls live directly here, because the point of this package is to study the JPA
 * mapping/repository layer, not clean layering.
 *
 * <p>Guarded by {@code @Profile("social-only")}: these endpoints only exist when the
 * app runs with {@code spring.profiles.active=social-only}. The ecomm controllers
 * carry the complementary {@code @Profile("!social-only")}, so the two feature sets
 * are mutually exclusive -- run with the profile and it really is "social only".
 */
@RestController
@RequestMapping("/api/social")
@RequiredArgsConstructor
@Profile("social-only")
public class SocialController {

	private final UserRepository userRepository;
	private final GroupRepository groupRepository;
	private final PostRepository postRepository;

	// -------- create a user --------
	@PostMapping("/users")
	public ResponseEntity<User> createUser(@RequestBody @Valid CreateUserRequest request) {
		if (userRepository.existsByUsernameIgnoreCase(request.username())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"username already taken: " + request.username());
		}
		User user = new User(request.username());
		if (request.profile() != null) {
			// setProfile (not Lombok's) also wires profile.user, the owning side's FK -- see User.java.
			user.setProfile(new UserProfile(request.profile().displayName(), request.profile().bio()));
		}
		User saved = userRepository.save(user); // cascade PERSIST inserts the profile row too
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	// -------- create a group --------
	@PostMapping("/groups")
	public ResponseEntity<Group> createGroup(@RequestBody @Valid CreateGroupRequest request) {
		if (groupRepository.existsByGroupNameIgnoreCase(request.groupName())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"group already exists: " + request.groupName());
		}
		Group saved = groupRepository.save(new Group(request.groupName()));
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	// -------- add a user to a group (many-to-many link) --------
	// @Transactional so the LAZY groups collection can be loaded and mutated, and
	// so the join-table write commits atomically. The write goes through the User
	// (the OWNING side of the @JoinTable); adding to group.users alone would not
	// persist. Returns the user, whose (non-ignored) groups now include the new one.
	@Transactional
	@PostMapping("/groups/{groupId}/users/{userId}")
	public ResponseEntity<User> addUserToGroup(@PathVariable Long groupId, @PathVariable Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found: " + userId));
		Group group = groupRepository.findById(groupId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "group not found: " + groupId));

		user.addGroup(group);       // Set semantics make re-adding a no-op (uniqueness)
		userRepository.save(user);  // owning side => writes the user_group row
		return ResponseEntity.ok(user);
	}

	// -------- post a new post (many-to-one to author) --------
	@Transactional
	@PostMapping("/posts")
	public ResponseEntity<Post> createPost(@RequestBody @Valid CreatePostRequest request) {
		User author = userRepository.findById(request.authorId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"author not found: " + request.authorId()));

		Post post = new Post(request.content(), author);
		Post saved = postRepository.save(post); // Post owns the FK, so saving it writes author_id
		return new ResponseEntity<>(saved, HttpStatus.CREATED);
	}

	// -------- set / update a user's profile (one-to-one, cascade PERSIST/MERGE) --------
	// No separate profile save: saving the User cascades to the profile. Creating one
	// exercises CascadeType.PERSIST; editing an existing one exercises MERGE (dirty
	// checking). Returns the user, whose (non-ignored) profile is now nested.
	@Transactional
	@PutMapping("/users/{userId}/profile")
	public ResponseEntity<User> upsertProfile(@PathVariable Long userId,
			@RequestBody @Valid UpsertProfileRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found: " + userId));

		UserProfile profile = user.getProfile();
		if (profile == null) {
			user.setProfile(new UserProfile(request.displayName(), request.bio())); // cascade PERSIST on save
		} else {
			profile.setDisplayName(request.displayName()); // cascade MERGE / dirty check on save
			profile.setBio(request.bio());
		}
		userRepository.save(user);
		return ResponseEntity.ok(user);
	}

	// -------- remove a user's profile (demonstrates orphanRemoval) --------
	// Unlinking the profile deletes its row while the user survives -- orphanRemoval,
	// which is stronger than CascadeType.REMOVE (that only fires on parent delete).
	@Transactional
	@DeleteMapping("/users/{userId}/profile")
	public ResponseEntity<User> removeProfile(@PathVariable Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found: " + userId));

		user.setProfile(null);     // orphaned -> deleted on flush
		userRepository.save(user);
		return ResponseEntity.ok(user);
	}

	// -------- delete a user (demonstrates cascade REMOVE) --------
	// Deleting the user cascades REMOVE to its profile and posts (both parent-owned),
	// and Hibernate auto-clears the user_group join rows. The groups themselves are
	// NOT deleted -- the @ManyToMany deliberately does not cascade REMOVE.
	@Transactional
	@DeleteMapping("/users/{userId}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found: " + userId));

		userRepository.delete(user);
		return ResponseEntity.noContent().build();
	}

	// -------- read helpers that exercise the JOIN queries --------

	/** Members of a group, via the many-to-many JOIN query on UserRepository. */
	@GetMapping("/groups/{groupId}/members")
	public ResponseEntity<List<User>> groupMembers(@PathVariable Long groupId) {
		if (!groupRepository.existsById(groupId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "group not found: " + groupId);
		}
		return ResponseEntity.ok(userRepository.findMembersOfGroup(groupId));
	}

	/** A user's posts, via the derived many-to-one query on PostRepository. */
	@GetMapping("/users/{userId}/posts")
	public ResponseEntity<List<Post>> userPosts(@PathVariable Long userId) {
		if (!userRepository.existsById(userId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found: " + userId);
		}
		return ResponseEntity.ok(postRepository.findByAuthor_UserIdOrderByCreatedAtDesc(userId));
	}
}
