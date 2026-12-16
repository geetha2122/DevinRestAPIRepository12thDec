package com.example.employees.users;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Fetches users from the JSONPlaceholder and reqres.in public APIs. */
public class UserFetcher {

    public static final String USERS_URL = "https://jsonplaceholder.typicode.com/users";
    public static final String REQRES_USERS_URL = "https://reqres.in/api/users";
    static final Duration TIMEOUT = Duration.ofSeconds(10);

    private static final TypeReference<List<Map<String, Object>>> USER_LIST = new TypeReference<>() { };
    private static final TypeReference<Map<String, Object>> JSON_OBJECT = new TypeReference<>() { };

    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public UserFetcher() {
        this(HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
    }

    public UserFetcher(HttpClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> fetchUsers() {
        return parse(get(USERS_URL, null), USER_LIST);
    }

    /** Fetches every page of reqres.in users; {@code apiKey} is sent as {@code x-api-key} when non-blank. */
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fetchReqresUsers(String apiKey) {
        List<Map<String, Object>> users = new ArrayList<>();
        int page = 1;
        while (true) {
            Map<String, Object> body = parse(get(REQRES_USERS_URL + "?page=" + page, apiKey), JSON_OBJECT);
            users.addAll((List<Map<String, Object>>) body.get("data"));
            int totalPages = ((Number) body.get("total_pages")).intValue();
            if (page >= totalPages) {
                return users;
            }
            page++;
        }
    }

    private String get(String url, String apiKey) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET();
        if (apiKey != null && !apiKey.isBlank()) {
            request.header("x-api-key", apiKey);
        }
        try {
            HttpResponse<String> response = client.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new HttpStatusException(url, response.statusCode());
            }
            return response.body();
        } catch (IOException e) {
            throw new UncheckedIOException("Request to " + url + " failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request to " + url + " was interrupted", e);
        }
    }

    private <T> T parse(String body, TypeReference<T> type) {
        try {
            return mapper.readValue(body, type);
        } catch (JsonProcessingException e) {
            throw new UncheckedIOException("Invalid JSON response", e);
        }
    }
}
