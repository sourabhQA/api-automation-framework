package com.sdet.api.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdet.api.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.LogConfig;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/** Base request spec: URL, headers, timeouts and logging. Tokens are handled in AuthClient. */
public final class SpecApiClient {

    private SpecApiClient() {
    }

    /** A fresh request with no credentials. */
    public static RequestSpecification anonymous() {
        return RestAssured.given().spec(Holder.BASE_SPEC);
    }

    /** Built once, on first use. */
    private static final class Holder {
        private static final RequestSpecification BASE_SPEC = buildBaseSpec();
    }

    private static RequestSpecification buildBaseSpec() {
        int timeoutMs = ConfigManager.httpTimeoutMs();

        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs))
                .logConfig(LogConfig.logConfig()
                        .blacklistHeader("Authorization", "Cookie")
                        .enableLoggingOfRequestAndResponseIfValidationFails())
                .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                        .jackson2ObjectMapperFactory((type, charset) -> new ObjectMapper()
                                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)));

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.baseUrl())
                .setContentType(ContentType.JSON)
                .setAccept("application/json")
                .setConfig(config);

        if (ConfigManager.logAll()) {
            builder.log(LogDetail.ALL);
        }
        return builder.build();
    }
}
