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

// Modal propio en lugar de confirm(); resuelve true si el usuario acepta
function confirmCancel(message = "¿Seguro que quieres cancelar esta inscripción?", acceptText = "Sí, cancelar") {
    const modal = document.getElementById("confirm-modal");
    const accept = document.getElementById("confirm-accept");
    const cancel = document.getElementById("confirm-cancel");
    document.getElementById("confirm-message").textContent = message;
    accept.textContent = acceptText;
    modal.classList.remove("hidden");

    return new Promise(resolve => {
        const finish = result => {
            modal.classList.add("hidden");
            accept.onclick = cancel.onclick = modal.onclick = document.onkeydown = null;
            resolve(result);
        };
        accept.onclick = () => finish(true);
        cancel.onclick = () => finish(false);
        modal.onclick = event => { if (event.target === modal) finish(false); };
        document.onkeydown = event => { if (event.key === "Escape") finish(false); };
    });
}

async function cancelEnrollment(workshopId) {
    if (!await confirmCancel()) return;

    try {
        await apiFetch(`/api/workshops/${workshopId}/enroll`, { method: "DELETE" });
        showAlert("Inscripción cancelada", "success");
        loadEnrollments();
    } catch (error) {
        showError(error);
    }
}

document.querySelector('[data-section="my-enrollments-section"]').addEventListener("click", loadEnrollments);
