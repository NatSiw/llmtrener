const MONTH_NAMES = ["Styczeń", "Luty", "Marzec", "Kwiecień", "Maj", "Czerwiec",
    "Lipiec", "Sierpień", "Wrzesień", "Październik", "Listopad", "Grudzień"];

const today = new Date();
let currentYear = today.getFullYear();
let currentMonth = today.getMonth();
let workouts = [];

function formatDate(year, month, day) {
    return year + "-" + String(month + 1).padStart(2, "0") + "-" + String(day).padStart(2, "0");
}

function createDayCell(day) {
    const link = document.createElement("a");
    const date = formatDate(currentYear, currentMonth, day);
    //? ?
    link.href = "day.html?date=" + date;
    link.className = "day";

    if (workouts.some(workout => workout.date === date)) {
        link.classList.add("day-workout");
    }

    link.textContent = day;

    const cell = document.createElement("td");
    cell.appendChild(link);
    return cell;
}

function createMonth() {
    document.getElementById("month").textContent = MONTH_NAMES[currentMonth] + " " + currentYear;

    const body = document.getElementById("calendar-body");
    body.innerHTML = "";

    const emptyCells = (new Date(currentYear, currentMonth, 1).getDay() + 6) % 7;
    const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();

    let row = document.createElement("tr");
    for (let i = 0; i < emptyCells; i++) {
        row.appendChild(document.createElement("td"));
    }

    for (let day = 1; day <= daysInMonth; day++) {
        if (row.children.length === 7) {
            body.appendChild(row);
            row = document.createElement("tr");
        }
        row.appendChild(createDayCell(day));
    }
    body.appendChild(row);
}

document.getElementById("prev-month").addEventListener("click", function () {
    currentMonth--;
    if (currentMonth < 0) {
        currentMonth = 11;
        currentYear--;
    }
    createMonth();
});

document.getElementById("next-month").addEventListener("click", function () {
    currentMonth++;
    if (currentMonth > 11) {
        currentMonth = 0;
        currentYear++;
    }
    createMonth();
});

async function loadUser() {
    const response = await sendRequest("GET", "/users/me");
    const user = await response.json();
    document.getElementById("username").textContent = user.name;
}

async function loadWorkouts() {
    const response = await sendRequest("GET", "/workout-days/me");
    workouts = await response.json();
    //del dla testu
    createMonth();
}

loadUser();
loadWorkouts();
createMonth();