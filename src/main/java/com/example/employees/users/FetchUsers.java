package com.example.employees.users;

import java.util.List;
import java.util.Map;

/** Command-line entry point that prints users from both public APIs. */
public final class FetchUsers {

    private FetchUsers() {
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        UserFetcher fetcher = new UserFetcher();

        List<Map<String, Object>> users = fetcher.fetchUsers();
        System.out.printf("Fetched %d users from JSONPlaceholder:%n%n", users.size());
        for (Map<String, Object> user : users) {
            Map<String, Object> company = (Map<String, Object>) user.get("company");
            System.out.printf("%s: %s (%s) - %s%n",
                    user.get("id"), user.get("name"), user.get("email"), company.get("name"));
        }

        List<Map<String, Object>> reqresUsers = fetcher.fetchReqresUsers(System.getenv("REQRES_API_KEY"));
        System.out.printf("%nFetched %d users from reqres.in:%n%n", reqresUsers.size());
        for (Map<String, Object> user : reqresUsers) {
            System.out.printf("%s: %s %s (%s)%n",
                    user.get("id"), user.get("first_name"), user.get("last_name"), user.get("email"));
        }
    }
}
