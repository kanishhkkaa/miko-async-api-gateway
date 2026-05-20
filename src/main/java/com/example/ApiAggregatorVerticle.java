package com.example;
import io.vertx.circuitbreaker.CircuitBreaker;
import io.vertx.circuitbreaker.CircuitBreakerOptions;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.CompositeFuture;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.client.WebClient;

public class ApiAggregatorVerticle extends AbstractVerticle {
    private WebClient client;
    private CircuitBreaker circuitBreaker;
    @Override
    public void start(Promise<Void> startPromise) {
        client = WebClient.create(vertx);         // call http client
        circuitBreaker = CircuitBreaker.create(   //initilize circuit breaker
                "api-circuit-breaker",
                vertx,
                new CircuitBreakerOptions()
                        .setMaxFailures(3)
                        .setTimeout(3000)
                        .setResetTimeout(5000)
        );
        Router router = Router.router(vertx);
        router.get("/aggregate").handler(ctx -> {
            Future<String> postFuture = fetchPostTitle();
            Future<String> userFuture = fetchUserName();
            CompositeFuture.all(postFuture, userFuture)     // to call both in parallel
                    .onSuccess(result -> {
                        // to make final combined JSON response as asked in assignment
                        JsonObject response = new JsonObject()
                                .put("post_title", result.resultAt(0))
                                .put("author_name", result.resultAt(1));
                        ctx.response()
                                .putHeader(
                                        "content-type",
                                        "application/json"
                                )
                                .end(response.encodePrettily());
                    })
                    // to manage failures nicely
                    .onFailure(error -> {
                        JsonObject errorResponse = new JsonObject()
                                .put("error", "Failed to fetch API data")
                                .put("message", error.getMessage());
                        ctx.response()
                                .setStatusCode(500)
                                .putHeader(
                                        "content-type",
                                        "application/json"
                                )
                                .end(errorResponse.encodePrettily());
                    });
        });
        vertx.createHttpServer()
                .requestHandler(router)
                .listen(8080)
                .onSuccess(server -> {
                    System.out.println( "Server running on port 8080" );
                    startPromise.complete();
                })
                .onFailure(startPromise::fail);
    }
    private Future<String> fetchPostTitle() {      // to take title from posts API
        String postApi =
                "https://jsonplaceholder.typicode.com/posts/1";
        return circuitBreaker.execute(promise -> {

            client.getAbs(postApi)
                    .send()
                    .onSuccess(response -> {
                        if (response.statusCode() == 200) {
                            String title =
                                    response.bodyAsJsonObject()
                                            .getString("title");
                            promise.complete(title);
                        } else {
                            promise.fail(
                                    "Post API failed with status "
                                            + response.statusCode()
                            );
                        }
                    })
                    .onFailure(promise::fail);
        });
    }
    // to take author name from user's API
    private Future<String> fetchUserName() {
        String userApi =
                "https://jsonplaceholder.typicode.com/users/1";
        return circuitBreaker.execute(promise -> {
            client.getAbs(userApi)
                    .send()
                    .onSuccess(response -> {

                        if (response.statusCode() == 200) {
                            String name = response.bodyAsJsonObject()
                                            .getString("name");
                            promise.complete(name);
                        } else {
                            promise.fail(
                                    "User API failed with status " + response.statusCode()
                            );
                        }
                    })
                    .onFailure(promise::fail);
        });
    }
}