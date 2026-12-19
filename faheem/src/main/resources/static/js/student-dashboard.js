// Student dashboard: the daily challenge and the quests that follow it.
//
// The challenge shows one coloured tile per answer. After the student
// answers, the result shows for a moment and then the card goes away until
// the next day's question; the page asks again when that one is due.
(() => {
    const challenge = document.querySelector("#daily-challenge");
    if (!challenge) return;
    const form = challenge.querySelector("form");
    const fieldset = form.querySelector("fieldset");
    const choices = form.querySelector("[data-challenge-choices]");
    const reward = challenge.querySelector("[data-challenge-reward]");
    const status = challenge.querySelector("[data-challenge-status]");
    const progress = document.querySelector("#level-progress");
    let date;
    let timer;
    let busy = false;

    // One big coloured tile per answer. The radio stays inside the label, so
    // the keyboard and the form work as usual; the span is the tile.
    function tile(choice, index) {
        const option = document.createElement("input");
        option.type = "radio";
        option.name = "choice";
        option.value = index;
        option.required = true;
        option.className = "peer sr-only";
        const text = document.createElement("span");
        text.className = `answer-tile answer-${index} flex min-h-[3.5rem] items-center gap-3 rounded-2xl px-5 py-2.5 text-lg font-bold shadow-[0_5px_0_rgba(0,0,0,.25)] transition hover:brightness-110 peer-checked:ring-4 peer-checked:ring-ink peer-checked:ring-offset-2 peer-checked:ring-offset-card peer-focus-visible:ring-4 peer-focus-visible:ring-brand`;
        text.textContent = choice;
        const label = document.createElement("label");
        label.className = "block cursor-pointer";
        label.append(option, text);
        return label;
    }

    async function refresh(body) {
        if (busy) return;
        busy = true;
        clearTimeout(timer);
        fieldset.disabled = true;
        try {
            const response = await fetch(form.action, {
                method: body ? "POST" : "GET",
                body,
                cache: "no-store",
                headers: { Accept: "application/json" }
            });
            if (response.redirected && new URL(response.url).pathname.endsWith("/login")) {
                location.assign(response.url);
                return;
            }
            if (!response.ok || response.redirected) throw new Error("Challenge request failed");
            const current = await response.json();
            if (date !== current.date) {
                fieldset.querySelector("legend").textContent = current.prompt;
                choices.replaceChildren(...current.choices.map(tile));
                date = current.date;
            }
            const answered = current.correct != null;
            reward.textContent = `+${current.bonusXp} XP`;
            reward.hidden = answered;
            if (answered && body) {
                // Just answered: say how it went, then put the card away.
                form.hidden = true;
                status.textContent = current.correct ? `Correct! You earned +${current.bonusXp} XP.`
                    : "Not this time. A new challenge comes tomorrow!";
                if (current.correct) popXp(`+${current.bonusXp} XP`, status);
                setTimeout(() => { challenge.hidden = true; }, 2600);
            } else {
                // Answered earlier (or a new day's question): hide or show it.
                challenge.hidden = answered;
                form.hidden = answered;
                status.textContent = "";
            }
            if (answered) markChallengeQuestDone();
            showStats(current);
            timer = setTimeout(refresh, Math.max(250, current.refreshAfterMs));
        } catch {
            status.textContent = "Could not update the challenge. Trying again shortly.";
            timer = setTimeout(refresh, 15000);
        } finally {
            busy = false;
            fieldset.disabled = false;
        }
    }

    // The same numbers on the top bar and the level card.
    function showStats(current) {
        if (window.updateNav) window.updateNav(current);
        const xpThisLevel = current.totalXp % 100;
        document.querySelector("[data-player-streak]").textContent = current.streak;
        document.querySelector("[data-strip-level]").textContent = current.level;
        document.querySelector("[data-strip-level-text]").textContent = current.level;
        document.querySelector("[data-xp-to-next]").textContent = 100 - xpThisLevel;
        document.querySelector('label[for="level-progress"]').textContent = `Progress to level ${current.level + 1}`;
        document.querySelector("#xp-this-level").textContent = `${xpThisLevel} / 100 XP`;
        progress.value = xpThisLevel;
        // Today counts as a studied day once the challenge is answered.
        const today = document.querySelector('[data-week-day][data-today="true"]');
        if (current.correct != null && today) {
            today.dataset.active = "true";
            today.querySelector("[data-week-day-state]").textContent = "studied";
            // The weekly goal ring (student-widgets.js) counts the days again.
            document.dispatchEvent(new CustomEvent("faheem:week-changed"));
        }
    }

    // Answering the challenge completes the first quest; once every quest is
    // done, the chest button can be pressed.
    function markChallengeQuestDone() {
        const quest = document.querySelector("[data-quest-challenge]");
        if (!quest || quest.hasAttribute("data-quest-done")) return;
        quest.setAttribute("data-quest-done", "");
        quest.classList.remove("border-line", "bg-canvas");
        quest.classList.add("border-good", "bg-good-tint");
        const check = quest.querySelector("[data-quest-check]");
        check.classList.remove("border-line", "text-transparent");
        check.classList.add("border-good", "bg-good", "text-white");
        quest.querySelector("[data-quest-state]").textContent = "Done";
        const all = document.querySelectorAll("[data-quest]").length;
        const done = document.querySelectorAll("[data-quest-done]").length;
        document.querySelector("[data-quests-done]").textContent = done;
        const chest = document.querySelector("[data-chest-button]");
        if (chest && done === all) chest.disabled = false;
    }

    // A "+10 XP" that floats up and fades out. The status line already
    // says it for screen readers, so the pop is hidden from them.
    function popXp(text, anchor) {
        const pop = document.createElement("span");
        pop.className = "xp-pop";
        pop.textContent = text;
        pop.setAttribute("aria-hidden", "true");
        const box = anchor.getBoundingClientRect();
        pop.style.left = `${box.left + 80}px`;
        pop.style.top = `${box.top}px`;
        document.body.append(pop);
        setTimeout(() => pop.remove(), 1600);
    }

    form.addEventListener("submit", event => {
        event.preventDefault();
        const body = new URLSearchParams(new FormData(form));
        body.set("date", date);
        refresh(body);
    });
    document.addEventListener("visibilitychange", () => {
        if (!document.hidden) refresh();
    });
    window.addEventListener("pageshow", event => {
        if (event.persisted) refresh();
    });
    refresh();
})();
