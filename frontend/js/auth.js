const API_URL = "http://localhost:8080";

const loginForm = document.getElementById("login-form");
const loginError = document.getElementById("login-error");

loginForm.addEventListener("submit", async (event) => {
    event.preventDefault();
    loginError.classList.add("hidden");

    const email = document.getElementById("login-email").value;
    const password = document.getElementById("login-password").value;


    const response = await fetch(`${API_URL}/api/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password })
    });

    const data = await response.json();

    if (!response.ok) {
        loginError.textContent = data.message;
        loginError.classList.remove("hidden");
        return;
    }

    localStorage.setItem("token", data.token);
    localStorage.setItem("user", JSON.stringify({
        name: data.name,
        email: data.email,
        role: data.role
    }));

    document.getElementById("login-section").classList.add("hidden");
    document.getElementById("navbar").classList.remove("hidden");

});