package com.example.employees.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserFetcherTest {

    private final List<HttpRequest> requests = new ArrayList<>();
    private HttpClient client;
    private UserFetcher fetcher;

    @BeforeEach
    void setUp() {
        client = mock(HttpClient.class);
        fetcher = new UserFetcher(client);
    }

    @SuppressWarnings("unchecked")
    private void respondWith(Map<String, String> bodiesByUrl, int statusCode) throws Exception {
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenAnswer(invocation -> {
            HttpRequest request = invocation.getArgument(0);
            requests.add(request);
            HttpResponse<String> response = mock(HttpResponse.class);
            when(response.statusCode()).thenReturn(statusCode);
            when(response.body()).thenReturn(bodiesByUrl.get(request.uri().toString()));
            return response;
        });
    }

    @Test
    void fetchUsersReturnsParsedList() throws Exception {
        respondWith(Map.of(UserFetcher.USERS_URL,
                "[{\"id\": 1, \"name\": \"Leanne Graham\", \"email\": \"Sincere@april.biz\"}]"), 200);

        List<Map<String, Object>> users = fetcher.fetchUsers();

        assertThat(users).containsExactly(Map.of("id", 1, "name", "Leanne Graham", "email", "Sincere@april.biz"));
        assertThat(requests).hasSize(1);
        assertThat(requests.get(0).uri().toString()).isEqualTo(UserFetcher.USERS_URL);
        assertThat(requests.get(0).timeout()).contains(UserFetcher.TIMEOUT);
    }

    @Test
    void fetchUsersRaisesOnHttpError() throws Exception {
        respondWith(Map.of(UserFetcher.USERS_URL, "{\"error\": \"server error\"}"), 500);

        assertThatThrownBy(() -> fetcher.fetchUsers())
                .isInstanceOf(HttpStatusException.class)
                .extracting("statusCode").isEqualTo(500);
    }

    @Test
    void fetchUsersWrapsIoErrors() throws Exception {
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("boom"));

        assertThatThrownBy(() -> fetcher.fetchUsers()).isInstanceOf(java.io.UncheckedIOException.class);
    }

    @Test
    void fetchReqresUsersSinglePage() throws Exception {
        respondWith(Map.of(UserFetcher.REQRES_USERS_URL + "?page=1",
                "{\"page\": 1, \"total_pages\": 1, \"data\": [{\"id\": 1, \"first_name\": \"George\"}]}"), 200);

        assertThat(fetcher.fetchReqresUsers(null)).containsExactly(Map.of("id", 1, "first_name", "George"));
    }

    @Test
    void fetchReqresUsersPaginates() throws Exception {
        respondWith(Map.of(
                UserFetcher.REQRES_USERS_URL + "?page=1",
                "{\"page\": 1, \"total_pages\": 2, \"data\": [{\"id\": 1}]}",
                UserFetcher.REQRES_USERS_URL + "?page=2",
                "{\"page\": 2, \"total_pages\": 2, \"data\": [{\"id\": 2}, {\"id\": 3}]}"), 200);

        List<Map<String, Object>> users = fetcher.fetchReqresUsers(null);

        assertThat(users).containsExactly(Map.of("id", 1), Map.of("id", 2), Map.of("id", 3));
        assertThat(requests).extracting(r -> r.uri().getQuery()).containsExactly("page=1", "page=2");
    }

    @Test
    void fetchReqresUsersSendsApiKeyHeader() throws Exception {
        respondWith(Map.of(UserFetcher.REQRES_USERS_URL + "?page=1",
                "{\"page\": 1, \"total_pages\": 1, \"data\": []}"), 200);

        fetcher.fetchReqresUsers("test-key");
        assertThat(requests.get(0).headers().firstValue("x-api-key")).isEqualTo(Optional.of("test-key"));

        requests.clear();
        fetcher.fetchReqresUsers(null);
        assertThat(requests.get(0).headers().firstValue("x-api-key")).isEmpty();
    }

    @Test
    void fetchReqresUsersRaisesOnHttpError() throws Exception {
        respondWith(Map.of(UserFetcher.REQRES_USERS_URL + "?page=1", "{\"error\": \"unauthorized\"}"), 401);

        assertThatThrownBy(() -> fetcher.fetchReqresUsers(null))
                .isInstanceOf(HttpStatusException.class)
                .extracting("statusCode").isEqualTo(401);
    }
}
