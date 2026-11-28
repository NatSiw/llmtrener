document.getElementById("register-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const response = await sendRequest("POST", "/users", {
        name: document.getElementById("name").value,
        email: document.getElementById("email").value,
        password: document.getElementById("password").value,
        gender: document.getElementById("gender").value,
        birthDate: document.getElementById("birthDate").value,
        height: Number(document.getElementById("height").value),
        weight: Number(document.getElementById("weight").value),
        goal: document.getElementById("goal").value,
        advancementLevel: document.getElementById("advancementLevel").value
    });

    if (response.ok) {
        window.location.href = "index.html";
    } else {
        await showError("register-error", response);
    }
});