package com.alvinbanerjee.social.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A social-media user.
 *
 * <p>This entity is the OWNING side of the many-to-many User&lt;-&gt;Group relationship
 * (it physically declares the {@code @JoinTable}), and the INVERSE side of the
 * one-to-many User-&gt;Post relationship (Post owns that link via its {@code @JoinColumn}).
 *
 * <p>Table is named {@code social_users} on purpose: {@code USER} is a reserved word in
 * H2/Postgres/etc., so mapping to a bare {@code user} table would need quoting.
 */
@Entity
@Table(name = "social_users")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	@Setter(AccessLevel.NONE)
	private Long userId;

	@Column(nullable = false, unique = true)
	private String username;

	/*
	 * ------------------------------------------------------------------
	 * MANY-TO-MANY : User  <->  Group   (this class is the OWNING side)
	 * ------------------------------------------------------------------
	 * Owning side = the side that carries @JoinTable. Only the owning side's
	 * in-memory state is consulted when Hibernate writes the join rows, so to
	 * link a user and a group we MUST mutate user.groups (see addGroup()).
	 *
	 * fetch = LAZY  -> the default for @ManyToMany anyway; stated explicitly.
	 *                  The groups are only loaded when getGroups() is touched.
	 *
	 * cascade notes (all CascadeType values, so the trade-offs are visible):
	 *   PERSIST  - saving a User also saves brand-new Group instances in the set.  [USED]
	 *   MERGE    - merging a User re-attaches/merges the Groups in the set.         [USED]
	 *   REMOVE   - deliberately NOT used: deleting a user must NOT delete the
	 *              shared Group rows (other users still belong to them). Cascading
	 *              REMOVE across a @ManyToMany is almost always a bug.
	 *   REFRESH  - not used: refreshing a User would re-read all its Groups.
	 *   DETACH   - not used: detaching a User would detach its Groups too.
	 *   ALL      - shorthand for all of the above; avoided here for the REMOVE reason.
	 * NOTE: cascade here only propagates the Group *entities*, never the join-table
	 * rows themselves -- those are always managed automatically by the owning side.
	 *
	 * A Set (not a List) enforces the "all unique" requirement: a user cannot be
	 * added to the same group twice. The composite PK (user_id, group_id) of the
	 * join table enforces the same uniqueness at the database level.
	 */
	@ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
	@JoinTable(
			name = "user_group",
			joinColumns = @JoinColumn(name = "user_id"),
			inverseJoinColumns = @JoinColumn(name = "group_id"))
	private Set<Group> groups = new LinkedHashSet<>();

	/*
	 * ------------------------------------------------------------------
	 * ONE-TO-MANY : User -> Post   (this class is the INVERSE side)
	 * ------------------------------------------------------------------
	 * mappedBy = "author" points at the field on Post that owns the FK. Because
	 * this side is NOT the owner, there is NO @JoinColumn here; the FK column
	 * (author_id) lives on the post table.
	 *
	 * fetch = LAZY -> default for @OneToMany; a user's whole timeline is not
	 *                 dragged in every time we load the user.
	 *
	 * cascade = ALL + orphanRemoval = true:
	 *   PERSIST/MERGE - saving the user saves/updates its posts.
	 *   REMOVE        - deleting the user deletes its posts (they can't outlive
	 *                   their author) -- this IS desirable for an owned child.
	 *   REFRESH/DETACH- follow the parent as part of ALL.
	 *   orphanRemoval - removing a Post from this list also DELETES the row,
	 *                   not just nulls the FK. This is the key difference from
	 *                   plain CascadeType.REMOVE, which only fires on parent delete.
	 */
	@OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Post> posts = new java.util.ArrayList<>();

	/*
	 * ------------------------------------------------------------------
	 * ONE-TO-ONE : User -> UserProfile   (this class is the INVERSE side)
	 * ------------------------------------------------------------------
	 * mappedBy = "user" -> the FK (user_id) lives on UserProfile, the owning side;
	 * there is no @JoinColumn here. But the LIFECYCLE cascade is declared here,
	 * because the User is the parent that owns the profile's existence. This is the
	 * one place cascade is fully exercised, so all types are shown as USED/why:
	 *   PERSIST  - saving a User with a freshly-set profile INSERTs the profile.      [USED]
	 *   MERGE    - saving an updated User MERGEs the profile's changed fields.        [USED]
	 *   REMOVE   - deleting the User DELETEs its profile row (it can't outlive him).  [USED]
	 *   REFRESH  - refreshing the User re-reads the profile from the DB.              [USED, via ALL]
	 *   DETACH   - detaching the User detaches the profile with it.                   [USED, via ALL]
	 *   ALL      - the shorthand actually chosen here, since a profile is a true
	 *              parent-owned child (composition) -- unlike the @ManyToMany, where
	 *              CascadeType.REMOVE would wrongly delete shared groups.
	 * orphanRemoval = true -> setting user.setProfile(null) (or replacing it) DELETEs
	 *   the orphaned profile row while the user survives. This is stronger than
	 *   CascadeType.REMOVE, which only fires when the PARENT is deleted.
	 *
	 * fetch = LAZY -> requested, but note: a nullable inverse (mappedBy) @OneToOne
	 *   cannot be a simple proxy, so without build-time bytecode enhancement
	 *   Hibernate still loads it EAGERly. The owning side (UserProfile.user) is the
	 *   one that reliably honours LAZY.
	 */
	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private UserProfile profile;

	public User(String username) {
		this.username = username;
	}

	/**
	 * Sets (or clears) this user's profile while keeping both sides of the
	 * one-to-one in sync. Passing null unlinks the current profile, which -- thanks
	 * to orphanRemoval -- deletes it on flush. Written by hand so Lombok's class-level
	 * @Setter does not generate a plain, non-syncing setProfile.
	 */
	public void setProfile(UserProfile profile) {
		if (profile == null) {
			if (this.profile != null) {
				this.profile.setUser(null);
			}
		} else {
			profile.setUser(this);
		}
		this.profile = profile;
	}

	/**
	 * Links this user to a group, keeping BOTH in-memory collections in sync.
	 * Syncing both sides matters because the objects may be reused within the
	 * same persistence context/transaction after the write.
	 */
	public void addGroup(Group group) {
		this.groups.add(group);
		group.getUsers().add(this);
	}

	/** Attaches a post to this user and sets the back-reference (the owning FK). */
	public void addPost(Post post) {
		this.posts.add(post);
		post.setAuthor(this);
	}

	/*
	 * NOTE ON @JsonIgnore: this class deliberately does NOT ignore its
	 * collections, so a User serializes WITH its groups and posts (the rich,
	 * aggregate-root view). The recursion is instead cut on the far side --
	 * Group.users and Post.author are @JsonIgnore -- so the object graph stays
	 * acyclic:  User -> groups -> (Group.users cut) and User -> posts -> (Post.author cut).
	 * Alternatives to @JsonIgnore for the same job: @JsonManagedReference/
	 * @JsonBackReference (a matched pair) or @JsonIgnoreProperties("...").
	 */
}
