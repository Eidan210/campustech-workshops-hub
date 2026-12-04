<<<<<<< HEAD
// Workshop management (ADMIN): create, edit, change status and see attendees.
// Uses apiFetch (api.js), showError, showAlert, statusLabel (ui.js) and helpers from workshops.js.

const workshopForm = document.querySelector("#workshop-form");
const cancelEditBtn = document.querySelector("#workshop-cancel-edit");
const attendeesModal = document.querySelector("#attendees-modal");

async function loadAdminWorkshops() {
    try {
        const workshops = await apiFetch("/api/workshops");
        renderAdminWorkshops(workshops);
=======
// Gestión de talleres (ADMIN). Endpoints: GET/POST /api/workshops, PUT /api/workshops/{id},
// PATCH /api/workshops/{id}/status, GET /api/workshops/{id}/enrollments.
// Usa los helpers de workshops.js.

const adminWorkshopList = document.getElementById("admin-workshop-list");
const workshopForm = document.getElementById("workshop-form");
const workshopIdInput = document.getElementById("workshop-id");
const workshopSubmit = document.getElementById("workshop-submit");
const workshopCancelEdit = document.getElementById("workshop-cancel-edit");
const attendeesModal = document.getElementById("attendees-modal");
const attendeesTitle = document.getElementById("attendees-title");
const attendeesList = document.getElementById("attendees-list");

// Guarda los talleres cargados para rellenar el formulario al editar
let adminWorkshops = [];

async function loadAdminWorkshops() {
    try {
        adminWorkshops = await apiFetch("/api/workshops");
        renderAdminWorkshops();
>>>>>>> fix/frontend-endpoints
    } catch (error) {
        showError(error);
    }
}

<<<<<<< HEAD
function renderAdminWorkshops(workshops) {
    const list = document.querySelector("#admin-workshop-list");
    list.replaceChildren();

    if (workshops.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "Todavía no hay talleres creados.";
        list.appendChild(empty);
        return;
    }

    const grid = document.createElement("div");
    grid.className = "card-grid";

    workshops.forEach((w) => {
        const card = document.createElement("article");
        card.className = "card";

        const title = document.createElement("h3");
        title.className = "card-title";
        title.textContent = w.titulo;

        const info = document.createElement("p");
        info.className = "card-meta";
        info.textContent = `Mentor: ${w.mentor} · Cupos libres: ${w.cuposDisponibles} de ${w.maxCapacity}`;

        const date = document.createElement("p");
        date.className = "card-meta";
        date.textContent = `Inicia: ${formatDate(w.startsAt)}`;

        const actions = document.createElement("div");
        actions.className = "card-actions";

        const editBtn = document.createElement("button");
        editBtn.type = "button";
        editBtn.className = "btn btn-secondary";
        editBtn.textContent = "Editar";
        editBtn.addEventListener("click", () => fillForm(w));

        const attendeesBtn = document.createElement("button");
        attendeesBtn.type = "button";
        attendeesBtn.className = "btn btn-secondary";
        attendeesBtn.textContent = "Asistentes";
        attendeesBtn.addEventListener("click", () => showAttendees(w));

        actions.append(editBtn, attendeesBtn);

        // One button per allowed next status; the server sends the list.
        w.siguientesEstados.forEach((nextStatus) => {
            const statusBtn = document.createElement("button");
            statusBtn.type = "button";
            statusBtn.className = nextStatus === "CANCELLED" ? "btn btn-danger" : "btn btn-primary";
            statusBtn.textContent = `Pasar a ${statusLabel(nextStatus)}`;
            statusBtn.addEventListener("click", () => changeStatus(w, nextStatus, statusBtn));
            actions.appendChild(statusBtn);
        });

        card.append(title, createStatusBadge(w.status), info, date, actions);
        grid.appendChild(card);
    });

    list.appendChild(grid);
}

async function changeStatus(workshop, status, button) {
    button.disabled = true;
    try {
        await apiFetch(`/api/workshops/${workshop.id}/status`, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });
        showAlert(`«${workshop.titulo}» ahora está ${statusLabel(status)}.`, "success");
        await loadAdminWorkshops();
    } catch (error) {
        showError(error);
        button.disabled = false;
    }
}

function fillForm(w) {
    document.querySelector("#workshop-id").value = w.id;
    document.querySelector("#workshop-title").value = w.titulo;
    document.querySelector("#workshop-description").value = w.description || "";
    document.querySelector("#workshop-mentor").value = w.mentor;
    document.querySelector("#workshop-category").value = w.category;
    // datetime-local needs "yyyy-MM-ddTHH:mm" (no seconds)
    document.querySelector("#workshop-starts-at").value = w.startsAt.slice(0, 16);
    document.querySelector("#workshop-max-capacity").value = w.maxCapacity;

    document.querySelector("#workshop-submit").textContent = "Guardar cambios";
    cancelEditBtn.classList.remove("hidden");
    workshopForm.scrollIntoView({ behavior: "smooth" });
}

function clearForm() {
    workshopForm.reset();
    document.querySelector("#workshop-id").value = "";
    document.querySelector("#workshop-submit").textContent = "Guardar taller";
    cancelEditBtn.classList.add("hidden");
}

async function saveWorkshop(event) {
    event.preventDefault();

    const id = document.querySelector("#workshop-id").value;
    const body = {
        title: document.querySelector("#workshop-title").value.trim(),
        description: document.querySelector("#workshop-description").value.trim(),
        mentor: document.querySelector("#workshop-mentor").value.trim(),
        category: document.querySelector("#workshop-category").value.trim(),
        startsAt: document.querySelector("#workshop-starts-at").value,
        maxCapacity: Number(document.querySelector("#workshop-max-capacity").value)
    };

    const submitBtn = document.querySelector("#workshop-submit");
    submitBtn.disabled = true;
    try {
        // Empty id means a new workshop (POST); otherwise it is an edit (PUT).
=======
function renderAdminWorkshops() {
    if (adminWorkshops.length === 0) {
        adminWorkshopList.replaceChildren(el("p", "empty-state", "Todavía no hay talleres registrados."));
        return;
    }

    const table = el("table", "table");
    const header = el("tr");
    ["Título", "Inicio", "Cupos", "Estado", "Acciones"].forEach(title => header.append(el("th", "", title)));
    table.append(header);

    adminWorkshops.forEach(workshop => {
        const row = el("tr");
        const statusCell = el("td");
        statusCell.append(statusBadge(workshop.status));

        row.append(
            el("td", "", workshop.titulo),
            el("td", "", formatDate(workshop.startsAt)),
            el("td", "", `${workshop.maxCapacity - workshop.cuposDisponibles}/${workshop.maxCapacity}`),
            statusCell
        );

        const actions = el("td");
        const box = el("div", "card-actions");

        const attendeesButton = el("button", "btn btn-secondary", "Inscritos");
        attendeesButton.type = "button";
        attendeesButton.addEventListener("click", () => showAttendees(workshop));
        box.append(attendeesButton);

        // El backend solo permite editar talleres programados
        if (workshop.status === "SCHEDULED") {
            const editButton = el("button", "btn btn-secondary", "Editar");
            editButton.type = "button";
            editButton.addEventListener("click", () => startEdit(workshop));
            box.append(editButton);
        }

        // Una opción por cada transición válida que informa el backend
        workshop.siguientesEstados.forEach(next => {
            const button = el("button", next === "CANCELLED" ? "btn btn-danger" : "btn btn-primary", statusLabel(next));
            button.type = "button";
            button.addEventListener("click", () => changeStatus(workshop.id, next));
            box.append(button);
        });

        actions.append(box);
        row.append(actions);
        table.append(row);
    });

    adminWorkshopList.replaceChildren(table);
}

function startEdit(workshop) {
    workshopIdInput.value = workshop.id;
    document.getElementById("workshop-title").value = workshop.titulo;
    document.getElementById("workshop-mentor").value = workshop.mentor;
    document.getElementById("workshop-description").value = workshop.description;
    document.getElementById("workshop-category").value = workshop.category;
    document.getElementById("workshop-starts-at").value = workshop.startsAt.slice(0, 16);
    document.getElementById("workshop-max-capacity").value = workshop.maxCapacity;
    workshopSubmit.textContent = "Actualizar taller";
    workshopCancelEdit.classList.remove("hidden");
    workshopForm.scrollIntoView({ behavior: "smooth" });
}

function resetForm() {
    workshopForm.reset();
    workshopIdInput.value = "";
    workshopSubmit.textContent = "Guardar taller";
    workshopCancelEdit.classList.add("hidden");
}

workshopCancelEdit.addEventListener("click", resetForm);

workshopForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const id = workshopIdInput.value;
    const body = {
        title: document.getElementById("workshop-title").value,
        mentor: document.getElementById("workshop-mentor").value,
        description: document.getElementById("workshop-description").value,
        category: document.getElementById("workshop-category").value,
        startsAt: document.getElementById("workshop-starts-at").value,
        maxCapacity: Number(document.getElementById("workshop-max-capacity").value)
    };

    try {
>>>>>>> fix/frontend-endpoints
        await apiFetch(id ? `/api/workshops/${id}` : "/api/workshops", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(body)
        });
<<<<<<< HEAD
        showAlert(id ? "Taller actualizado." : "Taller creado.", "success");
        clearForm();
        await loadAdminWorkshops();
    } catch (error) {
        // showError also lists each invalid field on a 400.
        showError(error);
    } finally {
        submitBtn.disabled = false;
    }
}

async function showAttendees(w) {
    try {
        const attendees = await apiFetch(`/api/workshops/${w.id}/enrollments`);

        document.querySelector("#attendees-title").textContent = `Inscritos en «${w.titulo}»`;

        const list = document.querySelector("#attendees-list");
        list.replaceChildren();

        if (attendees.length === 0) {
            const empty = document.createElement("li");
            empty.textContent = "Nadie se ha inscrito todavía.";
            list.appendChild(empty);
        }

        attendees.forEach((a) => {
            const item = document.createElement("li");
            item.textContent = `${a.userName} · ${a.email} · ${formatDate(a.enrolledAt)}`;
            list.appendChild(item);
        });

        // The modal is a div with the "hidden" class, not a <dialog>.
=======
        showAlert(id ? "Taller actualizado" : "Taller creado", "success");
        resetForm();
        loadAdminWorkshops();
    } catch (error) {
        showError(error);
    }
});

async function changeStatus(id, status) {
    try {
        await apiFetch(`/api/workshops/${id}/status`, {
            method: "PATCH",
            body: JSON.stringify({ status })
        });
        showAlert(`Estado cambiado a "${statusLabel(status)}"`, "success");
        loadAdminWorkshops();
    } catch (error) {
        showError(error);
    }
}

async function showAttendees(workshop) {
    try {
        const attendees = await apiFetch(`/api/workshops/${workshop.id}/enrollments`);
        attendeesTitle.textContent = `Inscritos: ${workshop.titulo}`;

        if (attendees.length === 0) {
            attendeesList.replaceChildren(el("li", "", "Nadie se ha inscrito todavía."));
        } else {
            attendeesList.replaceChildren(...attendees.map(a =>
                el("li", "", `${a.userName} · ${a.email} · ${formatDate(a.enrolledAt)}`)
            ));
        }
>>>>>>> fix/frontend-endpoints
        attendeesModal.classList.remove("hidden");
    } catch (error) {
        showError(error);
    }
}

<<<<<<< HEAD
function closeAttendees() {
    attendeesModal.classList.add("hidden");
}

workshopForm.addEventListener("submit", saveWorkshop);
cancelEditBtn.addEventListener("click", clearForm);
document.querySelector("#attendees-close").addEventListener("click", closeAttendees);
// Clicking the dark background also closes it
attendeesModal.addEventListener("click", (event) => {
    if (event.target === attendeesModal) closeAttendees();
=======
document.getElementById("attendees-close").addEventListener("click", () => {
    attendeesModal.classList.add("hidden");
>>>>>>> fix/frontend-endpoints
});

document.querySelector('[data-section="admin-workshops-section"]').addEventListener("click", loadAdminWorkshops);
