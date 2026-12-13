// The assessment page (student-assessment-take.jsp).
// Every question is in the same form; this script only shows one at a time
// with Previous / Next and the numbered dots, so answers are never lost
// while moving around. Answers are also kept in sessionStorage, so a page
// reload keeps them too. The server does all the scoring.
// OUTSIDE BASICS: sessionStorage (values the browser keeps for this tab).
(() => {
    const form = document.querySelector("[data-assessment-form]");
    if (!form) return;
    const questions = [...form.querySelectorAll("[data-question]")];
    const dots = document.querySelector("[data-question-dots]");
    const prev = form.querySelector("[data-prev]");
    const next = form.querySelector("[data-next]");
    const send = form.querySelector("[data-send]");
    const note = form.querySelector("[data-unanswered]");
    const counter = document.querySelector("[data-answered-count]");
    const storeKey = "faheem-assessment-" + form.dataset.assessmentId;
    let current = 0;
    let warned = false;

    const answered = q => q.querySelector("input[type=radio]:checked") !== null;
    const unanswered = () => questions.filter(q => !answered(q));

    // Put back answers from before a reload.
    try {
        const saved = JSON.parse(sessionStorage.getItem(storeKey) || "{}");
        Object.entries(saved).forEach(([name, value]) => {
            const input = form.querySelector(`input[name="${CSS.escape(name)}"][value="${CSS.escape(value)}"]`);
            if (input) input.checked = true;
        });
    } catch (ignored) { /* a broken saved value is simply ignored */ }

    function save() {
        const values = {};
        form.querySelectorAll("input[type=radio]:checked").forEach(input => { values[input.name] = input.value; });
        sessionStorage.setItem(storeKey, JSON.stringify(values));
    }

    function show(index) {
        current = Math.max(0, Math.min(index, questions.length - 1));
        questions.forEach((q, i) => { q.hidden = i !== current; });
        prev.disabled = current === 0;
        next.classList.toggle("hidden", current === questions.length - 1);
        next.classList.toggle("inline-flex", current !== questions.length - 1);
        refresh();
    }

    function refresh() {
        dots.querySelectorAll("[data-goto]").forEach((dot, i) => {
            dot.dataset.answered = answered(questions[i]);
            dot.dataset.current = i === current;
            if (i === current) dot.setAttribute("aria-current", "step"); else dot.removeAttribute("aria-current");
        });
        const done = questions.length - unanswered().length;
        counter.textContent = done + " / " + questions.length + " answered";
    }

    // Turn on the one-at-a-time view.
    dots.classList.remove("hidden");
    dots.classList.add("flex");
    prev.classList.remove("hidden");
    prev.classList.add("inline-flex");
    show(0);

    prev.addEventListener("click", () => show(current - 1));
    next.addEventListener("click", () => show(current + 1));
    dots.addEventListener("click", event => {
        const dot = event.target.closest("[data-goto]");
        if (dot) show(Number(dot.dataset.goto));
    });
    form.addEventListener("change", () => {
        save();
        refresh();
        warned = false;
        note.hidden = true;
    });

    form.addEventListener("submit", event => {
        const blank = unanswered();
        if (blank.length > 0 && !warned) {
            event.preventDefault();
            warned = true;
            note.hidden = false;
            note.textContent = (blank.length === 1 ? "1 question has" : blank.length + " questions have")
                + " no answer yet. Press Send again to send anyway.";
            show(questions.indexOf(blank[0]));
            return;
        }
        // One click only: the button turns off while the form is sent.
        send.disabled = true;
        send.textContent = "Sending...";
        sessionStorage.removeItem(storeKey);
    });
})();
