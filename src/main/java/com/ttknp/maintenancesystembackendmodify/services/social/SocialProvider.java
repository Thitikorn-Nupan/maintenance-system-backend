package com.ttknp.maintenancesystembackendmodify.services.social;

import java.util.List;

/**
 * One of the services that people log in with.
 *
 * @param issuers     who the id token may come from
 * @param redirectUri where people come back to, exactly as it is registered with the provider
 */
public record SocialProvider(String name, String title, String authorizeUrl, String tokenUrl, List<String> issuers, String scope, String redirectUri,
                             String clientId, String clientSecret) {

    public boolean isSetUp() {
        return !clientId.isBlank() && !clientSecret.isBlank();
    }

    @Override
    public String toString() {
        return name; // the secret is not for the log
    }

}
