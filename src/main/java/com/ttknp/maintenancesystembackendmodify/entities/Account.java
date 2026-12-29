package com.ttknp.maintenancesystembackendmodify.entities;

import java.time.Instant;

/**
 * What the Account settings page shows.
 *
 * @param photo        the profile photo as a data url, or null
 * @param pendingEmail the new email that still has to be confirmed, or null
 * @param emailLockedUntil when the email may be changed again, or null when it may be changed now
 */
public record Account(User user, String photo, String pendingEmail, Instant emailLockedUntil) {
}
