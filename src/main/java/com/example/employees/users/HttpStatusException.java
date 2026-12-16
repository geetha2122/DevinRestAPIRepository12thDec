package com.example.employees.users;

/** Thrown when an upstream API responds with a 4xx or 5xx status. */
public class HttpStatusException extends RuntimeException {

    private final int statusCode;

    public HttpStatusException(String url, int statusCode) {
        super("HTTP " + statusCode + " from " + url);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
