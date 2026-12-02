package com.tech.wixblog.content.repository;

import com.tech.wixblog.content.domain.Story;
import com.tech.wixblog.content.domain.StoryStatus;
import com.tech.wixblog.identity.user.domain.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stories.
 * <p>
 * Two families of method live here. The owner-facing ones take an author id and
 * return whatever state the story is in. The public ones are named for the
 * {@code PUBLISHED} status and additionally exclude stories written by an account
 * that is suspended or deactivated: a closed account's content is hidden, not
 * deleted.
 * <p>
 * The public methods carry an {@link EntityGraph} for {@code author} and
 * {@code category} because both are {@code LAZY} and both are read while a
 * response is assembled. Without it, a page of twenty stories would issue twenty
 * author queries and twenty category queries.
 */
public interface StoryRepository extends JpaRepository<Story, UUID>, JpaSpecificationExecutor<Story> {

    /* ------------------------------------------------------------------ */
    /* Owner-facing                                                        */
    /* ------------------------------------------------------------------ */

    Optional<Story> findByIdAndAuthor_Id (UUID id, Long authorId);

    Page<Story> findAllByAuthor_Id (Long authorId, Pageable pageable);

    Page<Story> findAllByAuthor_IdAndStatus (Long authorId,
                                             StoryStatus status,
                                             Pageable pageable);

    /* ------------------------------------------------------------------ */
    /* Public                                                              */
    /* ------------------------------------------------------------------ */

    @EntityGraph(attributePaths = {"author", "category"})
    Optional<Story> findBySlugAndStatusAndAuthorStatus (String slug,
                                                        StoryStatus status,
                                                        UserStatus authorStatus);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("""
            SELECT s
            FROM Story s
            WHERE s.status = :status
              AND s.author.status = :authorStatus
            """)
    Page<Story> findAllByStatusAndAuthorStatus (@Param("status") StoryStatus status,
                                                @Param("authorStatus") UserStatus authorStatus,
                                                Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("""
            SELECT s
            FROM Story s
            WHERE s.category.slug = :categorySlug
              AND s.status = :status
              AND s.author.status = :authorStatus
            """)
    Page<Story> findAllByCategorySlugAndStatusAndAuthorStatus (
            @Param("categorySlug") String categorySlug,
            @Param("status") StoryStatus status,
            @Param("authorStatus") UserStatus authorStatus,
            Pageable pageable);

    @EntityGraph(attributePaths = {"author", "category"})
    @Query("""
            SELECT DISTINCT s
            FROM Story s
            JOIN s.tags t
            WHERE t.slug = :tagSlug
              AND s.status = :status
              AND s.author.status = :authorStatus
            """)
    Page<Story> findAllByTagSlugAndStatusAndAuthorStatus (
            @Param("tagSlug") String tagSlug,
            @Param("status") StoryStatus status,
            @Param("authorStatus") UserStatus authorStatus,
            Pageable pageable);

    /**
     * The stories whose scheduled publication time has arrived.
     * <p>
     * Deliberately not restricted to active authors: a story that was approved
     * while its author was active is published when it falls due, and silently
     * dropping it would leave the author's queue stuck. Visibility is enforced by
     * the public queries, not here.
     */
    @Query("""
            SELECT s
            FROM Story s
            WHERE s.status = :status
              AND s.scheduledAt IS NOT NULL
              AND s.scheduledAt <= :now
            ORDER BY s.scheduledAt ASC
            """)
    List<Story> findDueForPublication (@Param("status") StoryStatus status,
                                       @Param("now") Instant now);

    /* ------------------------------------------------------------------ */
    /* Integrity checks                                                    */
    /* ------------------------------------------------------------------ */

    boolean existsBySlug (String slug);

    boolean existsBySlugAndIdNot (String slug, UUID id);

    boolean existsByCoverMediaAssetId (UUID assetId);

    boolean existsByTags_IdAndCategory_Id (UUID tagId, UUID categoryId);

    @Query(
            value = "SELECT EXISTS (SELECT 1 FROM stories WHERE content::text LIKE CONCAT('%', :url, '%'))",
            nativeQuery = true
    )
    boolean existsByContentContainingUrl (@Param("url") String url);

    Page<Story> findAllByStatus (StoryStatus status, Pageable pageable);
}