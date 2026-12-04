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
