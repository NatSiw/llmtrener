const dayDate = new URLSearchParams(window.location.search).get("date");
let availableExercises = [];
let workoutEntries = [];
let dayWorkout;

if (dayDate === null) {
    window.location.href = "home.html";
}

async function loadExercises() {
    const response = await sendRequest("GET", "/exercises");
    availableExercises = await response.json();
    fillExerciseSelect();
    loadDayWorkout();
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

function showEntry(workoutEntry){

    const entryParagraph = document.createElement("p");
    const selectedExercise = availableExercises.find(exercise => exercise.id === workoutEntry.exerciseId);
    let entryText = selectedExercise.name + ", serie: " + workoutEntry.sets;

    if (workoutEntry.reps !== null) {
        entryText += ", powtórzenia: " + workoutEntry.reps;
    }
    if (workoutEntry.durationMinutes !== null) {
        entryText += ", minuty: " + workoutEntry.durationMinutes;
    }
    if (workoutEntry.weightKg > 0) {
        entryText += ", kg: " + workoutEntry.weightKg;
    }

    entryParagraph.textContent = entryText;

    const deleteEntryButton = document.createElement("button");
    deleteEntryButton.type = "button";
    deleteEntryButton.className = "btn btn-main btn-sm rounded-pill ms-2";
    deleteEntryButton.textContent = "Usuń";
    deleteEntryButton.addEventListener("click", function () {
        workoutEntries.splice(workoutEntries.indexOf(workoutEntry), 1);
        entryParagraph.remove();
    });
    entryParagraph.appendChild(deleteEntryButton);

    const entriesContainer = document.getElementById("added-exercises");
    entriesContainer.appendChild(entryParagraph);
}

function showWorkoutError(message) {
    const workoutError = document.getElementById("workout-error");
    workoutError.textContent = message;
    workoutError.classList.remove("d-none");
}

document.getElementById("add-exercise-button").addEventListener("click", function () {
    document.getElementById("workout-error").classList.add("d-none");

    if (document.getElementById("exercises").value === "") {
        showWorkoutError("Wybierz ćwiczenie");
        return;
    }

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
        showWorkoutError("Wpisz serie oraz albo powtórzenia, albo minuty");
        return;
    }

    if (workoutEntry.sets < 0 || workoutEntry.reps < 0 || workoutEntry.weightKg < 0 || workoutEntry.durationMinutes < 0) {
        showWorkoutError("Wartości nie mogą być ujemne");
        return;
    }

    if (!Number.isInteger(workoutEntry.sets)
        || (workoutEntry.reps !== null && !Number.isInteger(workoutEntry.reps))
        || (workoutEntry.durationMinutes !== null && !Number.isInteger(workoutEntry.durationMinutes))) {
        showWorkoutError("Serie, powtórzenia i minuty muszą być liczbami całkowitymi");
        return;
    }

    workoutEntries.push(workoutEntry);

    showEntry(workoutEntry);

    document.getElementById("exercises").value = "";
    document.getElementById("sets").value = "";
    document.getElementById("reps").value = "";
    document.getElementById("weight").value = "";
    document.getElementById("duration").value = "";
});

document.getElementById("workout-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    if (workoutEntries.length === 0) {
        showWorkoutError("Dodaj co najmniej jedno ćwiczenie");
        return;
    }

    const workoutToSave = {
        date: dayDate,
        name: document.getElementById("name").value,
        exercises: workoutEntries
    };

    let response;
    if (dayWorkout === undefined){
        response = await sendRequest("POST", "/workout-days/me", workoutToSave);
    } else {
        workoutToSave.status = dayWorkout.status;
        workoutToSave.rpe = dayWorkout.rpe;
        workoutToSave.userFeedback = dayWorkout.userFeedback;
        response = await sendRequest("PUT", "/workout-days/me/" +dayWorkout.id , workoutToSave);
    }

    if (response.ok) {
        window.location.href = "home.html";
    } else {
        await showError("workout-error", response);
    }
});

async function loadDayWorkout() {
    const response = await sendRequest("GET", "/workout-days/me");
    const allWorkouts = await response.json();
    dayWorkout = allWorkouts.find(workout => workout.date === dayDate);

    if (dayWorkout === undefined) {
        document.getElementById("form-title").textContent = "Nowy trening";
        return;
    }

    document.getElementById("form-title").textContent = "Edytuj trening";
    document.getElementById("name").value = dayWorkout.name;

    for (const savedEntry of dayWorkout.exercises){
        workoutEntries.push(savedEntry);
        showEntry(savedEntry);
    }
}

loadExercises();

