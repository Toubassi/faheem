// Menu helpers for students and teachers:
// 1. the profile menu closes when you click outside it or press Escape;
// 2. the dark/light switch always offers the opposite of what is on screen
//    (with "Match my device", only the browser knows which one that is);
// 3. on phones the student sidebar slides in from the menu button and
//    closes with its X, a tap beside it, or Escape;
// 4. on a computer the sidebar opens and closes to just its icons, and the
//    choice is remembered (sidebar-boot.js applies it before the page paints);
// 5. the XP ring's value is remembered so the next page does not replay it.
(() => {
    const root = document.documentElement;
    const toggle = document.querySelector("[data-sidebar-toggle]");
    const isCollapsed = () => root.getAttribute("data-sidebar") === "collapsed";
    const showState = () => {
        if (!toggle) return;
        toggle.setAttribute("aria-expanded", !isCollapsed());
        toggle.querySelector("[data-sidebar-toggle-icon]").textContent = isCollapsed() ? "\u00BB" : "\u00AB";
        toggle.querySelector(".sidebar-label").textContent = isCollapsed() ? "Open menu" : "Close menu";
        toggle.title = isCollapsed() ? "Open menu" : "Close menu";
    };
    const setCollapsed = collapsed => {
        if (collapsed) root.setAttribute("data-sidebar", "collapsed");
        else root.removeAttribute("data-sidebar");
        localStorage.setItem("faheem-sidebar", collapsed ? "collapsed" : "open");
        const profile = document.querySelector("[data-profile-menu]");
        if (collapsed && profile) profile.open = false;
        showState();
    };
    if (toggle) {
        showState();
        toggle.addEventListener("click", () => setCollapsed(!isCollapsed()));
        // The settings need room: clicking the profile circle opens the sidebar first.
        const summary = document.querySelector("[data-profile-menu] summary");
        if (summary) summary.addEventListener("click", () => { if (isCollapsed()) setCollapsed(false); });
    }
    const ring = document.querySelector("[data-nav-ring]");
    if (ring) sessionStorage.setItem("faheem-ring-xp", ring.style.getPropertyValue("--xp").trim());
})();

(() => {
    const sidebar = document.querySelector("[data-sidebar]");
    const openButton = document.querySelector("[data-sidebar-open]");
    const backdrop = document.querySelector("[data-sidebar-backdrop]");
    const showSidebar = open => {
        sidebar.dataset.open = open;
        backdrop.classList.toggle("hidden", !open);
        openButton.setAttribute("aria-expanded", open);
        if (open) sidebar.querySelector("a, button, summary").focus();
        else openButton.focus();
    };
    if (sidebar && openButton && backdrop) {
        openButton.addEventListener("click", () => showSidebar(true));
        backdrop.addEventListener("click", () => showSidebar(false));
        sidebar.querySelector("[data-sidebar-close]").addEventListener("click", () => showSidebar(false));
        document.addEventListener("keydown", event => {
            if (event.key === "Escape" && sidebar.dataset.open === "true") showSidebar(false);
        });
    }

    const menu = document.querySelector("[data-profile-menu]");
    if (menu) {
        document.addEventListener("click", event => {
            if (menu.open && !menu.contains(event.target)) menu.open = false;
        });
        document.addEventListener("keydown", event => {
            if (event.key === "Escape" && menu.open) {
                menu.open = false;
                menu.querySelector("summary").focus();
            }
        });
    }

    const next = document.querySelector("[data-theme-next]");
    const toggle = document.querySelector("[data-theme-toggle]");
    if (next && toggle) {
        const dark = document.documentElement.getAttribute("data-theme") === "dark";
        next.value = dark ? "light" : "dark";
        // The words sit in .sidebar-label so a closed sidebar shows only the icon.
        toggle.innerHTML = dark
            ? '<span class="w-6 text-center text-xl" aria-hidden="true">&#x2600;&#xFE0F;</span><span class="sidebar-label">Light mode</span>'
            : '<span class="w-6 text-center text-xl" aria-hidden="true">&#x1F319;</span><span class="sidebar-label">Dark mode</span>';
        toggle.title = dark ? "Light mode" : "Dark mode";
    }
})();

// The dashboard and practice scripts call this after an answer, so every
// copy of the numbers in the top bar (and the XP ring) changes together.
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
