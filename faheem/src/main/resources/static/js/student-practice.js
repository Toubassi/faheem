(() => {
    const practice = document.getElementById("practice");
    if (!practice) return;
    const notice = document.getElementById("practice-notice");
    let busy = false;

    async function update(url, body) {
        if (busy) return;
        busy = true;
        practice.setAttribute("aria-busy", "true");
        const button = practice.querySelector('button[type="submit"]');
        if (button) button.disabled = true;
        notice.hidden = true;
        try {
            const response = await fetch(url, {
                method: body ? "POST" : "GET",
                body,
                cache: "no-store",
                headers: { "X-Requested-With": "XMLHttpRequest" }
            });
            if (response.redirected && new URL(response.url).pathname.endsWith("/login")) {
                location.assign(response.url);
                return;
            }
            if (!response.ok || response.redirected) throw new Error();
            const result = new DOMParser().parseFromString(await response.text(), "text/html");
            const panel = result.getElementById("practice-panel");
            if (!panel) throw new Error();
            practice.replaceChildren(panel);
            for (const [selector, value] of [
                [".student-account .xp-badge", `${panel.dataset.xp} XP`],
                [".student-account .level-badge", `Level ${panel.dataset.level}`],
                [".student-account .streak-badge", `${panel.dataset.streak}-day streak`]
            ]) {
                const badge = document.querySelector(selector);
                if (badge) badge.textContent = value;
            }
            panel.focus();
        } catch {
            notice.textContent = "Could not update practice. Please try again.";
            notice.hidden = false;
        } finally {
            practice.removeAttribute("aria-busy");
            if (button) button.disabled = false;
            busy = false;
        }
    }

    practice.addEventListener("submit", event => {
        event.preventDefault();
        const form = event.target;
        update(form.action, new URLSearchParams(new FormData(form)));
    });

    practice.addEventListener("click", event => {
        const link = event.target.closest("[data-practice-next]");
        if (!link || event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        update(link.href);
    });
})();
