const dayDate = new URLSearchParams(window.location.search).get("date");

if (dayDate === null) {
    window.location.href = "home.html";
}

document.getElementById("add-first-workout-link").href = "workout-new.html?date=" + dayDate;