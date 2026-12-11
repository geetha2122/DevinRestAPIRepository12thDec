"""Fetch users from the JSONPlaceholder and reqres.in public APIs."""

import os
from typing import Optional

import httpx

USERS_URL = "https://jsonplaceholder.typicode.com/users"
REQRES_USERS_URL = "https://reqres.in/api/users"


def fetch_users() -> list[dict]:
    response = httpx.get(USERS_URL, timeout=10.0)
    response.raise_for_status()
    return response.json()


def fetch_reqres_users(api_key: Optional[str] = None) -> list[dict]:
    headers = {"x-api-key": api_key} if api_key else {}
    users: list[dict] = []
    page = 1
    while True:
        response = httpx.get(
            REQRES_USERS_URL,
            params={"page": page},
            headers=headers,
            timeout=10.0,
        )
        response.raise_for_status()
        body = response.json()
        users.extend(body["data"])
        if page >= body["total_pages"]:
            return users
        page += 1


def main() -> None:
    users = fetch_users()
    print(f"Fetched {len(users)} users from JSONPlaceholder:\n")
    for user in users:
        print(f"{user['id']}: {user['name']} ({user['email']}) - {user['company']['name']}")

    reqres_users = fetch_reqres_users(api_key=os.environ.get("REQRES_API_KEY"))
    print(f"\nFetched {len(reqres_users)} users from reqres.in:\n")
    for user in reqres_users:
        print(f"{user['id']}: {user['first_name']} {user['last_name']} ({user['email']})")


if __name__ == "__main__":
    main()
