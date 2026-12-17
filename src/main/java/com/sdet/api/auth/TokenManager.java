package com.sdet.api.auth;

import com.sdet.api.client.SpecApiClient;
import com.sdet.api.config.ConfigManager;
import io.restassured.response.Response;

import java.util.Map;

/** Caches the login token and shares it across threads. */
public final class TokenManager {

    private static volatile String token;

    private TokenManager() {
    }

    /** Returns the cached token. Logs in only the first time. */
    public static String getToken() {
        if (token == null) {
            synchronized (TokenManager.class) {
                if (token == null) {   // another thread may have logged in
                    token = fetchToken();
                }
            }
        }
        return token;
    }

    /** Logs in again, unless another thread has already replaced the rejected token. */
    public static synchronized String refresh(String rejectedToken) {
        if (token == null || token.equals(rejectedToken)) {
            token = fetchToken();
        }
        return token;
    }

    /** Forces a fresh login on the next call. */
    public static synchronized void clear() {
        token = null;
    }

    private static String fetchToken() {
        Response response = SpecApiClient.anonymous()
                .body(Map.of(
                        "username", ConfigManager.clientId(),
                        "password", ConfigManager.clientSecret()))
                .post(ConfigManager.authPath());

        if (response.statusCode() != 200) {
            throw new IllegalStateException("Login failed: HTTP " + response.statusCode() + " " + response.asString());
        }

        String newToken = response.jsonPath().getString("token");
        if (newToken == null || newToken.isBlank()) {
            // Restful Booker returns 200 even for bad credentials
            throw new IllegalStateException("Login returned no token: " + response.asString());
        }
        return newToken;
    }
}