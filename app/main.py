from fastapi import FastAPI, HTTPException, status

from .models import Employee, EmployeeCreate, EmployeeUpdate
from .store import EmployeeStore

app = FastAPI(
    title="Employee Management API",
    description="A CRUD REST API for managing employees.",
    version="1.0.0",
)
store = EmployeeStore()


@app.get("/")
def root() -> dict:
    return {"message": "Employee Management API", "docs": "/docs"}


@app.get("/employees", response_model=list[Employee])
def list_employees() -> list[Employee]:
    return store.list()


@app.post(
    "/employees",
    response_model=Employee,
    status_code=status.HTTP_201_CREATED,
)
def create_employee(employee: EmployeeCreate) -> Employee:
    return store.create(employee)


@app.get("/employees/{employee_id}", response_model=Employee)
def get_employee(employee_id: int) -> Employee:
    employee = store.get(employee_id)
    if employee is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Employee {employee_id} not found",
        )
    return employee


@app.put("/employees/{employee_id}", response_model=Employee)
def update_employee(employee_id: int, data: EmployeeUpdate) -> Employee:
    employee = store.update(employee_id, data)
    if employee is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Employee {employee_id} not found",
        )
    return employee


@app.delete("/employees/{employee_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_employee(employee_id: int) -> None:
    if not store.delete(employee_id):
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"Employee {employee_id} not found",
        )
