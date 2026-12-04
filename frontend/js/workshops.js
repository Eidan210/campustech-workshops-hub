// Catalog: lists workshops with filters and lets a USER enroll.
// Uses apiFetch (api.js) and showError, showAlert, statusLabel, getSessionUser (ui.js).

const STATUS_BADGES = {
    SCHEDULED: "badge-scheduled",
    IN_PROGRESS: "badge-in-progress",
    FINISHED: "badge-finished",
    CANCELLED: "badge-cancelled"
};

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
        renderWorkshops(workshops);
    } catch (error) {
        showError(error);
    }
}

function renderWorkshops(workshops) {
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
document.querySelector('[data-section="catalog-section"]').addEventListener("click", loadWorkshops);
