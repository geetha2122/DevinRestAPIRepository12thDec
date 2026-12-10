import pytest
from fastapi.testclient import TestClient

from app.main import app
from app.store import EmployeeStore

VALID_EMPLOYEE = {
    "name": "Alice Smith",
    "email": "alice@example.com",
    "department": "Engineering",
    "role": "Software Engineer",
    "salary": 95000.0,
}


@pytest.fixture()
def client():
    # Give each test a fresh store so results don't depend on test order.
    import app.main as main_module

    main_module.store = EmployeeStore()
    return TestClient(app)


def create_employee(client: TestClient, **overrides) -> dict:
    payload = {**VALID_EMPLOYEE, **overrides}
    response = client.post("/employees", json=payload)
    assert response.status_code == 201
    return response.json()


def test_root(client):
    response = client.get("/")
    assert response.status_code == 200
    assert response.json()["docs"] == "/docs"


def test_create_employee(client):
    employee = create_employee(client)
    assert employee["id"] == 1
    assert employee["name"] == VALID_EMPLOYEE["name"]
    assert employee["email"] == VALID_EMPLOYEE["email"]


def test_list_employees(client):
    create_employee(client)
    create_employee(client, name="Bob Jones", email="bob@example.com")

    response = client.get("/employees")
    assert response.status_code == 200
    employees = response.json()
    assert len(employees) == 2
    assert employees[0]["name"] == "Alice Smith"
    assert employees[1]["name"] == "Bob Jones"


def test_get_employee(client):
    created = create_employee(client)
    response = client.get(f"/employees/{created['id']}")
    assert response.status_code == 200
    assert response.json() == created


def test_get_employee_not_found(client):
    response = client.get("/employees/999")
    assert response.status_code == 404
    assert "not found" in response.json()["detail"]


def test_update_employee(client):
    created = create_employee(client)
    response = client.put(
        f"/employees/{created['id']}",
        json={"role": "Senior Engineer", "salary": 120000.0},
    )
    assert response.status_code == 200
    updated = response.json()
    assert updated["role"] == "Senior Engineer"
    assert updated["salary"] == 120000.0
    assert updated["name"] == created["name"]


def test_update_employee_not_found(client):
    response = client.put("/employees/999", json={"name": "Nobody"})
    assert response.status_code == 404


def test_delete_employee(client):
    created = create_employee(client)
    response = client.delete(f"/employees/{created['id']}")
    assert response.status_code == 204
    assert client.get(f"/employees/{created['id']}").status_code == 404


def test_delete_employee_not_found(client):
    response = client.delete("/employees/999")
    assert response.status_code == 404


@pytest.mark.parametrize(
    "payload,expected_field",
    [
        ({"email": "not-an-email"}, "email"),
        ({"salary": 0}, "salary"),
        ({"salary": -500}, "salary"),
        ({"name": ""}, "name"),
        ({"department": ""}, "department"),
    ],
)
def test_create_employee_validation(client, payload, expected_field):
    response = client.post("/employees", json={**VALID_EMPLOYEE, **payload})
    assert response.status_code == 422
    fields = [err["loc"][-1] for err in response.json()["detail"]]
    assert expected_field in fields


def test_create_employee_missing_field(client):
    payload = {k: v for k, v in VALID_EMPLOYEE.items() if k != "email"}
    response = client.post("/employees", json=payload)
    assert response.status_code == 422


def test_openapi_documentation_generated(client):
    spec = client.get("/openapi.json").json()
    assert spec["info"]["title"] == "Employee Management API"
    assert "/employees" in spec["paths"]
    assert "/employees/{employee_id}" in spec["paths"]
    assert client.get("/docs").status_code == 200
