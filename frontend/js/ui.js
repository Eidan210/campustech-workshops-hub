const SECTION_IDS = [
    "catalog-section",
    "my-enrollments-section",
    "admin-workshops-section",
    "admin-users-section"
];

const DEFAULT_SECTION = "catalog-section";
const ALERT_DURATION_MS = 5000;

const STATUS_LABELS = {
    SCHEDULED: "Programado",
    IN_PROGRESS: "En curso",
    FINISHED: "Finalizado",
    CANCELLED: "Cancelado"
};

const ROLE_LABELS = {
    ADMIN: "Administrador",
    USER: "Participante"
};

function statusLabel(status) {
    return STATUS_LABELS[status] || status;
}

function getSessionUser() {
    try {
        return JSON.parse(localStorage.getItem("user"));
    } catch {
        return null;
    }
}

// type: "error" | "success" | "warning"
function showAlert(message, type = "error") {
    const alert = document.createElement("div");
    alert.className = `alert alert-${type}`;
    alert.setAttribute("role", type === "error" ? "alert" : "status");
    alert.textContent = message;

    document.getElementById("alert-container").append(alert);
    setTimeout(() => alert.remove(), ALERT_DURATION_MS);
}

// Shows the server message and, on validation errors (400), one alert per invalid field
function showError(error) {
    showAlert(error.message || "Ocurrió un error inesperado");

    if (error.status === 400 && error.errors) {
        Object.entries(error.errors).forEach(([field, message]) => {
            showAlert(`${field}: ${message}`, "warning");
        });
    }
}

function renderNavbar(user) {
    document.getElementById("nav-user-name").textContent = user.name;
    document.getElementById("nav-user-role").textContent = ROLE_LABELS[user.role] || user.role;

    document.querySelectorAll(".nav-tab").forEach(tab => {
        const role = tab.dataset.role;
        tab.classList.toggle("hidden", role !== "ALL" && role !== user.role);
    });

    document.getElementById("navbar").classList.remove("hidden");
}

function showSection(sectionId) {
    SECTION_IDS.forEach(id => {
        document.getElementById(id).classList.toggle("hidden", id !== sectionId);
    });

    document.querySelectorAll(".nav-tab").forEach(tab => {
        tab.classList.toggle("active", tab.dataset.section === sectionId);
    });
}

// Called after a successful login and on page load when a session already exists
function startSession() {
    const user = getSessionUser();

    if (!user || !localStorage.getItem("token")) {
        return;
    }

    document.getElementById("login-section").classList.add("hidden");
    renderNavbar(user);
    showSection(DEFAULT_SECTION);
    document.querySelector(`[data-section="${DEFAULT_SECTION}"]`).click();
}

function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    window.location.reload();
}

document.querySelectorAll(".nav-tab").forEach(tab => {
    tab.addEventListener("click", () => showSection(tab.dataset.section));
});

document.getElementById("logout-button").addEventListener("click", logout);

// Waits for the other deferred scripts so their tab listeners exist when the default tab is clicked
document.addEventListener("DOMContentLoaded", startSession);
