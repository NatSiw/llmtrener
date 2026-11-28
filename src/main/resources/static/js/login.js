document.getElementById("login-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const response = await fetch("/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            email: document.getElementById("email").value,
            password: document.getElementById("password").value
        })
    });

    if (response.ok) {
        window.location.href = "home.html";
    } else {
        const data = await response.json();
        const errorBox = document.getElementById("login-error");
        errorBox.textContent = data.error;
        errorBox.classList.remove("d-none");
    }
});