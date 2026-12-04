// Catálogo de talleres. Endpoints: GET /api/workshops, GET /api/workshops/{id},
// POST /api/workshops/{id}/enroll.
// Los helpers de arriba (el, formatDate, statusBadge, seatsBar) también los usan
// enrollments.js y admin-workshops.js.

const BADGE_CLASSES = {
    SCHEDULED: "badge-scheduled",
    IN_PROGRESS: "badge-in-progress",
    FINISHED: "badge-finished",
    CANCELLED: "badge-cancelled"
};

function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
}

function formatDate(iso) {
    return new Date(iso).toLocaleString("es", { dateStyle: "medium", timeStyle: "short" });
}

function statusBadge(status) {
    return el("span", `badge ${BADGE_CLASSES[status] || ""}`, statusLabel(status));
}

function seatsBar(workshop) {
    const wrapper = el("div");
    const used = workshop.maxCapacity - workshop.cuposDisponibles;
    const percent = Math.round((used / workshop.maxCapacity) * 100);

    const bar = el("div", "progress-bar");
    bar.style.width = `${percent}%`;
    if (workshop.cuposDisponibles === 0) bar.classList.add("progress-bar-full");
    else if (percent >= 80) bar.classList.add("progress-bar-warning");

    const track = el("div", "progress");
    track.setAttribute("role", "progressbar");
    track.setAttribute("aria-valuenow", used);
    track.setAttribute("aria-valuemax", workshop.maxCapacity);
    track.append(bar);

    wrapper.append(
        track,
        el("p", "card-meta", `${workshop.cuposDisponibles} de ${workshop.maxCapacity} cupos disponibles`)
    );
    return wrapper;
}

const workshopList = document.getElementById("workshop-list");
const filterStatus = document.getElementById("filter-status");
const filterCategory = document.getElementById("filter-category");
const detailModal = document.getElementById("workshop-detail-modal");
const detailBody = document.getElementById("workshop-detail-body");

async function loadWorkshops() {
    const params = new URLSearchParams();
    if (filterStatus.value) params.set("status", filterStatus.value);
    if (filterCategory.value.trim()) params.set("category", filterCategory.value.trim());

    try {
        const workshops = await apiFetch(`/api/workshops?${params}`);
        renderWorkshops(workshops);
    } catch (error) {
        showError(error);
    }
}

function renderWorkshops(workshops) {
    if (workshops.length === 0) {
        workshopList.replaceChildren(el("p", "empty-state", "No hay talleres que coincidan con la búsqueda."));
        return;
    }

    const isUser = getSessionUser()?.role === "USER";

    workshopList.replaceChildren(...workshops.map(workshop => {
        const card = el("article", "card");
        card.append(
            el("h3", "card-title", workshop.titulo),
            statusBadge(workshop.status),
            el("p", "card-meta", `Mentor: ${workshop.mentor} · ${workshop.category}`),
            el("p", "card-meta", formatDate(workshop.startsAt)),
            seatsBar(workshop)
        );

        const actions = el("div", "card-actions");
        const detailButton = el("button", "btn btn-secondary", "Ver detalle");
        detailButton.type = "button";
        detailButton.addEventListener("click", () => showWorkshopDetail(workshop.id));
        actions.append(detailButton);

        if (isUser) {
            const enrollButton = el("button", "btn btn-primary", "Inscribirme");
            enrollButton.type = "button";
            enrollButton.disabled = !workshop.inscripcionAbierta;
            enrollButton.addEventListener("click", () => enrollInWorkshop(workshop.id));
            actions.append(enrollButton);
        }

        card.append(actions);
        return card;
    }));
}

async function enrollInWorkshop(id) {
    try {
        await apiFetch(`/api/workshops/${id}/enroll`, { method: "POST" });
        showAlert("Inscripción realizada", "success");
        loadWorkshops();
    } catch (error) {
        showError(error);
    }
}

async function showWorkshopDetail(id) {
    try {
        const workshop = await apiFetch(`/api/workshops/${id}`);
        detailBody.replaceChildren(
            el("h2", "", workshop.titulo),
            statusBadge(workshop.status),
            el("p", "", workshop.description),
            el("p", "card-meta", `Mentor: ${workshop.mentor}`),
            el("p", "card-meta", `Categoría: ${workshop.category}`),
            el("p", "card-meta", `Inicio: ${formatDate(workshop.startsAt)}`),
            seatsBar(workshop),
            el("p", "card-meta", workshop.inscripcionAbierta ? "Inscripciones abiertas" : "Inscripciones cerradas")
        );

        if (getSessionUser()?.role === "USER") {
            const enrollButton = el("button", "btn btn-primary", "Inscribirme");
            enrollButton.type = "button";
            enrollButton.disabled = !workshop.inscripcionAbierta;
            enrollButton.addEventListener("click", async () => {
                await enrollInWorkshop(workshop.id);
                detailModal.classList.add("hidden");
            });
            detailBody.append(enrollButton);
        }

        detailModal.classList.remove("hidden");
    } catch (error) {
        showError(error);
    }
}

document.getElementById("workshop-detail-close").addEventListener("click", () => {
    detailModal.classList.add("hidden");
});

document.getElementById("filter-apply").addEventListener("click", loadWorkshops);

document.getElementById("filter-clear").addEventListener("click", () => {
    filterStatus.value = "";
    filterCategory.value = "";
    loadWorkshops();
});

document.querySelector('[data-section="catalog-section"]').addEventListener("click", loadWorkshops);
