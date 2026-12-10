import itertools
import threading
from typing import Optional

from .models import Employee, EmployeeCreate, EmployeeUpdate


class EmployeeStore:
    """Thread-safe in-memory store for employees."""

    def __init__(self) -> None:
        self._employees: dict[int, Employee] = {}
        self._id_counter = itertools.count(1)
        self._lock = threading.Lock()

    def list(self) -> list[Employee]:
        return list(self._employees.values())

    def get(self, employee_id: int) -> Optional[Employee]:
        return self._employees.get(employee_id)

    def create(self, data: EmployeeCreate) -> Employee:
        with self._lock:
            employee = Employee(id=next(self._id_counter), **data.model_dump())
            self._employees[employee.id] = employee
            return employee

    def update(self, employee_id: int, data: EmployeeUpdate) -> Optional[Employee]:
        with self._lock:
            employee = self._employees.get(employee_id)
            if employee is None:
                return None
            updated = employee.model_copy(
                update=data.model_dump(exclude_unset=True)
            )
            self._employees[employee_id] = updated
            return updated

    def delete(self, employee_id: int) -> bool:
        with self._lock:
            return self._employees.pop(employee_id, None) is not None
