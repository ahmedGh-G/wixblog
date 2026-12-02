package com.tech.wixblog.identity.user.domain;

/**
 * Lifecycle state of a user account.
 * <p>
 * Every account starts {@link #ACTIVE}. The other two states are entered only by an
 * administrator, and only an administrator can leave them: a user cannot
 * reactivate themselves by signing in, because a suspended or deactivated account
 * is not allowed to authenticate at all.
 */
public enum UserStatus {

    /**
     * The account is fully operational.
     */
    ACTIVE,

    /**
     * The account is temporarily disabled. The user cannot sign in, and their
     * content is hidden from public reads. The account and its content are intact,
     * so an administrator can restore it.
     */
    SUSPENDED,

    /**
     * The account has been closed. The user cannot sign in, and their content is
     * hidden from public reads. The row itself is retained so that the audit trail
     * (stories, comments, reviews) keeps its referents.
     */
    DEACTIVATED
}
