package com.alvinbanerjee.social.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * A post written by a {@link User}.
 *
 * <p>This is the OWNING side of the User-&gt;Post one-to-many relationship: it holds
 * the foreign-key column via {@code @JoinColumn(name = "author_id")}. The matching
 * inverse side is {@code User.posts} with {@code mappedBy = "author"}.
 */
@Entity
@Table(name = "social_posts")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Post {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@EqualsAndHashCode.Include
	@Setter(AccessLevel.NONE)
	private Long postId;

	@Column(nullable = false, length = 1000)
	private String content;

	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	/*
	 * ------------------------------------------------------------------
	 * MANY-TO-ONE : Post -> User (author)   (this class is the OWNING side)
	 * ------------------------------------------------------------------
	 * @JoinColumn(name = "author_id") -> the FK column physically lives on the
	 * social_posts table. This is the owner of the relationship; setting
	 * post.author is what actually persists the link.
	 *
	 * fetch = LAZY -> OVERRIDE of the default. @ManyToOne defaults to EAGER, which
	 *                 would load the author on every post fetch (and can trigger
	 *                 N+1 selects when listing posts). LAZY defers it. (A LAZY
	 *                 @ManyToOne is backed by a proxy of the parent.)
	 *
	 * optional = false -> every post must have an author (NOT NULL FK).
	 *
	 * cascade: NONE, deliberately. A child must never cascade operations onto its
	 * parent. For the record, the full catalogue and why each is wrong here:
	 *   PERSIST - would try to insert the author when saving a post (author should
	 *             already exist; we look it up first).
	 *   MERGE   - would merge the author graph -- not our job from the child.
	 *   REMOVE  - deleting a post must NEVER delete its author. This is the classic
	 *             dangerous cascade to avoid on a @ManyToOne.
	 *   REFRESH / DETACH - would drag the parent along; unnecessary.
	 *   ALL     - all of the above; never put ALL on the many-to-one/child side.
	 *
	 * @JsonIgnore -> breaks the User<->Post JSON cycle from this end, so a Post
	 * serializes as {postId, content, createdAt} and User -> posts -> Post stops
	 * without recursing back into the author.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	@JsonIgnore
	private User author;

	public Post(String content, User author) {
		this.content = content;
		this.author = author;
		this.createdAt = Instant.now();
	}
}
