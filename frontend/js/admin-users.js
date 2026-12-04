const userList = document.getElementById("user-list");

async function loadUsers() {
    const users = await apiFetch("/api/users");

    const table = document.createElement("table");
    table.className = "table";

    const header = document.createElement("tr");
    ["Nombre", "Correo", "Rol"].forEach(title => {
        const th = document.createElement("th");
        th.textContent = title;
        header.append(th);
    });
    table.append(header);

    users.forEach(user => {
        const row = document.createElement("tr");
        [user.name, user.email].forEach(value => {
            const td = document.createElement("td");
            td.textContent = value;
            row.append(td);
        });

        const roleCell = document.createElement("td");
        const roleBadge = document.createElement("span");
        roleBadge.className = `badge ${user.role === "ADMIN" ? "badge-role" : "badge-finished"}`;
        roleBadge.textContent = ROLE_LABELS[user.role] || user.role;
        roleCell.append(roleBadge);
        row.append(roleCell);

        table.append(row);
    });

    userList.replaceChildren(table);
}

const userForm = document.getElementById("user-form");
const userIdInput = document.getElementById("user-id");
const userPassword = document.getElementById("user-password");
const userCancel = document.getElementById("user-cancel");

function resetUserForm() {
    userForm.reset();
    userIdInput.value = "";
    userPassword.required = true;
    document.getElementById("user-submit").textContent = "Registrar usuario";
    userCancel.classList.add("hidden");
}

userCancel.addEventListener("click", resetUserForm);

userForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = userIdInput.value;
    const newUser = {
        name: document.getElementById("user-name").value,
        email: document.getElementById("user-email").value,
        role: document.getElementById("user-role").value
    };
    if (userPassword.value) newUser.password = userPassword.value;

    try {
        await apiFetch(id ? `/api/users/${id}` : "/api/users", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(newUser)
        });
        resetUserForm();
        loadUsers();
    } catch (error) {
        showError(error);
    }
});

const usersTab = document.querySelector('[data-section="admin-users-section"]');

usersTab.addEventListener("click", async () => {
    try {
        await loadUsers();
    } catch (error) {
        showError(error);
    }
});