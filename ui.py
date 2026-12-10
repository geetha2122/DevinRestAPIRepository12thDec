import httpx
import streamlit as st

st.set_page_config(page_title="Employee Management", page_icon="👥", layout="wide")

st.sidebar.title("Settings")
api_url = st.sidebar.text_input("API URL", "http://localhost:8000").rstrip("/")
client = httpx.Client(base_url=api_url, timeout=10.0)


def api_error(response: httpx.Response) -> None:
    try:
        detail = response.json().get("detail", response.text)
    except Exception:
        detail = response.text
    st.error(f"API error {response.status_code}: {detail}")


st.title("👥 Employee Management")
st.caption(f"Connected to `{api_url}` · [API docs]({api_url}/docs)")

list_tab, add_tab, manage_tab = st.tabs(
    ["📋 Employees", "➕ Add Employee", "✏️ Manage Employee"]
)

with list_tab:
    if st.button("🔄 Refresh"):
        st.rerun()
    try:
        response = client.get("/employees")
        if response.status_code == 200:
            employees = response.json()
            if employees:
                st.dataframe(employees, use_container_width=True, hide_index=True)
                st.success(f"{len(employees)} employee(s)")
            else:
                st.info("No employees yet. Add one in the 'Add Employee' tab.")
        else:
            api_error(response)
    except httpx.RequestError as e:
        st.error(f"Cannot reach API at {api_url}: {e}")

with add_tab:
    with st.form("add_employee", clear_on_submit=True):
        name = st.text_input("Name")
        email = st.text_input("Email")
        col1, col2 = st.columns(2)
        department = col1.text_input("Department")
        role = col2.text_input("Role")
        salary = st.number_input("Salary", min_value=0.01, step=1000.0)
        submitted = st.form_submit_button("Add Employee")

    if submitted:
        payload = {
            "name": name,
            "email": email,
            "department": department,
            "role": role,
            "salary": salary,
        }
        try:
            response = client.post("/employees", json=payload)
            if response.status_code == 201:
                st.success(f"Employee added with ID {response.json()['id']}")
                st.json(response.json())
            else:
                api_error(response)
        except httpx.RequestError as e:
            st.error(f"Cannot reach API at {api_url}: {e}")

with manage_tab:
    try:
        response = client.get("/employees")
        if response.status_code == 200:
            employees = response.json()
        else:
            api_error(response)
            employees = []
    except httpx.RequestError as e:
        st.error(f"Cannot reach API at {api_url}: {e}")
        employees = []

    if not employees:
        st.info("No employees to manage.")
    else:
        options = {f"{e['id']} — {e['name']} ({e['email']})": e for e in employees}
        selected = st.selectbox("Select an employee", list(options.keys()))
        employee = options[selected]
        employee_id = employee["id"]

        st.subheader("Details")
        st.json(employee)

        st.subheader("Update")
        with st.form("update_employee"):
            name = st.text_input("Name", value=employee["name"])
            email = st.text_input("Email", value=employee["email"])
            col1, col2 = st.columns(2)
            department = col1.text_input("Department", value=employee["department"])
            role = col2.text_input("Role", value=employee["role"])
            salary = st.number_input(
                "Salary", min_value=0.01, step=1000.0, value=float(employee["salary"])
            )
            updated = st.form_submit_button("Update Employee")

        if updated:
            payload = {
                "name": name,
                "email": email,
                "department": department,
                "role": role,
                "salary": salary,
            }
            try:
                response = client.put(f"/employees/{employee_id}", json=payload)
                if response.status_code == 200:
                    st.success("Employee updated")
                    st.rerun()
                else:
                    api_error(response)
            except httpx.RequestError as e:
                st.error(f"Cannot reach API at {api_url}: {e}")

        st.subheader("Delete")
        confirm = st.checkbox(f"Confirm deletion of employee {employee_id}")
        if st.button(
            f"🗑️ Delete employee {employee_id}",
            type="primary",
            disabled=not confirm,
        ):
            try:
                response = client.delete(f"/employees/{employee_id}")
                if response.status_code == 204:
                    st.success("Employee deleted")
                    st.rerun()
                else:
                    api_error(response)
            except httpx.RequestError as e:
                st.error(f"Cannot reach API at {api_url}: {e}")
