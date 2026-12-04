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
    } catch (error) {
        showError(error);
    }
}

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
        await apiFetch(id ? `/api/workshops/${id}` : "/api/workshops", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(body)
        });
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
        attendeesModal.classList.remove("hidden");
    } catch (error) {
        showError(error);
    }
}

document.getElementById("attendees-close").addEventListener("click", () => {
    attendeesModal.classList.add("hidden");
});

document.querySelector('[data-section="admin-workshops-section"]').addEventListener("click", loadAdminWorkshops);
