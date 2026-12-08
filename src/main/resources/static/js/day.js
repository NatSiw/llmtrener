const dayDate = new URLSearchParams(window.location.search).get("date");

if (dayDate === null) {
    window.location.href = "home.html";
}

document.getElementById("add-first-workout-link").href = "workout-new.html?date=" + dayDate;
document.getElementById("edit-workout-link").href = "workout-new.html?date=" + dayDate;
const dateParts = dayDate.split("-").reverse();
document.getElementById("day-date").textContent = dateParts.join(".");

function formatDate(date) {
    return date.getFullYear() + "-" + String(date.getMonth() + 1).padStart(2, "0") + "-" + String(date.getDate()).padStart(2, "0");
}

const todayDate = formatDate(new Date());

const dateNumbers = dayDate.split("-").map(Number);
const previousDay = new Date(dateNumbers[0], dateNumbers[1] - 1, dateNumbers[2] - 1);
const nextDay = new Date(dateNumbers[0], dateNumbers[1] - 1, dateNumbers[2] + 1);
document.getElementById("prev-day").href = "day.html?date=" + formatDate(previousDay);
document.getElementById("next-day").href = "day.html?date=" + formatDate(nextDay);
document.getElementById("back-link").href = "home.html?month=" + dayDate.slice(0, 7);

let dayWorkout;
let dayHealth;

async function loadDayWorkout() {
    const response = await sendRequest("GET", "/workout-days/me");
    const allWorkouts = await response.json();
    dayWorkout = allWorkouts.find(workout => workout.date === dayDate);

    if (dayWorkout === undefined) {
        document.getElementById("workout-details").classList.add("d-none");
        document.getElementById("no-workout").classList.remove("d-none");
        return;
    }

    document.getElementById("workout-name").textContent = dayWorkout.name;
    document.getElementById("status").value = dayWorkout.status;
    document.getElementById("rpe").value = dayWorkout.rpe;
    document.getElementById("feedback").value = dayWorkout.userFeedback;

    if (dayDate > todayDate) {
        document.getElementById("status").disabled = true;
        document.getElementById("rpe").disabled = true;
        document.getElementById("feedback").disabled = true;
    }

    const entriesContainer = document.getElementById("exercises");
    for (let i = 0; i < dayWorkout.exercises.length; i++) {
        const workoutEntry = dayWorkout.exercises[i];
        let entryText = workoutEntry.exerciseName + ", serie: " + workoutEntry.sets;

        if (workoutEntry.reps !== null) {
            entryText += ", powtórzenia: " + workoutEntry.reps;
        }
        if (workoutEntry.durationMinutes !== null) {
            entryText += ", minuty: " + workoutEntry.durationMinutes;
        }
        if (workoutEntry.weightKg > 0) {
            entryText += ", kg: " + workoutEntry.weightKg;
        }

        const entryParagraph = document.createElement("p");
        entryParagraph.className = "exercise-item";
        entryParagraph.textContent = entryText;
        entriesContainer.appendChild(entryParagraph);
    }
}

document.getElementById("save-button").addEventListener("click", async function () {
    const ratedWorkout = {
        date: dayWorkout.date,
        name: dayWorkout.name,
        status: document.getElementById("status").value,
        rpe: Number(document.getElementById("rpe").value) || null,
        userFeedback: document.getElementById("feedback").value,
        exercises: dayWorkout.exercises
    };
    const response = await sendRequest("PUT", "/workout-days/me/" + dayWorkout.id, ratedWorkout);
    if (response.ok) {
        document.getElementById("workout-success").classList.remove("d-none");
        document.getElementById("workout-error").classList.add("d-none");
    } else {
        document.getElementById("workout-success").classList.add("d-none");
        await showError("workout-error", response);
    }
});

document.getElementById("delete-button").addEventListener("click", async function () {
    if (!confirm("Czy na pewno chcesz usunąć trening?")) {
        return;
    }
    const response = await sendRequest("DELETE", "/workout-days/me/" + dayWorkout.id);
    if (response.ok) {
        window.location.reload();
    } else {
        await showError("workout-error", response);
    }
});

document.getElementById("show-repeat-button").addEventListener("click", function () {
    document.getElementById("repeat-card").classList.toggle("d-none");
});

document.getElementById("repeat-every").addEventListener("change", function () {
    document.getElementById("repeat-until").disabled = this.value === "0";
});

document.getElementById("repeat-button").addEventListener("click", async function () {
    const repeatError = document.getElementById("repeat-error");
    const repeatSuccess = document.getElementById("repeat-success");
    repeatError.classList.add("d-none");
    repeatSuccess.classList.add("d-none");

    const repeatFrom = document.getElementById("repeat-from").value;
    const repeatEvery = Number(document.getElementById("repeat-every").value);
    const repeatUntil = document.getElementById("repeat-until").value;

    if (repeatFrom === "") {
        repeatError.textContent = "Wybierz datę od";
        repeatError.classList.remove("d-none");
        return;
    }

    if (repeatEvery !== 0 && (repeatUntil === "" || repeatUntil < repeatFrom)) {
        repeatError.textContent = "Wybierz datę do, nie wcześniejszą niż data od";
        repeatError.classList.remove("d-none");
        return;
    }

    const repeatDates = [repeatFrom];
    if (repeatEvery !== 0) {
        const fromNumbers = repeatFrom.split("-").map(Number);
        let daysAdded = repeatEvery;
        let nextDate = formatDate(new Date(fromNumbers[0], fromNumbers[1] - 1, fromNumbers[2] + daysAdded));
        while (nextDate <= repeatUntil) {
            repeatDates.push(nextDate);
            daysAdded += repeatEvery;
            nextDate = formatDate(new Date(fromNumbers[0], fromNumbers[1] - 1, fromNumbers[2] + daysAdded));
        }
    }

    const allWorkoutsResponse = await sendRequest("GET", "/workout-days/me");
    const allWorkouts = await allWorkoutsResponse.json();
    const freeDates = repeatDates.filter(repeatDate => !allWorkouts.some(workout => workout.date === repeatDate));
    const repeatedWorkouts = [];
    for (const repeatDate of freeDates) {
        repeatedWorkouts.push({
            date: repeatDate,
            name: dayWorkout.name,
            status: "PLANNED",
            rpe: null,
            userFeedback: null,
            exercises: dayWorkout.exercises
        });
    }

    const response = await sendRequest("POST", "/workout-days/me/repeat", repeatedWorkouts);
    if (response.ok) {
        repeatSuccess.textContent = "Dodano treningi: " + freeDates.length + ". Pominięto dni z treningiem: " + repeatDates.filter(repeatDate => !freeDates.includes(repeatDate)).join(", ");
        repeatSuccess.classList.remove("d-none");
    } else {
        await showError("repeat-error", response);
    }
});

async function loadDayHealth() {
    const response = await sendRequest("GET", "/health-statuses/me");
    const allHealth = await response.json();
    dayHealth = allHealth.find(health => health.date === dayDate);

    if (dayHealth === undefined) {
        return;
    }

    document.getElementById("wellbeing").value = dayHealth.wellbeing;
    document.getElementById("sleepQuality").value = dayHealth.sleepQuality;
    document.getElementById("physicalExhaustion").value = dayHealth.physicalExhaustion;
    document.getElementById("delete-health-button").classList.remove("d-none");
}

document.getElementById("health-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const healthToSave = {
        date: dayDate,
        wellbeing: Number(document.getElementById("wellbeing").value),
        sleepQuality: Number(document.getElementById("sleepQuality").value),
        physicalExhaustion: Number(document.getElementById("physicalExhaustion").value)
    };

    let response;
    if (dayHealth === undefined){
        response = await sendRequest("POST", "/health-statuses/me", healthToSave);
    } else {
        response = await sendRequest("PUT", "/health-statuses/me/" + dayHealth.id, healthToSave);
    }
    if (response.ok) {
        document.getElementById("health-success").classList.remove("d-none");
        document.getElementById("health-error").classList.add("d-none");
        loadDayHealth();
    } else {
        document.getElementById("health-success").classList.add("d-none");
        await showError("health-error", response);
    }


});

document.getElementById("delete-health-button").addEventListener("click", async function () {
    if (!confirm("Czy na pewno chcesz usunąć wpis?")) {
        return;
    }
    const response = await sendRequest("DELETE", "/health-statuses/me/" + dayHealth.id);
    if (response.ok) {
        window.location.reload();
    } else {
        await showError("health-error", response);
    }
});

if (dayDate > todayDate) {
    document.getElementById("wellbeing").disabled = true;
    document.getElementById("sleepQuality").disabled = true;
    document.getElementById("physicalExhaustion").disabled = true;
    document.getElementById("save-health-button").disabled = true;
}

loadDayWorkout();
loadDayHealth();