package com.sdet.api.auth;

import com.sdet.api.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import io.restassured.specification.RequestSpecification;

/** Adds the token to a request. If it is rejected, gets a new token and tries again. */
public class AuthFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {

        String token = TokenManager.getToken();
        request.replaceHeader("Cookie", AuthClient.cookieFor(token));
        Response response = context.next(request, responseSpec);

        int maxRetries = ConfigManager.authMaxRetries();
        for (int i = 0; i < maxRetries && isAuthFailure(response); i++) {
            token = TokenManager.refresh(token);
            request.replaceHeader("Cookie", AuthClient.cookieFor(token));
            response = resend(request);
        }
        return response;
    }

    /** Restful Booker sends 403 for a bad token. Most other APIs send 401. */
    private static boolean isAuthFailure(Response response) {
        return response.statusCode() == 401 || response.statusCode() == 403;
    }

    /** context.next() works only once, so a retry has to be a new request. */
    private static Response resend(FilterableRequestSpecification original) {
        RequestSpecification copy = RestAssured.given()
                .config(original.getConfig())
                .urlEncodingEnabled(false)          // the URL is already encoded
                .headers(original.getHeaders());

        Object body = original.getBody();
        if (body != null) {
            copy.body(body);
        }
        return copy.request(original.getMethod(), original.getURI());
    }
}