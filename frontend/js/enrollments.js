// My enrollments: lists the USER's enrollments and lets them cancel.
// Uses apiFetch (api.js), showError and showAlert (ui.js), and loadWorkshops (workshops.js).

const ENROLLMENT_STATUS_LABELS = {
    ACTIVE: "Activa",
    CANCELLED: "Cancelada"
};

async function loadMyEnrollments() {
    try {
        const enrollments = await apiFetch("/api/enrollments/my");
        renderEnrollments(enrollments);
    } catch (error) {
        showError(error);
    }
}

function renderEnrollments(enrollments) {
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
