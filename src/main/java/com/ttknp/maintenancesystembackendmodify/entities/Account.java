package com.ttknp.maintenancesystembackendmodify.entities;

import java.time.Instant;
import java.util.List;

/**
 * What the Account settings page shows.
 *
 * @param photo        the profile photo as a data url, or null
 * @param pendingEmail the new email that still has to be confirmed, or null
 * @param emailLockedUntil when the email may be changed again, or null when it may be changed now
 * @param hasPassword  whether they can log in with their email and a password
 * @param socials      what else they log in with: line, google
 */
public record Account(User user, String photo, String pendingEmail, Instant emailLockedUntil, boolean hasPassword,
                      List<String> socials) {
}
