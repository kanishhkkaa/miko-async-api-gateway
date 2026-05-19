package com.example;
import io.vertx.core.Vertx;
public class Main {
    public static void main(String[] args) {
        Vertx vertx = Vertx.vertx();         // create vert.x instance
        vertx.deployVerticle(new ApiAggregatorVerticle(), result -> {
            if (result.succeeded()) {
                System.out.println("Server started successfully");
            } else {
                System.err.println(
                        "Could not start server: "
                                + result.cause().getMessage()
                );
            }
        });
    }
}