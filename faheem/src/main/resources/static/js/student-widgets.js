// The dashboard widgets (student-dashboard.jsp): the greeting, the weekly
// goal ring and the subject progress bars. The daily challenge and the
// quests are in student-dashboard.js.

// ---- 1. "Good morning / afternoon / evening" from the device's clock ----
(() => {
    const greeting = document.querySelector("[data-greeting]");
    if (!greeting) return;
    const hour = new Date().getHours();
    greeting.textContent = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
})();

// ---- 2. Weekly goal ----
// The student picks 3, 5 or 7 days. The choice is kept in this browser only
// (localStorage, one value per student), so the server is not involved.
(() => {
    const widget = document.querySelector("[data-weekly-goal]");
    if (!widget) return;
    const days = Array.from(document.querySelectorAll("[data-week-day]"));
    const ring = widget.querySelector("[data-goal-ring]");
    const options = Array.from(widget.querySelectorAll('input[name="weekly-goal"]'));
    const storeKey = "faheem-weekly-goal-" + widget.dataset.studentId;

    function message(done, goal) {
        const missing = goal - done;
        if (missing <= 0) return "Goal reached! Amazing work this week.";
        const today = days.findIndex(day => day.dataset.today === "true");
        const daysLeft = days.slice(today).filter(day => day.dataset.active !== "true").length;
        // Late in the week the goal can be out of reach: encourage, do not scold.
        if (missing > daysLeft) return "Every day counts. A fresh week starts on Monday!";
        return missing === 1 ? "Just 1 more day to reach your goal!" : missing + " more days to reach your goal.";
    }

    function show() {
        const goal = Number(options.find(option => option.checked).value);
        const done = days.filter(day => day.dataset.active === "true").length;
        ring.style.setProperty("--goal", Math.min(100, done * 100 / goal));
        widget.querySelector("[data-goal-done]").textContent = done;
        widget.querySelector("[data-goal-total]").textContent = goal;
        widget.querySelector("[data-goal-message]").textContent = message(done, goal);
    }

    let saved = null;
    try { saved = localStorage.getItem(storeKey); } catch { /* storage blocked: use the default */ }
    const savedOption = options.find(option => option.value === saved);
    if (savedOption) savedOption.checked = true;

    widget.addEventListener("change", () => {
        try { localStorage.setItem(storeKey, options.find(option => option.checked).value); } catch { /* not saved */ }
        show();
    });
    // student-dashboard.js says when today just became a studied day.
    document.addEventListener("faheem:week-changed", show);
    show();
})();

// ---- 3. Subject progress ----
// The dashboard's data has no percentages, but the My subjects page does.
// This loads that page in the background and reads the numbers from its
// cards (fetch + DOMParser, as student-tutor.js does).
(() => {
    const list = document.querySelector("[data-subject-progress]");
    if (!list) return;
    const rows = Array.from(list.querySelectorAll("[data-subject-row]"));
    const note = document.querySelector("[data-subject-progress-note]");

    function fill(row, card) {
        const started = row.dataset.started === "true";
        const mastery = started ? Number(card.dataset.mastery) : 0;
        row.classList.remove("band-new");
        row.classList.add("band-" + (started ? card.dataset.band : "new"));
        row.querySelector("[data-percent]").textContent = started ? mastery + "%" : "New";
        row.querySelector("[data-band]").textContent = started ? card.dataset.bandLabel : "Not started yet";
        row.querySelector("[data-bar]").style.setProperty("--value", mastery);
    }

    async function load() {
        try {
            const response = await fetch(list.dataset.source, { cache: "no-store" });
            if (!response.ok || response.redirected) throw new Error("Subjects request failed");
            const page = new DOMParser().parseFromString(await response.text(), "text/html");
            for (const row of rows) {
                const card = page.querySelector(`[data-subject-card="${row.dataset.subjectRow}"]`);
                if (!card) throw new Error("Subject missing");
                fill(row, card);
            }
        } catch {
            // The names still link to each subject; only the numbers are missing.
            rows.forEach(row => { row.querySelector("[data-band]").textContent = "Open to see your progress"; });
            note.hidden = false;
        } finally {
            list.removeAttribute("aria-busy");
        }
    }
    if (rows.length) load();
})();
