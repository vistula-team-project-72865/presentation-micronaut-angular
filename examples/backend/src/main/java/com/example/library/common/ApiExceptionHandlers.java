package com.example.library.common;

import io.micronaut.context.annotation.Replaces;
import io.micronaut.context.annotation.Requires;
import io.micronaut.data.exceptions.DataAccessException;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import io.micronaut.validation.exceptions.ConstraintExceptionHandler;
import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Exception handlers turn Java exceptions into HTTP responses with the {@link ApiError} body.
 * Each handler is a bean: Micronaut finds the handler whose type matches the thrown exception.
 */
public final class ApiExceptionHandlers {

    private ApiExceptionHandlers() {
    }

    /** NotFoundException -> 404 Not Found */
    @Produces
    @Singleton
    @Requires(classes = {NotFoundException.class, ExceptionHandler.class})
    public static class NotFoundHandler implements ExceptionHandler<NotFoundException, HttpResponse<ApiError>> {
        @Override
        public HttpResponse<ApiError> handle(HttpRequest request, NotFoundException e) {
            return HttpResponse.<ApiError>status(HttpStatus.NOT_FOUND)
                    .body(ApiError.of(404, "Not Found", e.getMessage(), request.getPath()));
        }
    }

    /** ConflictException -> 409 Conflict */
    @Produces
    @Singleton
    @Requires(classes = {ConflictException.class, ExceptionHandler.class})
    public static class ConflictHandler implements ExceptionHandler<ConflictException, HttpResponse<ApiError>> {
        @Override
        public HttpResponse<ApiError> handle(HttpRequest request, ConflictException e) {
            return HttpResponse.<ApiError>status(HttpStatus.CONFLICT)
                    .body(ApiError.of(409, "Conflict", e.getMessage(), request.getPath()));
        }
    }

    /**
     * Safety net: a database constraint was violated (e.g. UNIQUE isbn when two requests race,
     * or a foreign key). The services check these rules first, so this should be rare.
     */
    @Produces
    @Singleton
    @Requires(classes = {DataAccessException.class, ExceptionHandler.class})
    public static class DataAccessHandler implements ExceptionHandler<DataAccessException, HttpResponse<ApiError>> {
        @Override
        public HttpResponse<ApiError> handle(HttpRequest request, DataAccessException e) {
            return HttpResponse.<ApiError>status(HttpStatus.CONFLICT)
                    .body(ApiError.of(409, "Conflict",
                            "The request violates a database constraint", request.getPath()));
        }
    }

    /**
     * Bean Validation failed (@NotBlank, @Size, ...) -> 400 Bad Request with one message per field.
     * {@code @Replaces} swaps Micronaut's default validation handler for ours, so all errors share one format.
     */
    @Produces
    @Singleton
    @Replaces(ConstraintExceptionHandler.class)
    @Requires(classes = {ConstraintViolationException.class, ExceptionHandler.class})
    public static class ValidationHandler implements ExceptionHandler<ConstraintViolationException, HttpResponse<ApiError>> {
        @Override
        public HttpResponse<ApiError> handle(HttpRequest request, ConstraintViolationException e) {
            Map<String, String> fields = new LinkedHashMap<>();
            for (ConstraintViolation<?> v : e.getConstraintViolations()) {
                fields.put(lastNode(v.getPropertyPath().toString()), v.getMessage());
            }
            ApiError body = new ApiError(400, "Bad Request", "Validation failed",
                    request.getPath(), Instant.now(), fields);
            return HttpResponse.<ApiError>status(HttpStatus.BAD_REQUEST).body(body);
        }

        // "create.request.title" -> "title"
        private static String lastNode(String path) {
            int dot = path.lastIndexOf('.');
            return dot >= 0 ? path.substring(dot + 1) : path;
        }
    }
}
