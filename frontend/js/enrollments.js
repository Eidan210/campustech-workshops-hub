// Mis inscripciones. Endpoints: GET /api/enrollments/my,
// DELETE /api/workshops/{id}/enroll. Usa los helpers de workshops.js.

const enrollmentList = document.getElementById("enrollment-list");

const ENROLLMENT_LABELS = {
    ACTIVE: "Activa",
    CANCELLED: "Cancelada"
};

async function loadEnrollments() {
    try {
        const enrollments = await apiFetch("/api/enrollments/my");
        renderEnrollments(enrollments);
    } catch (error) {
        showError(error);
    }
}

function renderEnrollments(enrollments) {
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
