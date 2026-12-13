// Runs in <head> before the page paints (not deferred).
// The opening book (auth-book.jsp) plays once per browser session. If it
// already played in this tab session, or the device asks for less motion,
// the "no-splash" class hides it before anything is drawn, so it never flashes.
// OUTSIDE BASICS: sessionStorage and matchMedia.
(() => {
    let seen = false;
    try { seen = sessionStorage.getItem("faheem-splash") === "seen"; } catch (ignored) { /* storage blocked */ }
    if (seen || matchMedia("(prefers-reduced-motion: reduce)").matches) {
        document.documentElement.classList.add("no-splash");
    }
})();
