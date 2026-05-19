package com.example;
import io.vertx.core.AbstractVerticle;
import io.vertx.core.CompositeFuture;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.client.WebClient;

public class ApiAggregatorVerticle extends AbstractVerticle {
    private WebClient client;
    @Override
    public void start(Promise<Void> startPromise) {
        client = WebClient.create(vertx);      // create HTTP clients..
        Router router = Router.router(vertx);
        router.get("/aggregate").handler(ctx -> {   // its API endpoint for aggregation
            Future<String> postFuture = fetchPostTitle();
            Future<String> userFuture = fetchUserName();
            CompositeFuture.all(postFuture, userFuture)        // execute both the API calls in parallel as mentioned in assignment

                    .onSuccess(result -> {
                        JsonObject response = new JsonObject()           // make the final combined json response
                                .put("post_title", result.resultAt(0))
                                .put("author_name", result.resultAt(1));
                        ctx.response()
                                .putHeader(
                                        "content-type",
                                        "application/json"
                                )
                                .end(response.encodePrettily());
                    })
                    .onFailure(error -> {   // manage API failure nicely..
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
        vertx.createHttpServer()                 // start Vert.x server
                .requestHandler(router)
                .listen(8080)

                .onSuccess(server -> {
                    System.out.println(
                            "Server running on port 8080"
                    );
                    startPromise.complete();
                })
                .onFailure(startPromise::fail);
    }
    private Future<String> fetchPostTitle() {
        String postApi =  "https://jsonplaceholder.typicode.com/posts/1";
        return client.getAbs(postApi)
                .send()
                .map(response -> {
                    if (response.statusCode() == 200) {
                        return response.bodyAsJsonObject()
                                .getString("title");
                    }
                    throw new RuntimeException(
                            "Post API failed with status: "
                                    + response.statusCode()
                    );
                });
    }
    private Future<String> fetchUserName() {

        String userApi =
                "https://jsonplaceholder.typicode.com/users/1";
        return client.getAbs(userApi)
                .send()

                .map(response -> {
                    if (response.statusCode() == 200) {
                                return response.bodyAsJsonObject()
                                              .getString("name");
                    }
                    throw new RuntimeException(
                            "User API failed with status: " + response.statusCode()
                    );
                });
    }
}