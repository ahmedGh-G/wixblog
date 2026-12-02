package com.tech.wixblog.identity.user.domain;

import com.tech.wixblog.common.VersionedAudit;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Formula;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * Deliberately {@code @Getter} rather than {@code @Data}: the generated
 * {@code equals}/{@code hashCode}/{@code toString} from {@code @Data} traverse
 * LAZY associations, which fail with {@code LazyInitializationException} under
 * {@code spring.jpa.open-in-view=false}. Equality is bound to the immutable
 * natural key {@link #id} only, for the same reason.
 */
@Table(name = "users",
       uniqueConstraints = {
               @UniqueConstraint(columnNames = "username"),
               @UniqueConstraint(columnNames = "email")
       })
@NoArgsConstructor
@Entity
@Getter
@Setter
public class User extends VersionedAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    @Size(max = 20)
    private String username;
    @NotBlank
    @Size(max = 50)
    @Email
    private String email;
    @NotBlank
    @Size(max = 120)
    private String password;
    /**
     * Lifecycle state of the account. Defaults to {@link UserStatus#ACTIVE} so a
     * row created without an explicit status is usable.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;
    /**
     * When the user last signed in successfully.
     */
    @Column(name = "last_login_at")
    private Instant lastLoginAt;
    /**
     * When the account was deactivated. {@code null} while the account is active
     * or merely suspended.
     */
    @Column(name = "deactivated_at")
    private Instant deactivatedAt;
    /**
     * The roles granted to this user.
     * <p>
     * {@link BatchSize} matters here: a page of users assembles one response per
     * row, and without it each row's role set would be fetched with its own
     * statement. The batch size collapses that into a single query for the whole
     * page, which is where the collection N+1 used to come from.
     */
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "user_roles",
               joinColumns = @JoinColumn(name = "user_id"),
               inverseJoinColumns = @JoinColumn(name = "role_id"))
    @BatchSize(size = 50)
    private Set<Role> roles = new HashSet<>();
    @OneToOne(
            mappedBy = "user",
            fetch = FetchType.LAZY,
            orphanRemoval = true,
            cascade = CascadeType.ALL
    )
    private UserProfile profile;
    /**
     * Counts of accepted follows.
     * <p>
     * These are computed by the database as correlated sub-queries over the
     * {@code follows} table, which is the single source of truth, so the value can
     * never drift out of step with it.
     * <p>
     * The cost is one sub-query per row of the result set, evaluated inside the
     * same statement that fetched the row. That is a database-side cost rather than
     * an extra round trip, so a page of users is still one query. The
     * application-level N+1 that these counters used to sit on came from the lazy
     * {@link #roles} collection being touched once per row while the response was
     * assembled; {@link BatchSize} on that collection is what removes it.
     */
    @Formula("""
            (SELECT COUNT(*)
             FROM follows f
             WHERE f.follower_id = id
             AND f.status = 'ACCEPTED')
            """)
    private long followingCount;
    @Formula("""
            (SELECT COUNT(*)
             FROM follows f
             WHERE f.following_id = id
             AND f.status = 'ACCEPTED')
            """)
    private long followerCount;

    public User (
            String username,
            String email,
            String password
                ) {
        this.username = username;
        this.email = email;
        this.password = password;

    }

    /* ------------------------------------------------------------------ */
    /* Credentials                                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Replaces the stored credential.
     * <p>
     * The argument is the already-encoded password. Encoding belongs to the
     * service layer, which owns the {@code PasswordEncoder}; the entity only
     * refuses to hold a blank credential.
     */
    public void changePassword (String encodedPassword) {
        if (encodedPassword == null || encodedPassword.isBlank()) {
            throw new IllegalArgumentException(
                    "A password is required."
            );
        }
        this.password = encodedPassword;
    }

    /* ------------------------------------------------------------------ */
    /* Lifecycle                                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Temporarily disables the account.
     */
    public void suspend () {
        if (status == UserStatus.DEACTIVATED) {
            throw new IllegalStateException(
                    "A deactivated account cannot be suspended. Reactivate it first."
            );
        }
        if (status == UserStatus.SUSPENDED) {
            throw new IllegalStateException(
                    "The account is already suspended."
            );
        }
        this.status = UserStatus.SUSPENDED;
    }

    /**
     * Returns a suspended or deactivated account to service.
     * <p>
     * This is deliberately an administrator-only operation: a suspended user
     * cannot sign in, so they cannot reach the endpoint that would let them
     * reverse the decision.
     */
    public void reactivate () {
        if (status == UserStatus.ACTIVE) {
            throw new IllegalStateException(
                    "The account is already active."
            );
        }
        this.status = UserStatus.ACTIVE;
        this.deactivatedAt = null;
    }

    /**
     * Closes the account. The row is retained so that the content and review
     * history that point at this user keep their referents.
     */
    public void deactivate () {
        if (status == UserStatus.DEACTIVATED) {
            throw new IllegalStateException(
                    "The account is already deactivated."
            );
        }
        this.status = UserStatus.DEACTIVATED;
        this.deactivatedAt = Instant.now();
    }

    /**
     * Records a successful sign-in.
     */
    public void recordLogin () {
        this.lastLoginAt = Instant.now();
    }

    /**
     * Whether the account may authenticate and be seen by other users.
     */
    public boolean isActive () {
        return status == UserStatus.ACTIVE;
    }
}
