document.getElementById("nav-logout-button").addEventListener("click", async function () {
    const response = await sendRequest("POST", "/auth/logout");

    if (response.ok) {
        window.location.href = "index.html";
    }
});
