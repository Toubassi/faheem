// Runs in <head> before the page paints (not deferred), like theme-boot.js.
// 1. Closes the student sidebar right away if it was closed last time, so it
//    does not flash open on every page.
// 2. Tells the XP ring where it was on the last page, so it only grows when
//    the XP really changed instead of replaying on every page.
// Outside the course basics: localStorage / sessionStorage (small values the
// browser keeps between pages).
(() => {
    const root = document.documentElement;
    if (localStorage.getItem("faheem-sidebar") === "collapsed") root.setAttribute("data-sidebar", "collapsed");
    const lastXp = sessionStorage.getItem("faheem-ring-xp");
    if (lastXp !== null) root.style.setProperty("--xp-from", lastXp);
})();
