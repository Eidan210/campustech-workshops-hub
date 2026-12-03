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
        [user.name, user.email, user.role].forEach(value => {
            const td = document.createElement("td");
            td.textContent = value;
            row.append(td);
        });
        table.append(row);
    });

    userList.replaceChildren(table);
}

const userForm = document.getElementById("user-form");

userForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const newUser = {
        name: document.getElementById("user-name").value,
        email: document.getElementById("user-email").value,
        password: document.getElementById("user-password").value,
        role: document.getElementById("user-role").value
    };

    try {
        await apiFetch("/api/users", {
            method: "POST",
            body: JSON.stringify(newUser)
        });
        userForm.reset();
        loadUsers();
    } catch (error) {
        alert(error.message);
    }
});

const usersTab = document.querySelector('[data-section="admin-users-section"]');

usersTab.addEventListener("click", async () => {
    try {
        await loadUsers();
    } catch (error) {
        alert(error.message);
    }
});