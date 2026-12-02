package com.tech.wixblog.identity.user.domain;

/**
 * Who may see a profile.
 * <p>
 * The default is {@link #PUBLIC}: a profile is visible unless its owner has
 * explicitly closed it. A {@link #PRIVATE} profile is not discoverable through
 * user search, and its detail endpoint refuses everyone but the owner and
 * administrators.
 */
public enum ProfileVisibility {

    /**
     * Visible to everyone.
     */
    PUBLIC,

    /**
     * Visible only to the owner and to administrators.
     */
    PRIVATE
}
