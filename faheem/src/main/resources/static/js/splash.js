// The opening book before the sign-in page (auth-book.jsp, splash.css).
// The animation itself is CSS. This file remembers that it played (so it
// shows once per browser session), lets a click or a key skip it, and
// removes it when it is over so it can never block the sign-in form.
(() => {
    const splash = document.querySelector("[data-splash]");
    if (!splash || document.documentElement.classList.contains("no-splash")) {
        if (splash) splash.remove();
        return;
    }
    try { sessionStorage.setItem("faheem-splash", "seen"); } catch (ignored) { /* storage blocked */ }
    const main = document.querySelector("main");
    if (main) main.inert = true;

    let done = false;
    function finish() {
        if (done) return;
        done = true;
        if (main) main.inert = false;
        splash.remove();
        const field = document.getElementById("identifier");
        if (field && !document.querySelector("[data-page='login'][inert]")) field.focus({ preventScroll: true });
    }
    function skip() {
        splash.classList.add("is-leaving");
        setTimeout(finish, 350);
    }
    // The last CSS animation (the fade out) ends the splash.
    splash.addEventListener("animationend", event => { if (event.animationName === "splash-out") finish(); });
    splash.addEventListener("click", skip);
    document.addEventListener("keydown", skip, { once: true });
    // A safety net: whatever happens, the sign-in page is usable after 4 s.
    setTimeout(finish, 4000);
})();
