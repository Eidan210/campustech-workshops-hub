async function loadWorkshops() {
    const params = new URLSearchParams();

    const status = document.querySelector("#filter-status").value;
    const category = document.querySelector("#filter-category").value;

    if (status) params.append("status", status);
    if (category) params.append("category", category);

    const query = params.toString();

    try {
        const workshops = await apiFetch(
            `/api/workshops${query ? "?" + query : ""}`
        );
        renderWorkshops(workshops);
    } catch (error) {
        console.error(error.message);
    }
}

function renderWorkshops(workshops) {
    const list = document.querySelector("#workshop-list");
    list.replaceChildren();

    if (workshops.length === 0) {
        const empty = document.createElement("p");
        empty.textContent = "No hay talleres disponibles.";
        list.appendChild(empty);
        return;
    }

    const user = JSON.parse(localStorage.getItem("user"));

    workshops.forEach((w) => {
        const card = document.createElement("div");

        const title = document.createElement("h3");
        title.textContent = w.titulo;

        const info = document.createElement("p");
        info.textContent = `Mentor: ${w.mentor} | Categoría: ${w.category}`;

        const date = document.createElement("p");
        date.textContent = new Date(w.startsAt).toLocaleString("es-CO");

        const details = document.createElement("p");
        details.textContent = `Cupos disponibles: ${w.cuposDisponibles} | Estado: ${w.status}`;

        card.append(title, info, date, details);

        if (user && user.role === "USER" && w.inscripcionAbierta) {
            const enrollBtn = document.createElement("button");
            enrollBtn.textContent = "Inscribirme";
            enrollBtn.addEventListener("click", () => enrollInWorkshop(w.id));
            card.appendChild(enrollBtn);
        }

        list.appendChild(card);
    });
}

async function enrollInWorkshop(id) {
    try {
        await apiFetch(`/api/workshops/${id}/enroll`, { method: "POST" });
        await loadWorkshops();
    } catch (error) {
        console.error(error.message);
    }
}

document.querySelector("#filter-apply").addEventListener("click", loadWorkshops);

document.querySelector("#filter-clear").addEventListener("click", () => {
    document.querySelector("#filter-status").value = "";
    document.querySelector("#filter-category").value = "";
    loadWorkshops();
});

loadWorkshops();