// The Level / XP card on the dashboard: shown once per sign-in, it fades
// out after 30 seconds and then leaves the page. The server decides whether
// it shows at all; this only takes it away.
(() => {
    const card = document.querySelector("[data-level-card]");
    if (!card || card.hidden) return;
    setTimeout(() => {
        card.classList.add("opacity-0");
        setTimeout(() => { card.hidden = true; }, 1000);
    }, 30000);
})();
