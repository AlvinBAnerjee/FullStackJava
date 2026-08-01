package com.alvinbanerjee.social.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A one-to-one profile owned by a {@link User}.
 *
 * <p>This is the OWNING side of the User&lt;-&gt;UserProfile one-to-one: it holds the
 * FK column via {@code @JoinColumn(name = "user_id")}. The inverse side is
 * {@code User.profile} ({@code mappedBy = "user"}), which is where the lifecycle
 * cascade lives -- so the profile is a genuine parent-owned child and CascadeType.ALL
 * + orphanRemoval are actually justified here (contrast the many-to-many, where
 * cascading REMOVE would be a bug).
 */
@Entity
@Table(name = "social_user_profiles")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserProfile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	@Setter(AccessLevel.NONE)
	private Long profileId;

	private String displayName;

	@Column(length = 500)
	private String bio;

	/*
	 * ------------------------------------------------------------------
	 * ONE-TO-ONE : UserProfile -> User   (this class is the OWNING side)
	 * ------------------------------------------------------------------
	 * @JoinColumn(name = "user_id", unique = true) -> the FK lives on
	 * social_user_profiles; unique = true enforces "at most one profile per user"
	 * at the database level (this is what makes it one-to-one and not many-to-one).
	 *
	 * fetch = LAZY -> OVERRIDE of the @OneToOne default (EAGER). On the OWNING side
	 *                 with optional = false, Hibernate can honour LAZY with a proxy.
	 *                 (The inverse side User.profile is harder to make truly lazy --
	 *                 see the note there.)
	 *
	 * cascade: NONE here. The child must not cascade back onto its parent User --
	 * same catalogue as elsewhere (PERSIST, MERGE, REMOVE, REFRESH, DETACH, ALL),
	 * all intentionally absent on the child side. The cascade that matters lives on
	 * User.profile.
	 *
	 * @JsonIgnore -> breaks the User<->UserProfile JSON cycle from this end, so a
	 * profile serialises as {profileId, displayName, bio} without recursing into
	 * its owner.
	 */
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", unique = true, nullable = false)
	@JsonIgnore
	private User user;

	public UserProfile(String displayName, String bio) {
		this.displayName = displayName;
		this.bio = bio;
	}
}
