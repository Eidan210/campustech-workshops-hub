const userList = document.getElementById("user-list");

async function loadUsers() {
    const users = await apiFetch("/api/users");

    const table = document.createElement("table");
    table.className = "table";

    const header = document.createElement("tr");
    ["Nombre", "Correo", "Rol", "Acciones"].forEach(title => {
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

        const actionsCell = document.createElement("td");
        const editButton = el("button", "btn btn-secondary", "Editar");
        editButton.type = "button";
        editButton.addEventListener("click", () => editUser(user));
        const deleteButton = el("button", "btn btn-danger", "Eliminar");
        deleteButton.type = "button";
        deleteButton.addEventListener("click", () => deleteUser(user));
        actionsCell.append(editButton);
        // An admin cannot delete their own account
        if (user.email !== getSessionUser()?.email) actionsCell.append(deleteButton);
        row.append(actionsCell);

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

// Loads the user into the form; the submit handler sends a PUT because user-id is set
function editUser(user) {
    userIdInput.value = user.id;
    document.getElementById("user-name").value = user.name;
    document.getElementById("user-email").value = user.email;
    document.getElementById("user-role").value = user.role;
    userPassword.value = "";
    userPassword.required = false;
    document.getElementById("user-submit").textContent = "Guardar cambios";
    userCancel.classList.remove("hidden");
    userForm.scrollIntoView({ behavior: "smooth" });
}

async function deleteUser(user) {
    if (!await confirmCancel(`¿Seguro que quieres eliminar a ${user.name}?`, "Sí, eliminar")) return;

    try {
        await apiFetch(`/api/users/${user.id}`, { method: "DELETE" });
        if (userIdInput.value === String(user.id)) resetUserForm();
        showAlert("Usuario eliminado", "success");
        loadUsers();
    } catch (error) {
        showError(error);
    }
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