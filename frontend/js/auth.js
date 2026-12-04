const loginForm = document.getElementById("login-form");
const loginError = document.getElementById("login-error");

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    loginError.classList.add("hidden");

    const email = document.getElementById("login-email").value;
    const password = document.getElementById("login-password").value;

    try {
        const data = await apiFetch("/api/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });

        localStorage.setItem("token", data.token);
        localStorage.setItem("user", JSON.stringify({
            name: data.name,
            email: data.email,
            role: data.role
        }));

        loginForm.reset();
        startSession();
    } catch (error) {
        // Network failures have no backend message
        loginError.textContent = error.status ? error.message : "No se pudo conectar con el servidor";
        loginError.classList.remove("hidden");
    }
<<<<<<< HEAD

    localStorage.setItem("token", data.token);
    localStorage.setItem("user", JSON.stringify({
        name: data.name,
        email: data.email,
        role: data.role
    }));

    startSession();

});
=======
});
>>>>>>> fix/frontend-endpoints
