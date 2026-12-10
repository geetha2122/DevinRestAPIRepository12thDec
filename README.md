# Employee Management API

A CRUD REST API built with FastAPI for managing employees, with Pydantic validation and pytest unit tests.

## Setup

```bash
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
```

## Run

```bash
.venv/bin/uvicorn app.main:app --reload
```

## API documentation

Interactive docs are generated automatically:

- Swagger UI: http://localhost:8000/docs
- ReDoc: http://localhost:8000/redoc
- OpenAPI spec: http://localhost:8000/openapi.json

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/employees` | List all employees |
| POST | `/employees` | Add an employee |
| GET | `/employees/{id}` | Retrieve employee details |
| PUT | `/employees/{id}` | Update employee information (partial updates supported) |
| DELETE | `/employees/{id}` | Delete an employee |

### Employee fields

| Field | Type | Validation |
|-------|------|------------|
| name | string | 1–100 characters |
| email | string | Valid email address |
| department | string | 1–100 characters |
| role | string | 1–100 characters |
| salary | number | Greater than 0 |

### Example

```bash
curl -X POST http://localhost:8000/employees \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice Smith", "email": "alice@example.com", "department": "Engineering", "role": "Software Engineer", "salary": 95000}'
```

## Streamlit UI

With the API running, launch the web UI:

```bash
.venv/bin/streamlit run ui.py
```

It opens at http://localhost:8501 and provides tabs to list, add, update, and delete employees. Set the API URL in the sidebar if the backend runs elsewhere.

## Tests

```bash
.venv/bin/pytest -v
```
