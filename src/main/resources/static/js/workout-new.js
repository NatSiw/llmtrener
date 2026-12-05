const dayDate = new URLSearchParams(window.location.search).get("date");
let availableExercises = [];
let workoutEntries = [];
let dayWorkout;

const ALLOWED_EQUIPMENT = {
    NONE: ["NONE"],
    BASIC: ["NONE", "BASIC"],
    GYM: ["NONE", "BASIC", "GYM"]
};
const ALLOWED_LEVELS = {
    BEGINNER: ["BEGINNER"],
    INTERMEDIATE: ["BEGINNER", "INTERMEDIATE"],
    ADVANCED: ["BEGINNER", "INTERMEDIATE", "ADVANCED"]
};

if (dayDate === null) {
    window.location.href = "home.html";
}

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

async function loadExercises() {
    const response = await sendRequest("GET", "/exercises");
    availableExercises = await response.json();
    fillTypeSelect();
    loadDayWorkout();
}

function matchesFilters(exercise) {
    const equipmentFilter = document.getElementById("filter-equipment").value;
    const levelFilter = document.getElementById("filter-level").value;
    const categoryFilter = document.getElementById("filter-category").value;

    const equipmentMatches = equipmentFilter === "" || ALLOWED_EQUIPMENT[equipmentFilter].includes(exercise.equipment);
    const levelMatches = levelFilter === "" || ALLOWED_LEVELS[levelFilter].includes(exercise.advancementLevel);
    const categoryMatches = categoryFilter === "" || exercise.category === categoryFilter;

    return equipmentMatches && levelMatches && categoryMatches;
}

function fillTypeSelect() {
    const typeSelect = document.getElementById("exercise-types");
    const selectedType = typeSelect.value;
    const shownTypes = [];

    typeSelect.length = 0;

    for (const exercise of availableExercises) {
        if (matchesFilters(exercise) && !shownTypes.includes(exercise.type)) {
            shownTypes.push(exercise.type);
            const option = document.createElement("option");
            option.value = exercise.type;
            option.textContent = exercise.type;
            typeSelect.appendChild(option);
        }
    }

    typeSelect.value = selectedType;
    fillExerciseSelect();
}

function fillExerciseSelect() {
    const exerciseSelect = document.getElementById("exercises");
    const selectedType = document.getElementById("exercise-types").value;

    exerciseSelect.length = 0;
    document.getElementById("exercise-help").title = "Wybierz ćwiczenie, aby zobaczyć opis";

    for (const exercise of availableExercises) {
        if (exercise.type === selectedType && matchesFilters(exercise)) {
            const option = document.createElement("option");
            option.value = exercise.id;
            option.textContent = exercise.name;
            exerciseSelect.appendChild(option);
        }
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
        showWorkoutError("Wybierz ćwiczenie.");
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
        showWorkoutError("Wpisz serie oraz albo powtórzenia, albo minuty.");
        return;
    }

    if (workoutEntry.sets < 0 || workoutEntry.reps < 0 || workoutEntry.weightKg < 0 || workoutEntry.durationMinutes < 0) {
        showWorkoutError("Wartości nie mogą być ujemne.");
        return;
    }

    if (workoutEntry.sets > 20) {
        showWorkoutError("Liczba serii musi być od 1 do 20.");
        return;
    }

    if (workoutEntry.reps > 200) {
        showWorkoutError("Liczba powtórzeń musi być od 1 do 200.");
        return;
    }

    if (workoutEntry.weightKg > 500) {
        showWorkoutError("Ciężar musi być od 0 do 500 kg.");
        return;
    }

    if (workoutEntry.durationMinutes > 360) {
        showWorkoutError("Liczba minut musi być od 1 do 360.");
        return;
    }

    if (!Number.isInteger(workoutEntry.sets)
        || (workoutEntry.reps !== null && !Number.isInteger(workoutEntry.reps))
        || (workoutEntry.durationMinutes !== null && !Number.isInteger(workoutEntry.durationMinutes))) {
        showWorkoutError("Serie, powtórzenia i minuty muszą być liczbami całkowitymi.");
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
        showWorkoutError("Dodaj co najmniej jedno ćwiczenie.");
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

document.getElementById("filter-equipment").addEventListener("change", fillTypeSelect);
document.getElementById("filter-level").addEventListener("change", fillTypeSelect);
document.getElementById("filter-category").addEventListener("change", fillTypeSelect);
document.getElementById("exercise-types").addEventListener("change", fillExerciseSelect);

document.getElementById("exercises").addEventListener("change", function () {
    const chosenExercise = availableExercises.find(exercise => exercise.id === Number(this.value));
    document.getElementById("exercise-help").title = chosenExercise.description || "Brak opisu.";
});

loadExercises();

