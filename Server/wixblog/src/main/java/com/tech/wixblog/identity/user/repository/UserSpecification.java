package com.tech.wixblog.identity.user.repository;

import com.tech.wixblog.identity.user.domain.ProfileVisibility;
import com.tech.wixblog.identity.user.domain.Role;
import com.tech.wixblog.identity.user.domain.User;
import com.tech.wixblog.identity.user.domain.UserProfile;
import com.tech.wixblog.identity.user.domain.UserStatus;
import com.tech.wixblog.identity.user.dto.FilterCriteria;
import com.tech.wixblog.identity.user.dto.UserQueryParameters;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    /**
     * Builds the search specification for user profiles.
     *
     * @param params           the free-text and filter criteria
     * @param requesterId      the caller, or {@code null} when anonymous
     * @param requesterIsAdmin whether the caller may see inactive and private
     *                         accounts
     */
    public static Specification<User> buildQuery (UserQueryParameters params,
                                                  Long requesterId,
                                                  boolean requesterIsAdmin) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // The profile is joined once and shared by the text search and the
            // advanced filters, so a single row is never matched twice.
            Join<User, UserProfile> profileJoin = root.join("profile", JoinType.LEFT);

            if (!requesterIsAdmin) {
                // A suspended or deactivated account is invisible to everybody else.
                predicates.add(cb.equal(root.get("status"), UserStatus.ACTIVE));
                // A private profile is not discoverable either.
                predicates.add(cb.or(
                        cb.isNull(profileJoin.get("visibility")),
                        cb.equal(profileJoin.get("visibility"), ProfileVisibility.PUBLIC)
                ));
            }

            // 1. Global search (Username OR Email, FirstName OR LastName)
            if (StringUtils.hasText(params.search())) {
                predicates.add(buildGlobalSearchPredicate(root, cb, profileJoin, params.search()));
            }
            // 2. Advanced Filtering
            if (params.filter() != null) {
                predicates.add(buildAdvancedFilterPredicate(root, cb, profileJoin, params.filter()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate buildGlobalSearchPredicate (Root<User> root,
                                                         CriteriaBuilder cb,
                                                         Join<User, UserProfile> profileJoin,
                                                         String keyword) {
        String pattern = "%" + keyword.toLowerCase() + "%";
        return cb.or(
                cb.like(cb.lower(root.get("username")), pattern),
                cb.like(cb.lower(root.get("email")), pattern),
                cb.like(cb.lower(profileJoin.get("firstName")), pattern),
                cb.like(cb.lower(profileJoin.get("lastName")), pattern)
                    );
    }

    private static Predicate buildAdvancedFilterPredicate (Root<User> root,
                                                           CriteriaBuilder cb,
                                                           Join<User, UserProfile> profileJoin,
                                                           FilterCriteria filters) {
        List<Predicate> filterPredicates = new ArrayList<>();
        // Direct field filtering (Username)
        if (StringUtils.hasText(filters.userName())) {
            filterPredicates.add(cb.equal(root.get("username"), filters.userName()));
        }
        // Direct field filtering (Email)
        if (StringUtils.hasText(filters.email())) {
            filterPredicates.add(cb.equal(root.get("email"), filters.email()));
        }
        // ManyToMany filtering (Roles)
        if (!CollectionUtils.isEmpty(filters.roles())) {
            Join<User, Role> roleJoin = root.join("roles", JoinType.INNER);
            filterPredicates.add(roleJoin.get("name").in(filters.roles()));
        }
        // OneToOne filtering (UserProfile bio)
        if (StringUtils.hasText(filters.bio())) {
            filterPredicates.add(cb.like(cb.lower(profileJoin.get("bio")),
                                         "%" + filters.bio().toLowerCase() + "%"));
        }
        // Direct field filtering (created date range)
        if (filters.createdFrom() != null) {
            java.time.Instant startInstant = filters.createdFrom()
                    .atStartOfDay(java.time.ZoneOffset.UTC)
                    .toInstant();
            filterPredicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startInstant));
        }
        if (filters.createdTo() != null) {
            java.time.Instant endInstant = filters.createdTo()
                    .atTime(java.time.LocalTime.MAX)
                    .atZone(java.time.ZoneOffset.UTC)
                    .toInstant();
            filterPredicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endInstant));
        }
        // Profile filtering (exact birth date match)
        if (filters.dateOfBirth() != null) {
            filterPredicates.add(cb.equal(profileJoin.get("dateOfBirth"), filters.dateOfBirth()));
        }
        return cb.and(filterPredicates.toArray(new Predicate[0]));
    }
}
