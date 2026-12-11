(() => {
    const form = document.getElementById("timed-assessment");
    if (!form) return;

    const csrf = document.getElementById("exam-csrf");
    const warning = document.getElementById("assessment-warning");
    const questionClock = document.getElementById("question-clock");
    const warningClock = document.getElementById("warning-clock");
    const connection = document.getElementById("assessment-connection");
    const submit = form.querySelector("button[type=submit]");
    const indexField = form.elements.index;
    const radios = Array.from(form.querySelectorAll('input[name="answer"]'));
    const title = document.getElementById("assessment-question");
    const position = document.getElementById("assessment-position");
    const inactivityMs = 30_000;
    let questionEnd = performance.now() + Number(form.dataset.questionMs);
    let lastActivity = performance.now();
    let warningEnd = Number(form.dataset.warningMs) >= 0
        ? performance.now() + Number(form.dataset.warningMs) : null;
    let pointerOutside = false;
    let finished = false;
    let updating = false;
    let retryAfter = 0;
    let signalPending = false;
    let latestSignal;
    let signalVersion = 0;

    async function json(url, options = {}) {
        const response = await fetch(url, {
            ...options,
            cache: "no-store",
            headers: {Accept: "application/json", ...options.headers}
        });
        if (response.redirected && new URL(response.url).pathname.endsWith("/login")) {
            finished = true;
            location.assign(response.url);
            return null;
        }
        if (!response.ok || response.redirected) throw new Error("Assessment request failed.");
        return response.json();
    }

    function end(outcome) {
        finished = true;
        document.getElementById("active-assessment").hidden = true;
        const panel = document.getElementById(outcome ? "assessment-complete" : "assessment-ended");
        if (outcome) {
            document.getElementById("assessment-score").textContent =
                `${outcome.correctAnswers} of ${outcome.totalQuestions} correct · ${outcome.score}% · +${outcome.xpEarned} XP`;
            document.getElementById("assessment-results").href = `${form.dataset.results}/${outcome.id}/result`;
        }
        panel.hidden = false;
        panel.focus();
    }

    function render(state, version) {
        if (state.abandoned || state.outcome) {
            end(state.outcome);
            return;
        }
        const question = state.question;
        const changed = Number(indexField.value) !== question.index;
        indexField.value = question.index;
        questionEnd = performance.now() + question.questionMillis;
        if (!signalPending && version === signalVersion) {
            warningEnd = question.warningMillis >= 0 ? performance.now() + question.warningMillis : null;
        }
        if (changed) {
            title.textContent = question.prompt;
            position.textContent = `Question ${question.index + 1} of ${question.count}`;
            radios.forEach((radio, index) => {
                radio.checked = false;
                radio.nextElementSibling.textContent = question.choices[index];
            });
            submit.textContent = question.index + 1 === question.count ? "Finish assessment" : "Next question";
            title.focus();
        }
    }

    async function update(sendAnswer, choice) {
        if (finished || updating) return;
        updating = true;
        submit.disabled = true;
        const version = signalVersion;
        try {
            const state = sendAnswer ? await json(form.action, {
                method: "POST",
                headers: {"Content-Type": "application/json", [form.dataset.csrfHeader]: csrf.value},
                body: JSON.stringify({index: Number(indexField.value), answer: choice})
            }) : await json(form.dataset.state);
            if (state && !finished) render(state, version);
            connection.hidden = true;
            retryAfter = 0;
        } catch {
            connection.hidden = false;
            retryAfter = performance.now() + 2_000;
        } finally {
            updating = false;
            submit.disabled = finished || warningEnd !== null;
        }
    }

    // Serialize presence updates so a stale return cannot clear a later warning.
    async function signal(away) {
        latestSignal = away;
        signalVersion++;
        if (signalPending || finished) return;
        signalPending = true;
        const version = signalVersion;
        try {
            const body = new URLSearchParams({away: String(away), [csrf.name]: csrf.value});
            const state = await json(form.dataset.presence, {method: "POST", body, keepalive: true});
            if (!state || finished) return;
            if (state.abandoned) {
                end(null);
                return;
            }
            connection.hidden = true;
            if (version === signalVersion) {
                warningEnd = state.warningMillis >= 0 ? performance.now() + state.warningMillis : null;
            }
        } catch {
            connection.hidden = false;
            // Re-send the latest presence state so a temporary network failure cannot leave a warning stuck.
            window.setTimeout(() => {
                if (version === signalVersion && !finished) signal(latestSignal);
            }, 1_000);
        } finally {
            signalPending = false;
            if (version !== signalVersion && !finished) signal(latestSignal);
        }
    }

    function warn() {
        if (finished || warningEnd !== null) return;
        warningEnd = performance.now() + 10_000;
        signal(true);
    }

    function activity() {
        if (document.hidden || !document.hasFocus()) return;
        pointerOutside = false;
        lastActivity = performance.now();
        if (warningEnd !== null && latestSignal !== false) signal(false);
    }

    ["pointermove", "pointerdown", "keydown", "touchstart"].forEach(event =>
        window.addEventListener(event, activity, {passive: true}));
    document.addEventListener("pointerout", event => {
        if (event.pointerType !== "mouse" || event.relatedTarget !== null) return;
        pointerOutside = true;
        warn();
    });
    window.addEventListener("blur", warn);
    window.addEventListener("focus", () => { if (!pointerOutside) activity(); });
    document.addEventListener("visibilitychange", () => {
        if (document.hidden) warn();
        else if (!pointerOutside) activity();
    });
    window.addEventListener("pagehide", warn);

    form.addEventListener("submit", event => {
        event.preventDefault();
        if (warningEnd !== null || finished || updating) return;
        const selected = radios.find(radio => radio.checked);
        if (selected) update(true, selected.value);
    });

    const timer = window.setInterval(() => {
        if (finished) {
            window.clearInterval(timer);
            return;
        }
        const now = performance.now();
        if (now - lastActivity >= inactivityMs) warn();
        questionClock.textContent = Math.max(0, Math.ceil((questionEnd - now) / 1000)) + "s";
        warning.hidden = warningEnd === null;
        submit.disabled = updating || warningEnd !== null;
        if (updating || now < retryAfter) return;
        if (warningEnd !== null) {
            warningClock.textContent = Math.max(0, Math.ceil((warningEnd - now) / 1000));
            if (now >= warningEnd + 150 && !signalPending) update(false);
        } else if (now >= questionEnd + 150) {
            update(true, null);
        }
    }, 150);
})();
