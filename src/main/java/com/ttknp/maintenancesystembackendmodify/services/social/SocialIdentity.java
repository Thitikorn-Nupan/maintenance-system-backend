package com.ttknp.maintenancesystembackendmodify.services.social;

/**
 * Who LINE or Google says somebody is.
 *
 * @param subject        their id there, which never changes
 * @param email          only when it counts as proof that the mailbox is theirs, otherwise null
 * @param suggestedEmail an email that they still have to confirm, or null
 * @param picture        the address of their profile picture, or null
 */
public record SocialIdentity(String provider, String subject, String fullname, String email, String suggestedEmail, String picture) {
}
