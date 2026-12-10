(() => {
    // Only an active assessment has timers. Remaining time comes from the server.
    const form = document.getElementById("timed-assessment");
    if (!form) return;
    const csrf = document.getElementById("exam-csrf");
    const warning = document.getElementById("assessment-warning");
    const questionClock = document.getElementById("question-clock");
    const warningClock = document.getElementById("warning-clock");
    const connection = document.getElementById("assessment-connection");
    const submit = form.querySelector("button[type=submit]");
    const questionEnd = performance.now() + Number(form.dataset.questionMs);
    const inactivityMs = 30_000;
    let lastActivity = performance.now();
    let warningEnd = Number(form.dataset.warningMs) >= 0
        ? performance.now() + Number(form.dataset.warningMs) : null;
    let pointerOutside = false;
    let submitted = false;
    let signalPending = false;
    let latestSignal;
    let signalVersion = 0;

    // Report browser events to the server. Serialize transitions to avoid a stale return clearing a later warning.
    async function signal(away) {
        latestSignal = away;
        signalVersion++;
        if (signalPending || submitted) return;
        signalPending = true;
        const version = signalVersion;
        try {
            const body = new URLSearchParams({away: String(away)});
            body.set(csrf.name, csrf.value);
            const result = await fetch(form.dataset.presence, {
                method: "POST", body, keepalive: true, credentials: "same-origin"
            });
            if (result.redirected && new URL(result.url).pathname.endsWith("/login")) {
                submitted = true;
                location.assign(result.url);
                return;
            }
            if (!result.ok) throw new Error("Presence unavailable");
            const state = await result.json();
            if (state.abandoned) {
                submitted = true;
                location.replace(form.dataset.session);
                return;
            }
            connection.hidden = true;
            if (version === signalVersion) {
                warningEnd = state.warningMillis >= 0 ? performance.now() + state.warningMillis : null;
            }
        } catch (error) {
            connection.hidden = false;
        } finally {
            signalPending = false;
            if (version !== signalVersion && !submitted) signal(latestSignal);
        }
    }

    // Leaving the viewport, switching tabs, and losing focus all start the same grace period.
    function warn() {
        if (submitted || warningEnd !== null) return;
        warningEnd = performance.now() + 10_000;
        signal(true);
    }

    // Keyboard and touch count as activity as well as pointer movement.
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

    // Pause the submit button during a warning. An expired question goes to the server as a timeout.
    form.addEventListener("submit", event => {
        if (warningEnd !== null || submitted) {
            event.preventDefault();
            return;
        }
        submitted = true;
    });

    const timer = window.setInterval(() => {
        if (submitted) {
            window.clearInterval(timer);
            return;
        }
        const now = performance.now();
        if (now - lastActivity >= inactivityMs) warn();
        questionClock.textContent = Math.max(0, Math.ceil((questionEnd - now) / 1000)) + "s";
        warning.hidden = warningEnd === null;
        submit.disabled = warningEnd !== null;
        if (warningEnd !== null) {
            warningClock.textContent = Math.max(0, Math.ceil((warningEnd - now) / 1000));
            if (now >= warningEnd + 150 && !signalPending) {
                submitted = true;
                location.replace(form.dataset.session);
            }
        } else if (now >= questionEnd + 150) {
            submitted = true;
            form.submit();
        }
    }, 150);
})();
