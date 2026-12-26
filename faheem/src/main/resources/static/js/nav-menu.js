// The sidebar of students, teachers and admins (sidebar.css):
// 1. on a computer it opens and closes to just its icons, and the choice is
//    remembered (sidebar-boot.js applies it before the page paints);
// 2. closed, each icon shows its name in a tooltip;
// 3. on phones it slides in from the menu button and closes with its X, a
//    tap beside it, a swipe to the left, or Escape;
// 4. the dark/light switch always offers the opposite of what is on screen
//    (with "Match my device", only the browser knows which one that is);
// 5. the XP ring's value is remembered so the next page does not replay it.

// ---- 1 and 2. Computer: open / closed, and the tooltips ----
(() => {
    const root = document.documentElement;
    // "aside" matters: <html> also has data-sidebar while the sidebar is closed.
    const sidebar = document.querySelector("aside[data-sidebar]");
    const toggle = document.querySelector("[data-sidebar-toggle]");
    if (!sidebar || !toggle) return;
    const onComputer = window.matchMedia("(min-width: 1024px)");
    const calm = window.matchMedia("(prefers-reduced-motion: reduce)");
    const isCollapsed = () => root.getAttribute("data-sidebar") === "collapsed";
    let timer;

    function showState() {
        toggle.setAttribute("aria-expanded", !isCollapsed());
        toggle.setAttribute("aria-label", isCollapsed() ? "Open menu" : "Close menu");
    }
    toggle.addEventListener("click", () => {
        const collapse = !isCollapsed();
        hideTip();
        if (!calm.matches) {
            root.classList.add("sidebar-moving");
            clearTimeout(timer);
            timer = setTimeout(() => root.classList.remove("sidebar-moving"), 320);
        }
        if (collapse) root.setAttribute("data-sidebar", "collapsed");
        else root.removeAttribute("data-sidebar");
        try { localStorage.setItem("faheem-sidebar", collapse ? "collapsed" : "open"); } catch { /* not remembered */ }
        showState();
    });
    showState();

    // The tooltip sits in <body>, because the sidebar hides what sticks out.
    const tip = document.createElement("div");
    tip.className = "side-tip";
    tip.setAttribute("aria-hidden", "true");
    function hideTip() { tip.remove(); }
    function showTip(event) {
        if (!isCollapsed() || !onComputer.matches) return;
        const box = event.currentTarget.getBoundingClientRect();
        tip.textContent = event.currentTarget.dataset.tip || event.currentTarget.textContent.trim();
        tip.style.left = `${box.right + 14}px`;
        tip.style.top = `${box.top + box.height / 2}px`;
        document.body.append(tip);
    }
    sidebar.querySelectorAll(".side-link, [data-tip]").forEach(item => {
        item.addEventListener("mouseenter", showTip);
        item.addEventListener("focus", showTip);
        item.addEventListener("mouseleave", hideTip);
        item.addEventListener("blur", hideTip);
    });
    sidebar.addEventListener("scroll", hideTip, true);
})();

// ---- 3. Phones: the sliding menu ----
(() => {
    const sidebar = document.querySelector("aside[data-sidebar]");
    const openButton = document.querySelector("[data-sidebar-open]");
    const backdrop = document.querySelector("[data-sidebar-backdrop]");
    if (!sidebar || !openButton || !backdrop) return;
    const closeButton = sidebar.querySelector("[data-sidebar-close]");
    // The page behind the menu cannot be clicked or tabbed into.
    const behind = document.querySelectorAll("[data-sidebar-topbar], main");
    const isOpen = () => sidebar.dataset.open === "true";

    function show(open) {
        sidebar.dataset.open = open;
        backdrop.dataset.open = open;
        openButton.setAttribute("aria-expanded", open);
        document.documentElement.classList.toggle("sidebar-locked", open);
        behind.forEach(element => { element.inert = open; });
        (open ? closeButton : openButton).focus({ preventScroll: true });
    }
    openButton.addEventListener("click", () => show(true));
    closeButton.addEventListener("click", () => show(false));
    backdrop.addEventListener("click", () => show(false));
    document.addEventListener("keydown", event => { if (event.key === "Escape" && isOpen()) show(false); });

    let start;
    sidebar.addEventListener("touchstart", event => { start = event.touches[0]; }, { passive: true });
    sidebar.addEventListener("touchend", event => {
        const end = event.changedTouches[0];
        const left = start.clientX - end.clientX;
        if (isOpen() && left > 60 && left > Math.abs(start.clientY - end.clientY)) show(false);
    });
    // Turning a tablet can switch to the computer layout while it is open,
    // and the Back button can bring back a page that was left open.
    window.matchMedia("(min-width: 1024px)").addEventListener("change", () => { if (isOpen()) show(false); });
    window.addEventListener("pageshow", event => { if (event.persisted && isOpen()) show(false); });
})();

// ---- 4 and 5. Dark/light switch, XP ring ----
(() => {
    const next = document.querySelector("[data-theme-next]");
    const toggle = document.querySelector("[data-theme-toggle]");
    if (next && toggle) {
        const dark = document.documentElement.getAttribute("data-theme") === "dark";
        next.value = dark ? "light" : "dark";
        // "#nav-moon" for teachers, "#game-moon" for students: only the end changes.
        const icon = toggle.querySelector("use");
        icon.setAttribute("href", icon.getAttribute("href").replace(/moon|sun/, dark ? "sun" : "moon"));
        toggle.querySelector(".side-text").textContent = dark ? "Light mode" : "Dark mode";
    }
    const ring = document.querySelector("[data-nav-ring]");
    if (ring) sessionStorage.setItem("faheem-ring-xp", ring.style.getPropertyValue("--xp").trim());
})();

// The dashboard and practice scripts call this after an answer, so every
// copy of the numbers in the sidebar (and the XP ring) changes together.
window.updateNav = stats => {
    const set = (selector, value) => {
        if (value === undefined) return;
        document.querySelectorAll(selector).forEach(element => { element.textContent = value; });
    };
    const level = Number(stats.level);
    const xpThisLevel = Number(stats.totalXp) % 100;
    set("[data-nav-xp]", stats.totalXp);
    set("[data-nav-level]", stats.level);
    set("[data-nav-level-copy]", stats.level);
    set("[data-nav-next-level]", level + 1);
    set("[data-nav-xp-level]", xpThisLevel);
    set("[data-nav-streak]", stats.streak);
    const ring = document.querySelector("[data-nav-ring]");
    if (ring) {
        ring.style.setProperty("--xp", xpThisLevel);
        sessionStorage.setItem("faheem-ring-xp", xpThisLevel);
    }
    const bar = document.querySelector("[data-nav-xp-bar]");
    if (bar) bar.style.width = `${xpThisLevel}%`;
    if (window.checkLevelUp) window.checkLevelUp();
};
