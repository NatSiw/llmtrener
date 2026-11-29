const workoutDate = new URLSearchParams(window.location.search).get("date");
let availableExercises = [];
let workoutEntries = [];

if (workoutDate === null) {
    window.location.href = "home.html";
}

async function loadExercises() {
    const response = await sendRequest("GET", "/exercises");
    availableExercises = await response.json();
    fillExerciseSelect();
}

function fillExerciseSelect() {
    const exerciseSelect = document.getElementById("exercises");
    for (let i = 0; i < availableExercises.length; i++) {
        const option = document.createElement("option");
        option.value = availableExercises[i].id;
        option.textContent = availableExercises[i].name;
        exerciseSelect.appendChild(option);
    }
}

document.getElementById("add-exercise-button").addEventListener("click", function () {
    const workoutError = document.getElementById("workout-error");
    if (document.getElementById("exercises").value === "") {
        workoutError.textContent = "Wybierz ćwiczenie";
        workoutError.classList.remove("d-none");
        return;
    }
    workoutError.classList.add("d-none");

    const workoutEntry = {
        exerciseId: Number(document.getElementById("exercises").value),
        sets: Number(document.getElementById("sets").value) || null,
        reps: Number(document.getElementById("reps").value) || null,
        weightKg: Number(document.getElementById("weight").value) || null,
        durationMinutes: Number(document.getElementById("duration").value) || null
    };

    const bothEmpty = workoutEntry.reps === null && workoutEntry.durationMinutes === null;
    const bothFilled = workoutEntry.reps !== null && workoutEntry.durationMinutes !== null;

    if (workoutEntry.sets === null || bothEmpty || bothFilled) {
        workoutError.textContent = "Wpisz serie oraz albo powtórzenia, albo minuty";
        workoutError.classList.remove("d-none");
        return;
    }

    if (workoutEntry.sets < 0 || workoutEntry.reps < 0 || workoutEntry.weightKg < 0 || workoutEntry.durationMinutes < 0) {
        workoutError.textContent = "Wartości nie mogą być ujemne";
        workoutError.classList.remove("d-none");
        return;
    }

    workoutEntries.push(workoutEntry);

    const entryParagraph = document.createElement("p");
    const selectedExercise = availableExercises.find(exercise => exercise.id === workoutEntry.exerciseId);

    let entryText = selectedExercise.name + ", serie: " + workoutEntry.sets;

    if (workoutEntry.reps !== null) {
        entryText += ", powtórzenia: " + workoutEntry.reps;
    }
    if (workoutEntry.durationMinutes !== null) {
        entryText += ", minuty: " + workoutEntry.durationMinutes;
    }
    if (workoutEntry.weightKg !== null) {
        entryText += ", kg: " + workoutEntry.weightKg;
    }

    entryParagraph.textContent = entryText;

    const entriesContainer = document.getElementById("added-exercises");
    entriesContainer.appendChild(entryParagraph);

    document.getElementById("exercises").value = "";
    document.getElementById("sets").value = "";
    document.getElementById("reps").value = "";
    document.getElementById("weight").value = "";
    document.getElementById("duration").value = "";
});

document.getElementById("workout-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    if (workoutEntries.length === 0) {
        const workoutError = document.getElementById("workout-error");
        workoutError.textContent = "Dodaj co najmniej jedno ćwiczenie";
        workoutError.classList.remove("d-none");
        return;
    }

    const workout = {
        date: workoutDate,
        name: document.getElementById("name").value,
        exercises: workoutEntries
    };
    const response = await sendRequest("POST", "/workout-days/me", workout);
    if (response.ok) {
        window.location.href = "home.html";
    } else {
        await showError("workout-error", response);
    }
});

loadExercises();
