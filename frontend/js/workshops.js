<<<<<<< HEAD
// Catalog: lists workshops with filters and lets a USER enroll.
// Uses apiFetch (api.js) and showError, showAlert, statusLabel, getSessionUser (ui.js).

const STATUS_BADGES = {
=======
// Catálogo de talleres. Endpoints: GET /api/workshops, GET /api/workshops/{id},
// POST /api/workshops/{id}/enroll.
// Los helpers de arriba (el, formatDate, statusBadge, seatsBar) también los usan
// enrollments.js y admin-workshops.js.

const BADGE_CLASSES = {
>>>>>>> fix/frontend-endpoints
    SCHEDULED: "badge-scheduled",
    IN_PROGRESS: "badge-in-progress",
    FINISHED: "badge-finished",
    CANCELLED: "badge-cancelled"
};

<<<<<<< HEAD
function createStatusBadge(status) {
    const badge = document.createElement("span");
    badge.className = `badge ${STATUS_BADGES[status] || ""}`;
    badge.textContent = statusLabel(status);
    return badge;
}

// Builds the seats bar: the server sends the free seats, the bar shows how full it is.
function createSeatsBar(workshop) {
    const taken = workshop.maxCapacity - workshop.cuposDisponibles;
    const percent = workshop.maxCapacity > 0 ? (taken / workshop.maxCapacity) * 100 : 0;

    const progress = document.createElement("div");
    progress.className = "progress";

    const bar = document.createElement("div");
    bar.className = "progress-bar";
    if (workshop.cuposDisponibles === 0) {
        bar.classList.add("progress-bar-full");
    } else if (percent >= 80) {
        bar.classList.add("progress-bar-warning");
    }
    bar.style.width = `${percent}%`;

    progress.appendChild(bar);
    return progress;
}

function formatDate(isoDate) {
    return new Date(isoDate).toLocaleString("es-CO", { dateStyle: "medium", timeStyle: "short" });
}

async function loadWorkshops() {
    const params = new URLSearchParams();

    const status = document.querySelector("#filter-status").value;
    const category = document.querySelector("#filter-category").value.trim();

    if (status) params.append("status", status);
    if (category) params.append("category", category);

    const query = params.toString();

    try {
        const workshops = await apiFetch(`/api/workshops${query ? "?" + query : ""}`);
=======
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
>>>>>>> fix/frontend-endpoints
        renderWorkshops(workshops);
    } catch (error) {
        showError(error);
    }
}

function renderWorkshops(workshops) {
<<<<<<< HEAD
    const list = document.querySelector("#workshop-list");
    list.replaceChildren();

    if (workshops.length === 0) {
        const empty = document.createElement("p");
        empty.className = "empty-state";
        empty.textContent = "No hay talleres con esos filtros.";
        list.appendChild(empty);
        return;
    }

    const user = getSessionUser();

    workshops.forEach((w) => {
        const card = document.createElement("article");
        card.className = "card";

        const title = document.createElement("h3");
        title.className = "card-title";
        title.textContent = w.titulo;

        const info = document.createElement("p");
        info.className = "card-meta";
        info.textContent = `Mentor: ${w.mentor} · Categoría: ${w.category}`;

        const date = document.createElement("p");
        date.className = "card-meta";
        date.textContent = `Inicia: ${formatDate(w.startsAt)}`;

        const seats = document.createElement("p");
        seats.className = "card-meta";
        seats.textContent = `Cupos disponibles: ${w.cuposDisponibles} de ${w.maxCapacity}`;

        card.append(title, createStatusBadge(w.status), info, date, seats, createSeatsBar(w));

        // The server decides if enrollment is open; the JS only shows the button.
        if (user && user.role === "USER" && w.inscripcionAbierta) {
            const actions = document.createElement("div");
            actions.className = "card-actions";

            const enrollBtn = document.createElement("button");
            enrollBtn.type = "button";
            enrollBtn.className = "btn btn-primary";
            enrollBtn.textContent = "Inscribirme";
            enrollBtn.addEventListener("click", () => enrollInWorkshop(w, enrollBtn));

            actions.appendChild(enrollBtn);
            card.appendChild(actions);
        }

        list.appendChild(card);
    });
}

async function enrollInWorkshop(workshop, button) {
    button.disabled = true;
    try {
        await apiFetch(`/api/workshops/${workshop.id}/enroll`, { method: "POST" });
        showAlert(`Te inscribiste en «${workshop.titulo}».`, "success");
        await loadWorkshops();
    } catch (error) {
        showError(error);
        button.disabled = false;
    }
}

document.querySelector("#filter-apply").addEventListener("click", loadWorkshops);

document.querySelector("#filter-clear").addEventListener("click", () => {
    document.querySelector("#filter-status").value = "";
    document.querySelector("#filter-category").value = "";
    loadWorkshops();
});

// Loads only when the tab is opened; ui.js clicks it after a valid session starts.
=======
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

>>>>>>> fix/frontend-endpoints
document.querySelector('[data-section="catalog-section"]').addEventListener("click", loadWorkshops);
