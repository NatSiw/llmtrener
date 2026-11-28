async function loadProfile() {
    const response = await sendRequest("GET", "/users/me");
    const profile = await response.json();

    document.getElementById("name").value = profile.name;
    document.getElementById("email").value = profile.email;
    document.getElementById("birthDate").value = profile.birthDate;
    document.getElementById("gender").value = profile.gender;
    document.getElementById("height").value = profile.height;
    document.getElementById("weight").value = profile.weight;
    document.getElementById("goal").value = profile.goal;
    document.getElementById("advancementLevel").value = profile.advancementLevel;
}

document.getElementById("profile-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const response = await sendRequest("PUT", "/users/me", {
        name: document.getElementById("name").value,
        email: document.getElementById("email").value,
        gender: document.getElementById("gender").value,
        birthDate: document.getElementById("birthDate").value,
        height: Number(document.getElementById("height").value),
        weight: Number(document.getElementById("weight").value),
        goal: document.getElementById("goal").value,
        advancementLevel: document.getElementById("advancementLevel").value
    });

    if (response.ok) {
        document.getElementById("profile-success").classList.remove("d-none");
        document.getElementById("profile-error").classList.add("d-none");
    } else {
        document.getElementById("profile-success").classList.add("d-none");
        await showError("profile-error", response);
    }

});

document.getElementById("password-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const response = await sendRequest("PUT", "/users/me/password", {
        currentPassword: document.getElementById("currentPassword").value,
        newPassword: document.getElementById("newPassword").value
    });

    if (response.ok) {
        document.getElementById("password-success").classList.remove("d-none");
        document.getElementById("password-error").classList.add("d-none");
    } else {
        document.getElementById("password-success").classList.add("d-none");
        document.getElementById("password-error").classList.remove("d-none");
    }

});

document.getElementById("logout-button").addEventListener("click", async function () {
    const response = await sendRequest("POST", "/auth/logout");

    if (response.ok) {
        window.location.href = "index.html";
    }
});

document.getElementById("delete-account-button").addEventListener("click", async function () {
    if (!confirm("Czy na pewno chcesz usunąć konto?")) {
        return;
    }

    const response = await sendRequest("DELETE", "/users/me");

    if (response.ok) {
        await sendRequest("POST", "/auth/logout");
        window.location.href = "index.html";
    }
});

loadProfile();
