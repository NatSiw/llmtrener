let planProposal;
let proposalReplaceCurrentPlan;
let proposalEquipment;
let availableExercises = [];

async function loadExercises() {
    const response = await sendRequest("GET", "/exercises");
    availableExercises = await response.json();
}

async function loadPlanStartDate() {
    const replaceCurrentPlan = document.getElementById("replaceCurrentPlan").checked;
    const response = await sendRequest("GET", "/ai/plan/start-date?replaceCurrentPlan=" + replaceCurrentPlan);
    const planStartDate = await response.json();

    const startDateParts = planStartDate.split("-").reverse();
    const planInfo = document.getElementById("plan-info");
    planInfo.textContent = "Nowy plan zacznie się od " + startDateParts.join(".") + ".";
    planInfo.classList.remove("d-none");
}

document.getElementById("plan-form").addEventListener("submit", async function (event) {
    event.preventDefault();

    const planPreferences = {
        days: Number(document.getElementById("days").value),
        workoutsPerWeek: Number(document.getElementById("workoutsPerWeek").value),
        minutesPerWorkout: Number(document.getElementById("minutesPerWorkout").value),
        equipment: document.getElementById("equipment").value,
        model: document.getElementById("model").value,
        comment: document.getElementById("comment").value,
        replaceCurrentPlan: document.getElementById("replaceCurrentPlan").checked
    };

    const generateButton = document.getElementById("generate-button");
    generateButton.disabled = true;
    const planLoading = document.getElementById("plan-loading");
    planLoading.classList.remove("d-none");
    document.getElementById("plan-error").classList.add("d-none");

    const response = await sendRequest("POST", "/ai/plan", planPreferences);
    if (response.ok) {
        planProposal = await response.json();
        proposalReplaceCurrentPlan = planPreferences.replaceCurrentPlan;
        proposalEquipment = planPreferences.equipment;
        showProposal();
    } else {
        await showError("plan-error", response);
    }
    generateButton.disabled = false;
    planLoading.classList.add("d-none");
});

function showProposal() {
    const analysisContainer = document.getElementById("analysis");
    analysisContainer.innerHTML = "";

    for (const observation of planProposal.analysis) {
        const observationParagraph = document.createElement("p");
        observationParagraph.textContent = observation;
        analysisContainer.appendChild(observationParagraph);
    }
    document.getElementById("message").textContent = planProposal.message;

    const removedExercisesBox = document.getElementById("removed-exercises");
    if (planProposal.removedExercises.length > 0) {
        removedExercisesBox.textContent = "Usunięto ćwiczenia które nie są dozwolone dla twojego poziomu lub sprzętu: " + planProposal.removedExercises.join(", ") + ". Możesz zaakceptować plan bez nich albo wygenerować nowy.";
        removedExercisesBox.classList.remove("d-none");
    } else {
        removedExercisesBox.classList.add("d-none");
    }
    document.getElementById("proposal").classList.remove("d-none");

    const workoutsContainer = document.getElementById("proposal-workouts");
    workoutsContainer.innerHTML = "";

    for (const proposedWorkout of planProposal.workoutDays) {
        const workoutHeader = document.createElement("p");
        workoutHeader.className = "fw-bold mb-1";
        workoutHeader.textContent = proposedWorkout.date.split("-").reverse().join(".") + " - " + proposedWorkout.name;
        workoutsContainer.appendChild(workoutHeader);
        for (const proposedEntry of proposedWorkout.exercises) {
            const selectedExercise = availableExercises.find(exercise => exercise.id === proposedEntry.exerciseId);
            let entryText = selectedExercise.name + ", serie: " + proposedEntry.sets;
            if (proposedEntry.reps !== null) {
                entryText += ", powtórzenia: " + proposedEntry.reps;
            }
            if (proposedEntry.durationMinutes !== null) {
                entryText += ", minuty: " + proposedEntry.durationMinutes;
            }
            if (proposedEntry.weightKg > 0) {
                entryText += ", kg: " + proposedEntry.weightKg;
            }
            const entryParagraph = document.createElement("p");
            entryParagraph.className = "mb-1";
            entryParagraph.textContent = entryText;
            workoutsContainer.appendChild(entryParagraph);
        }
    }

    document.getElementById("proposal").scrollIntoView({ behavior: "smooth", block: "start" });
}


document.getElementById("accept-button").addEventListener("click", async function () {
    const response = await sendRequest("POST", "/ai/plan/accept?replaceCurrentPlan=" + proposalReplaceCurrentPlan + "&equipment=" + proposalEquipment,planProposal.workoutDays);
    if (response.ok) {
        window.location.href = "home.html";
    } else {
        await showError("proposal-error", response);
    }
});

document.getElementById("replaceCurrentPlan").addEventListener("change", loadPlanStartDate);

loadExercises();
loadPlanStartDate();
