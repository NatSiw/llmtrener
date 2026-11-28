async function sendRequest(method, url, body) {
    const response = await fetch(url, {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });

    if (response.status === 403) {
        window.location.href = "index.html";
    }
    return response;
}

async function showError(errorBoxId, response) {
    const data = await response.json();
    let message = data.error;
    if (message === undefined) {
        message = Object.values(data).join(", ");
    }
    const errorBox = document.getElementById(errorBoxId);
    errorBox.textContent = message;
    errorBox.classList.remove("d-none");
}

async function loadUsername() {
    const response = await sendRequest("GET", "/users/me");
    const user = await response.json();
    document.getElementById("username").textContent = user.name;
}
