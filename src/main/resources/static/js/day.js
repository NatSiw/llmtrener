const dayDate = new URLSearchParams(window.location.search).get("date");

if (dayDate === null) {
    window.location.href = "home.html";
}

document.getElementById("add-first-workout-link").href = "workout-new.html?date=" + dayDate;
const dateParts = dayDate.split("-").reverse();
document.getElementById("day-date").textContent = dateParts.join(".");


let dayWorkout;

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

    const exercisesContainer = document.getElementById("exercises");
    for (let i = 0; i < dayWorkout.exercises.length; i++) {
        const dayExercise = dayWorkout.exercises[i];
        let exerciseText = dayExercise.exerciseName + ", serie: " + dayExercise.sets;

        if (dayExercise.reps !== null) {
            exerciseText += ", powtórzenia: " + dayExercise.reps;
        }
        if (dayExercise.durationMinutes !== null) {
            exerciseText += ", minuty: " + dayExercise.durationMinutes;
        }
        if (dayExercise.weightKg > 0) {
            exerciseText += ", kg: " + dayExercise.weightKg;
        }

        const exerciseParagraph = document.createElement("p");
        exerciseParagraph.textContent = exerciseText;
        exercisesContainer.appendChild(exerciseParagraph);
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

loadDayWorkout();