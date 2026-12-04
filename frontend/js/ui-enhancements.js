// Mejoras solo de interfaz. No toca la lógica de sesión, datos ni API.

// Mostrar u ocultar la contraseña del login
(function () {
    const button = document.getElementById("toggle-password");
    const input = document.getElementById("login-password");
    if (!button || !input) return;

    const [iconShow, iconHide] = button.querySelectorAll("svg");

    button.addEventListener("click", () => {
        const reveal = input.type === "password";
        input.type = reveal ? "text" : "password";
        iconShow.hidden = reveal;
        iconHide.hidden = !reveal;
        button.setAttribute("aria-pressed", String(reveal));
        button.setAttribute("aria-label", reveal ? "Ocultar contraseña" : "Mostrar contraseña");
    });
})();

// Marca con aria-current la pestaña activa (solo lee la clase .active que pone ui.js)
(function () {
    const tabs = document.querySelectorAll(".nav-tab");
    const sync = () => {
        tabs.forEach(tab => {
            if (tab.classList.contains("active")) tab.setAttribute("aria-current", "page");
            else tab.removeAttribute("aria-current");
        });
    };
    const observer = new MutationObserver(sync);
    tabs.forEach(tab => observer.observe(tab, { attributes: true, attributeFilter: ["class"] }));
    sync();
})();

// Cerrar los modales con Escape o con clic en el fondo, usando su propio botón "Cerrar"
(function () {
    const closeButtons = {
        "workshop-detail-modal": "workshop-detail-close",
        "attendees-modal": "attendees-close"
    };

    Object.entries(closeButtons).forEach(([modalId, buttonId]) => {
        const modal = document.getElementById(modalId);
        const button = document.getElementById(buttonId);
        if (!modal || !button) return;

        modal.addEventListener("click", event => {
            if (event.target === modal) button.click();
        });

        document.addEventListener("keydown", event => {
            if (event.key === "Escape" && !modal.classList.contains("hidden")) button.click();
        });
    });
})();
