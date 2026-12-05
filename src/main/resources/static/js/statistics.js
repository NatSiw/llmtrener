const DAY_KEYS = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];
const DAY_NAMES = ["Pon", "Wt", "Śr", "Czw", "Pt", "Sob", "Nd"];

async function loadSummary(){
    const response = await sendRequest("GET", "/workout-days/me/summary");
    const summary = await response.json();

    document.getElementById("completed").textContent = summary.completedWorkouts;
    document.getElementById("skipped").textContent = summary.skippedWorkouts;
    document.getElementById("kcal").textContent = summary.burnedKcal;
    document.getElementById("avg-rpe").textContent = formatAverage(summary.averageRpe);

    let avgKcal = summary.burnedKcal / 30;

    document.getElementById("avg-kcal").textContent = avgKcal.toFixed(0);
}

async function loadStatistics() {
    const response = await sendRequest("GET", "/workout-days/me/statistics");
    const statistics = await response.json();
    document.getElementById("sleep-last7").textContent = formatAverage(statistics.last7Days.avgSleepQuality);
    document.getElementById("sleep-earlier").textContent = formatAverage(statistics.earlierDays.avgSleepQuality);
    document.getElementById("wellbeing-last7").textContent = formatAverage(statistics.last7Days.avgWellbeing);
    document.getElementById("wellbeing-earlier").textContent = formatAverage(statistics.earlierDays.avgWellbeing);
    document.getElementById("exhaustion-last7").textContent = formatAverage(statistics.last7Days.avgPhysicalExhaustion);
    document.getElementById("exhaustion-earlier").textContent = formatAverage(statistics.earlierDays.avgPhysicalExhaustion);
    document.getElementById("rpe-last7").textContent = formatAverage(statistics.last7Days.avgRpe);
    document.getElementById("rpe-earlier").textContent = formatAverage(statistics.earlierDays.avgRpe);

    showCorrelation("sleep-correlation", "snem", statistics.sleepRpeCorrelation, statistics.healthRpePairs);
    showCorrelation("wellbeing-correlation", "samopoczuciem", statistics.wellbeingRpeCorrelation, statistics.healthRpePairs);
    showCorrelation("exhaustion-correlation", "zmęczeniem", statistics.exhaustionRpeCorrelation, statistics.healthRpePairs);

    showWeek(statistics.byDayOfWeek);
}


function showWeek(byDayOfWeek) {
    const body = document.getElementById("week-body");
    for (let i = 0; i < 7; i++) {
        const day = byDayOfWeek[DAY_KEYS[i]];
        const row = document.createElement("tr");
        addCell(row, DAY_NAMES[i]);
        addCell(row, formatAverage(day.avgSleepQuality));
        addCell(row, formatAverage(day.avgWellbeing));
        addCell(row, formatAverage(day.avgPhysicalExhaustion));
        addCell(row, formatAverage(day.avgRpe));
        addCell(row, day.healthEntries);
        body.appendChild(row);
    }
}

function formatAverage(value) {
    if (value === null) {
        return "–";
    }
    return value.toFixed(1);
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value;
    row.appendChild(cell);
}

function showCorrelation(elementId, name, correlation, pairs) {
    const element = document.getElementById(elementId);
    if (pairs < 5 || correlation === null) {
        element.textContent = "Zbyt mało danych, by określić korelację między RPE a " + name + ".";
    } else if (Math.abs(correlation) >= 0.5) {
        element.textContent = "Wyraźny związek między RPE a " + name + " (r = " + correlation + ").";
    } else {
        element.textContent = "Brak wyraźnego związku między RPE a " + name + " (r = " + correlation + ").";
    }
}

loadSummary();
loadStatistics();