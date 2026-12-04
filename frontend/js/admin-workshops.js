// Workshop management (ADMIN): create, edit, change status and see attendees.
// Uses apiFetch (api.js), showError, showAlert, statusLabel (ui.js) and helpers from workshops.js.

const workshopForm = document.querySelector("#workshop-form");
const cancelEditBtn = document.querySelector("#workshop-cancel-edit");
const attendeesModal = document.querySelector("#attendees-modal");

async function loadAdminWorkshops() {
    try {
        const workshops = await apiFetch("/api/workshops");
        renderAdminWorkshops(workshops);
    } catch (error) {
        showError(error);
    }
}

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
        await apiFetch(id ? `/api/workshops/${id}` : "/api/workshops", {
            method: id ? "PUT" : "POST",
            body: JSON.stringify(body)
        });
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
        attendeesModal.classList.remove("hidden");
    } catch (error) {
        showError(error);
    }
}

function closeAttendees() {
    attendeesModal.classList.add("hidden");
}

workshopForm.addEventListener("submit", saveWorkshop);
cancelEditBtn.addEventListener("click", clearForm);
document.querySelector("#attendees-close").addEventListener("click", closeAttendees);
// Clicking the dark background also closes it
attendeesModal.addEventListener("click", (event) => {
    if (event.target === attendeesModal) closeAttendees();
});

document.querySelector('[data-section="admin-workshops-section"]').addEventListener("click", loadAdminWorkshops);
