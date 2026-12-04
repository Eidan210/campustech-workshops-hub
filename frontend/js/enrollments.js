<<<<<<< HEAD
// My enrollments: lists the USER's enrollments and lets them cancel.
// Uses apiFetch (api.js), showError and showAlert (ui.js), and loadWorkshops (workshops.js).

const ENROLLMENT_STATUS_LABELS = {
=======
// Mis inscripciones. Endpoints: GET /api/enrollments/my,
// DELETE /api/workshops/{id}/enroll. Usa los helpers de workshops.js.

const enrollmentList = document.getElementById("enrollment-list");

const ENROLLMENT_LABELS = {
>>>>>>> fix/frontend-endpoints
    ACTIVE: "Activa",
    CANCELLED: "Cancelada"
};

<<<<<<< HEAD
async function loadMyEnrollments() {
=======
async function loadEnrollments() {
>>>>>>> fix/frontend-endpoints
    try {
        const enrollments = await apiFetch("/api/enrollments/my");
        renderEnrollments(enrollments);
    } catch (error) {
        showError(error);
    }
}

function renderEnrollments(enrollments) {
<<<<<<< HEAD
    const list = document.querySelector("#enrollment-list");
    list.replaceChildren();

    if (enrollments.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "Todavía no tienes inscripciones.";
        list.appendChild(empty);
        return;
    }

    enrollments.forEach((e) => {
        const card = document.createElement("article");
        card.className = "card";

        const title = document.createElement("h3");
        title.className = "card-title";
        title.textContent = e.workshopTitulo;

        const badge = document.createElement("span");
        badge.className = `badge ${e.status === "ACTIVE" ? "badge-in-progress" : "badge-cancelled"}`;
        badge.textContent = ENROLLMENT_STATUS_LABELS[e.status] || e.status;

        const date = document.createElement("p");
        date.className = "card-meta";
        date.textContent = `Inscrito el ${new Date(e.enrolledAt).toLocaleString("es-CO", { dateStyle: "medium", timeStyle: "short" })}`;

        card.append(title, badge, date);

        // The server decides if it can still be cancelled.
        if (e.cancelable) {
            const actions = document.createElement("div");
            actions.className = "card-actions";

            const cancelBtn = document.createElement("button");
            cancelBtn.type = "button";
            cancelBtn.className = "btn btn-danger";
            cancelBtn.textContent = "Cancelar inscripción";
            cancelBtn.addEventListener("click", () => cancelEnrollment(e, cancelBtn));

            actions.appendChild(cancelBtn);
            card.appendChild(actions);
        }

        list.appendChild(card);
    });
}

async function cancelEnrollment(enrollment, button) {
    button.disabled = true;
    try {
        // DELETE answers 204, so apiFetch returns null.
        await apiFetch(`/api/workshops/${enrollment.workshopId}/enroll`, { method: "DELETE" });
        showAlert(`Cancelaste tu inscripción en «${enrollment.workshopTitulo}».`, "success");
        // Both views change: this list and the free seats in the catalog.
        await Promise.all([loadMyEnrollments(), loadWorkshops()]);
    } catch (error) {
        showError(error);
        button.disabled = false;
    }
}

document.querySelector('[data-section="my-enrollments-section"]').addEventListener("click", loadMyEnrollments);
=======
    if (enrollments.length === 0) {
        enrollmentList.replaceChildren(el("p", "empty-state", "Aún no te has inscrito a ningún taller."));
        return;
    }

    enrollmentList.replaceChildren(...enrollments.map(enrollment => {
        const card = el("article", "card");
        const badgeClass = enrollment.status === "ACTIVE" ? "badge-in-progress" : "badge-cancelled";
        card.append(
            el("h3", "card-title", enrollment.workshopTitulo),
            el("span", `badge ${badgeClass}`, ENROLLMENT_LABELS[enrollment.status] || enrollment.status),
            el("p", "card-meta", `Inscrito el ${formatDate(enrollment.enrolledAt)}`)
        );

        if (enrollment.cancelable) {
            const cancelButton = el("button", "btn btn-danger", "Cancelar inscripción");
            cancelButton.type = "button";
            cancelButton.addEventListener("click", () => cancelEnrollment(enrollment.workshopId));
            const actions = el("div", "card-actions");
            actions.append(cancelButton);
            card.append(actions);
        }
        return card;
    }));
}

async function cancelEnrollment(workshopId) {
    if (!confirm("¿Seguro que quieres cancelar esta inscripción?")) return;

    try {
        await apiFetch(`/api/workshops/${workshopId}/enroll`, { method: "DELETE" });
        showAlert("Inscripción cancelada", "success");
        loadEnrollments();
    } catch (error) {
        showError(error);
    }
}

document.querySelector('[data-section="my-enrollments-section"]').addEventListener("click", loadEnrollments);
>>>>>>> fix/frontend-endpoints
