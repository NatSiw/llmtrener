document.getElementById("login-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const response = await sendRequest("POST", "/auth/login", {
        email: document.getElementById("email").value,
        password: document.getElementById("password").value
    });

    if (response.ok) {
        window.location.href = "home.html";
    } else {
        await showError("login-error", response);
    }
});