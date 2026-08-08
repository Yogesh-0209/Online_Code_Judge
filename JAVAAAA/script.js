// Base URL of the Java backend server
var BASE_URL = "http://localhost:8080";

// ─────────────────────────────────────────
// Called when page loads — fetch all questions
// ─────────────────────────────────────────
window.onload = function () {
    loadAllQuestions();
};

// Fetch question list from backend and fill the dropdown
function loadAllQuestions() {
    fetch(BASE_URL + "/api/questions")
        .then(function (response) {
            return response.json();
        })
        .then(function (questions) {
            var select = document.getElementById("questionSelect");

            // Add one <option> for each question
            for (var i = 0; i < questions.length; i++) {
                var q = questions[i];
                var option = document.createElement("option");
                option.value = q.id;
                option.text = q.id + ". " + q.title + " (" + q.difficulty + ")";
                select.appendChild(option);
            }
        })
        .catch(function (err) {
            console.log("Could not load questions. Is server running?", err);
        });
}

// ─────────────────────────────────────────
// Called when user picks a question from dropdown
// ─────────────────────────────────────────
function loadQuestion() {
    var questionId = document.getElementById("questionSelect").value;

    if (!questionId) return; // nothing selected

    // Fetch the full question details
    fetch(BASE_URL + "/api/questions/" + questionId)
        .then(function (response) {
            return response.json();
        })
        .then(function (res) {
            if (!res.success) {
                alert("Failed to load question.");
                return;
            }

            var q = res.data;

            // Show the difficulty badge
            var badge = document.getElementById("difficultyBadge");
            badge.textContent = q.difficulty;
            badge.className = "badge badge-" + q.difficulty.toLowerCase();

            // Show title and description
            document.getElementById("problemTitle").textContent = q.title;
            document.getElementById("problemDescription").textContent = q.description;

            // Show the header row
            document.getElementById("problemHeader").classList.remove("hidden");

            // Clear old output when new question loads
            document.getElementById("outputBox").classList.add("hidden");
        })
        .catch(function (err) {
            console.log("Error loading question:", err);
        });
}

// ─────────────────────────────────────────
// Called when user clicks Submit button
// ─────────────────────────────────────────
function submitCode() {
    var questionId = document.getElementById("questionSelect").value;
    var code = document.getElementById("codeArea").value.trim();

    // Basic validation
    if (!questionId) {
        showError("Please select a question first.");
        return;
    }
    if (!code) {
        showError("Please write some code first.");
        return;
    }

    // Disable button and show loading message
    var btn = document.getElementById("submitBtn");
    btn.disabled = true;
    document.getElementById("loadingText").classList.remove("hidden");
    document.getElementById("outputBox").classList.add("hidden");

    // Send code to backend
    fetch(BASE_URL + "/api/submit", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            questionId: parseInt(questionId),
            code: code
        })
    })
        .then(function (response) {
            return response.json();
        })
        .then(function (res) {
            // Hide loading, enable button
            btn.disabled = false;
            document.getElementById("loadingText").classList.add("hidden");

            if (!res.success) {
                showError("Server error: " + res.message);
                return;
            }

            displayVerdict(res.data);
        })
        .catch(function (err) {
            btn.disabled = false;
            document.getElementById("loadingText").classList.add("hidden");
            showError("Cannot reach server. Is it running on port 8080?");
        });
}

// ─────────────────────────────────────────
// Show the verdict result in the output box
// ─────────────────────────────────────────
function displayVerdict(data) {
    var verdict = data.verdict;
    var output = data.output || "";
    var error = data.error || "";
    var time = data.timeTakenMs || 0;

    var verdictLine = document.getElementById("verdictLine");
    var outputDetails = document.getElementById("outputDetails");

    // Set verdict text and color class based on result
    if (verdict === "Accepted") {
        verdictLine.textContent = "✅ Accepted";
        verdictLine.className = "verdict-line verdict-accepted";
        outputDetails.textContent = output + "\n⏱ Time: " + time + "ms";

    } else if (verdict === "Wrong Answer") {
        verdictLine.textContent = "❌ Wrong Answer";
        verdictLine.className = "verdict-line verdict-wrong-answer";
        outputDetails.textContent = output + "\n\n" + error;

    } else if (verdict === "Compilation Error") {
        verdictLine.textContent = "🔴 Compilation Error";
        verdictLine.className = "verdict-line verdict-compilation-error";
        outputDetails.textContent = error;

    } else if (verdict === "Runtime Error") {
        verdictLine.textContent = "💥 Runtime Error";
        verdictLine.className = "verdict-line verdict-runtime-error";
        outputDetails.textContent = error;

    } else if (verdict === "Time Limit Exceeded") {
        verdictLine.textContent = "⏱️ Time Limit Exceeded";
        verdictLine.className = "verdict-line verdict-tle";
        outputDetails.textContent = "Your code ran for more than 2 seconds.\nCheck for infinite loops.";

    } else {
        verdictLine.textContent = "⚠️ " + verdict;
        verdictLine.className = "verdict-line verdict-wrong-answer";
        outputDetails.textContent = error || output;
    }

    // Show the output box
    document.getElementById("outputBox").classList.remove("hidden");
}

// ─────────────────────────────────────────
// Show a simple error message in the output box
// ─────────────────────────────────────────
function showError(msg) {
    var verdictLine = document.getElementById("verdictLine");
    verdictLine.textContent = "⚠️ Error";
    verdictLine.className = "verdict-line verdict-wrong-answer";
    document.getElementById("outputDetails").textContent = msg;
    document.getElementById("outputBox").classList.remove("hidden");
}

// Clear the code textarea
function clearCode() {
    document.getElementById("codeArea").value = "";
    document.getElementById("outputBox").classList.add("hidden");
}
