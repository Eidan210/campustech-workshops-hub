// Defines the base URL of the backend API.
const API_BASE_URL = "http://localhost:8080";

// Sends HTTP requests to the backend API.
async function apiFetch(path, options = {}) {

    // Gets the JWT token from localStorage.
    const token = localStorage.getItem("token");

    // Defines the request headers.
    const headers = {
        "Content-Type": "application/json",
        ...options.headers
    };

    // Adds the JWT token if the user is logged in.
    if (token) {
        headers["Authorization"] = `Bearer ${token}`;
    }
    // Sends the HTTP request and waits for the response.
    const response = await fetch(API_BASE_URL + path, {
        ...options,
        headers: headers
    });
    // Checks if the session is no longer valid.
    if (response.status === 401 && path !== "/api/auth/login") {

        // Removes the authentication data from localStorage.
        localStorage.removeItem("token");
        localStorage.removeItem("user");

        // Returns the user to the login page.
        window.location.href = "index.html";
    }
    // Checks if the request failed.
    if (!response.ok) {

        // Reads the error response from the backend.
        const errorData = await response.json().catch(() => ({}));

        // Creates an error with the backend message.
        const error = new Error(errorData.message || "Request failed");

        // Adds the HTTP status and validation errors.
        error.status = response.status;
        error.errors = errorData.errors;

        // Sends the error to the function that called apiFetch.
        throw error;
    }
    // Returns null if the response has no content.
    if (response.status === 204) {
        return null;
    }

    // Returns the successful response as JSON.
    return response.json();

}