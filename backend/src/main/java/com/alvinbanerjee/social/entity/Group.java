package com.alvinbanerjee.social.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A group users can belong to.
 *
 * <p>This is the INVERSE side of the many-to-many User&lt;-&gt;Group relationship:
 * it carries {@code mappedBy = "groups"} and therefore NO {@code @JoinTable}.
 * The join table {@code user_group} is declared once, on {@link User}.
 *
 * <p>Table named {@code social_groups} because {@code GROUP} is a reserved SQL word.
 */
@Entity
@Table(name = "social_groups")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Group {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	@Setter(AccessLevel.NONE)
	private Long groupId;

	@Column(nullable = false, unique = true)
	private String groupName;

	/*
	 * ------------------------------------------------------------------
	 * MANY-TO-MANY : Group <-> User   (this class is the INVERSE side)
	 * ------------------------------------------------------------------
	 * mappedBy = "groups" -> "the mapping already lives on User.groups; do not
	 * create a second join table, just read the same one from the other direction".
	 * Because this side is not the owner, adding a user to group.users alone would
	 * NOT be persisted -- the write must go through User.groups (the owning side).
	 *
	 * fetch = LAZY -> default for @ManyToMany; a group's membership list is only
	 *                 materialised when getUsers() is accessed.
	 *
	 * cascade: intentionally NONE on the inverse side. Cascade is normally
	 * configured on the owning side. For completeness, the same catalogue applies
	 * as on User.groups (PERSIST, MERGE, REMOVE, REFRESH, DETACH, ALL); none is
	 * wanted here because a group must never delete/alter its members.
	 *
	 * @JsonIgnore -> THIS is where the User<->Group JSON cycle is broken. A Group
	 * serializes as {groupId, groupName} without expanding its members, so
	 * User -> groups -> Group stops cleanly. To view members, use the dedicated
	 * "members" endpoint backed by a repository JOIN query instead.
	 */
	@ManyToMany(mappedBy = "groups", fetch = FetchType.LAZY)
	@JsonIgnore
	private Set<User> users = new LinkedHashSet<>();

	public Group(String groupName) {
		this.groupName = groupName;
	}
}
