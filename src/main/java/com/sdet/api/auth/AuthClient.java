package com.sdet.api.auth;

import com.sdet.api.client.SpecApiClient;
import io.restassured.specification.RequestSpecification;

/** Requests that carry a token. The only place that knows how a token is sent. */
public final class AuthClient {

    private AuthClient() {
    }

    /** Uses the framework's token and refreshes it if it is rejected. */
    public static RequestSpecification authed() {
        return SpecApiClient.anonymous().filter(new AuthFilter());
    }

    /** Uses the token the test chose, with no refresh. null = no token. */
    public static RequestSpecification withToken(String token) {
        RequestSpecification request = SpecApiClient.anonymous();
        return token == null ? request : request.header("Cookie", cookieFor(token));
    }

    static String cookieFor(String token) {
        return "token=" + token;
    }
}
