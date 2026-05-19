package com.example;
import io.vertx.core.Vertx;
import io.vertx.ext.web.client.WebClient;
import io.vertx.junit5.VertxExtension;
import io.vertx.junit5.VertxTestContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(VertxExtension.class)
public class ApiAggregatorTest {
    @BeforeEach       // deploy verticle before each test..
    void deployVerticle(
            Vertx vertx,
            VertxTestContext testContext
    ) {
        vertx.deployVerticle(
                new ApiAggregatorVerticle(),
                testContext.succeedingThenComplete()
        );
    }
    @Test          // verify /aggregate endpoint response..
    void testAggregateEndpoint(
            Vertx vertx,
            VertxTestContext testContext
    ) {
        WebClient client = WebClient.create(vertx);
        client.get(8080,
                        "localhost",
                        "/aggregate")
                .send()
                .onSuccess(response -> {
                    assertEquals(
                            200,
                            response.statusCode()
                    );
                    String body = response.bodyAsString();
                    assertTrue(
                            body.contains("post_title")
                    );
                    assertTrue(
                            body.contains("author_name")
                    );
                    testContext.completeNow();
                })
                .onFailure(testContext::failNow);
    }
}