// Level up: confetti and a "Level up!" card the first time a student is
// seen at a higher level than before.
//
// Loaded on every student page by student-classroom-nav.jspf. The level is
// read from the menu ([data-nav-level]). The dashboard and practice
// scripts call window.checkLevelUp() after they update the menu, so a
// level reached by answering a question is celebrated straight away.
//
// OUTSIDE COURSE BASICS: localStorage (the browser remembers the last level
// it showed for each student, so nothing new is stored on the server).
(() => {
    const levelEl = document.querySelector("[data-nav-level]");
    const account = document.querySelector("[data-student-id]");
    if (!levelEl || !account) return;
    const key = `faheem-level-${account.dataset.studentId}`;

    function check() {
        const level = parseInt(levelEl.textContent, 10);
        if (Number.isNaN(level)) return;
        const seen = parseInt(localStorage.getItem(key), 10);
        // The first visit only remembers the level; there is nothing to celebrate yet.
        if (Number.isNaN(seen) || level > seen) localStorage.setItem(key, level);
        if (!Number.isNaN(seen) && level > seen) celebrate(level);
    }

    function celebrate(level) {
        if (document.querySelector(".level-up")) return;
        const card = document.createElement("div");
        card.className = "level-up";
        card.setAttribute("role", "dialog");
        card.setAttribute("aria-labelledby", "level-up-title");

        const medal = document.createElement("span");
        medal.className = "level-up-medal";
        medal.setAttribute("aria-hidden", "true");
        medal.textContent = level;
        const title = document.createElement("h2");
        title.id = "level-up-title";
        title.textContent = "Level up!";
        const text = document.createElement("p");
        text.textContent = `You reached level ${level}. Keep it up!`;
        const close = document.createElement("button");
        close.className = "button";
        close.type = "button";
        close.textContent = "Awesome!";
        close.addEventListener("click", () => card.remove());
        card.append(medal, title, text, close);
        document.body.append(card);
        close.focus();

        // Confetti: small coloured pieces that fall once; CSS does the falling.
        const colours = ["#5b42c3", "#f59e0b", "#20b8a5", "#e87979", "#8b72e8"];
        for (let i = 0; i < 40; i++) {
            const piece = document.createElement("span");
            piece.className = "confetti";
            piece.setAttribute("aria-hidden", "true");
            piece.style.left = `${Math.random() * 100}vw`;
            piece.style.background = colours[i % colours.length];
            piece.style.animationDelay = `${Math.random() * 0.6}s`;
            piece.style.animationDuration = `${2 + Math.random() * 1.5}s`;
            document.body.append(piece);
            setTimeout(() => piece.remove(), 4500);
        }
    }

    window.checkLevelUp = check;
    check();
})();
