from typing import Any, Optional

import httpx
import pytest

from fetch_users import fetch_reqres_users, fetch_users


def make_response(payload: Any, status_code: int = 200) -> httpx.Response:
    request = httpx.Request("GET", "https://example.com")
    return httpx.Response(status_code, json=payload, request=request)


def test_fetch_users_returns_parsed_list(monkeypatch: pytest.MonkeyPatch) -> None:
    payload = [{"id": 1, "name": "Leanne Graham", "email": "Sincere@april.biz"}]
    calls = []

    def fake_get(url: str, **kwargs: Any) -> httpx.Response:
        calls.append((url, kwargs))
        return make_response(payload)

    monkeypatch.setattr(httpx, "get", fake_get)

    users = fetch_users()

    assert users == payload
    assert calls == [("https://jsonplaceholder.typicode.com/users", {"timeout": 10.0})]


def test_fetch_users_raises_on_http_error(monkeypatch: pytest.MonkeyPatch) -> None:
    def fake_get(url: str, **kwargs: Any) -> httpx.Response:
        return make_response({"error": "server error"}, status_code=500)

    monkeypatch.setattr(httpx, "get", fake_get)

    with pytest.raises(httpx.HTTPStatusError):
        fetch_users()


def test_fetch_reqres_users_single_page(monkeypatch: pytest.MonkeyPatch) -> None:
    payload = {
        "page": 1,
        "total_pages": 1,
        "data": [{"id": 1, "first_name": "George", "last_name": "Bluth"}],
    }

    def fake_get(url: str, **kwargs: Any) -> httpx.Response:
        return make_response(payload)

    monkeypatch.setattr(httpx, "get", fake_get)

    assert fetch_reqres_users() == payload["data"]


def test_fetch_reqres_users_paginates(monkeypatch: pytest.MonkeyPatch) -> None:
    pages = {
        1: {"page": 1, "total_pages": 2, "data": [{"id": 1}]},
        2: {"page": 2, "total_pages": 2, "data": [{"id": 2}, {"id": 3}]},
    }
    requested_pages = []

    def fake_get(
        url: str,
        params: Optional[dict] = None,
        headers: Optional[dict] = None,
        **kwargs: Any,
    ) -> httpx.Response:
        requested_pages.append(params["page"])
        return make_response(pages[params["page"]])

    monkeypatch.setattr(httpx, "get", fake_get)

    users = fetch_reqres_users()

    assert users == [{"id": 1}, {"id": 2}, {"id": 3}]
    assert requested_pages == [1, 2]


def test_fetch_reqres_users_sends_api_key_header(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    sent_headers = []

    def fake_get(url: str, headers: Optional[dict] = None, **kwargs: Any) -> httpx.Response:
        sent_headers.append(headers)
        return make_response({"page": 1, "total_pages": 1, "data": []})

    monkeypatch.setattr(httpx, "get", fake_get)

    fetch_reqres_users(api_key="test-key")
    assert sent_headers == [{"x-api-key": "test-key"}]

    sent_headers.clear()
    fetch_reqres_users()
    assert sent_headers == [{}]


def test_fetch_reqres_users_raises_on_http_error(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    def fake_get(url: str, **kwargs: Any) -> httpx.Response:
        return make_response({"error": "unauthorized"}, status_code=401)

    monkeypatch.setattr(httpx, "get", fake_get)

    with pytest.raises(httpx.HTTPStatusError):
        fetch_reqres_users()
