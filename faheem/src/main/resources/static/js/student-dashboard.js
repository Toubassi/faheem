(() => {
    const challenge = document.querySelector("#daily-challenge");
    if (challenge) {
        const form = challenge.querySelector("form");
        const fieldset = form.querySelector("fieldset");
        const choices = form.querySelector("[data-challenge-choices]");
        const reward = challenge.querySelector("[data-challenge-reward]");
        const status = challenge.querySelector("[role=status]");
        const progress = document.querySelector("#level-progress");
        let date;
        let timer;
        let busy = false;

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
                    choices.replaceChildren(...current.choices.map((choice, index) => {
                        const option = document.createElement("input");
                        option.type = "radio";
                        option.name = "choice";
                        option.value = index;
                        option.required = true;
                        const label = document.createElement("label");
                        label.append(option, choice);
                        return label;
                    }));
                    date = current.date;
                }
                form.hidden = current.correct != null;
                reward.textContent = `+${current.bonusXp} XP`;
                reward.hidden = false;
                const message = current.correct === true ? `Correct! You earned +${current.bonusXp} XP.`
                    : current.correct === false ? "Incorrect. Come back tomorrow for the next challenge."
                    : body && body.get("date") !== date ? "A new daily challenge is ready." : "";
                if (status.textContent !== message) status.textContent = message;
                const xpThisLevel = current.totalXp % 100;
                document.querySelector(".student-account .xp-badge").textContent = `${current.totalXp} XP`;
                document.querySelector(".student-account .level-badge").textContent = `Level ${current.level}`;
                document.querySelector('label[for="level-progress"]').textContent = `Progress to level ${current.level + 1}`;
                document.querySelector("#xp-this-level").textContent = `${xpThisLevel} / 100 XP`;
                progress.value = xpThisLevel;
                timer = setTimeout(refresh, Math.max(250, current.refreshAfterMs));
            } catch {
                status.textContent = "Could not update the challenge. Trying again shortly.";
                timer = setTimeout(refresh, 15000);
            } finally {
                busy = false;
                fieldset.disabled = false;
            }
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
    }

    function openSubject(hash) {
        const subject = document.getElementById(hash.slice(1));
        if (subject?.matches("details.subject-card")) subject.open = true;
    }

    document.querySelectorAll('a[href^="#subject-"]').forEach(link => {
        link.addEventListener("click", () => openSubject(link.hash));
    });
    window.addEventListener("hashchange", () => openSubject(location.hash));
    openSubject(location.hash);

    // Read the existing monthly results. A blank month remains empty on the chart.
    if (typeof window.Chart !== "function") return;
    document.querySelectorAll("[data-school-chart]").forEach(panel => {
        const container = panel.querySelector(".school-chart-canvas");
        const summary = panel.querySelector(".month-chart");
        const months = Array.from(summary.querySelectorAll("[data-month]"));
        container.hidden = false;
        new window.Chart(container.querySelector("canvas"), {
            type: "bar",
            data: {
                labels: months.map(month => month.dataset.month),
                datasets: [{
                    label: "Average score",
                    data: months.map(month => month.dataset.score === "" ? null : Number(month.dataset.score)),
                    backgroundColor: "#50846f",
                    borderRadius: 5
                }]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: { callbacks: { label: item => `Average score: ${item.raw}%` } }
                },
                scales: { y: { min: 0, max: 100, ticks: { callback: value => `${value}%` } } }
            }
        });
        summary.classList.add("chart-text-alternative");
    });
})();
