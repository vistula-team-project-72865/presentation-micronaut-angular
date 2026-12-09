package com.example.library;

import io.micronaut.runtime.Micronaut;

/**
 * Entry point. Micronaut starts the HTTP server and creates the beans
 * (controllers, services, repositories) using the dependency-injection metadata
 * that the annotation processors generated at COMPILE time – no classpath scanning
 * and no reflection at startup.
 */
public class Application {

    public static void main(String[] args) {
        Micronaut.run(Application.class, args);
    }
}
