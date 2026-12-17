package com.sdet.api.services;

import com.sdet.api.auth.AuthClient;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.function.Supplier;

/** Create, get, update and delete for any API. T is the model it sends. */
public class CrudApi<T> {

    private final String path;
    private final Supplier<RequestSpecification> request;

    public CrudApi(String path) {
        this(path, AuthClient::authed);
    }

    private CrudApi(String path, Supplier<RequestSpecification> request) {
        this.path = path;
        this.request = request;
    }

    /** Same API, but with a token the test chose. null = no token. */
    public CrudApi<T> withToken(String token) {
        return new CrudApi<>(path, () -> AuthClient.withToken(token));
    }

    public Response create(T body) {
        return request.get().body(body).post(path);
    }

    public Response get(Object id) {
        return request.get().get(path + "/{id}", id);
    }

    public Response update(Object id, T body) {
        return request.get().body(body).put(path + "/{id}", id);
    }

    public Response delete(Object id) {
        return request.get().delete(path + "/{id}", id);
    }
}
