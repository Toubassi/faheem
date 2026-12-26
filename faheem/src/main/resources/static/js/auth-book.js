(() => {
    const book = document.getElementById("auth-book");
    const layer = book.querySelector(".turn-layer");
    const shadow = book.querySelector(".turn-shadow");
    const pages = Object.fromEntries(
        Array.from(book.querySelectorAll("[data-page]"), page => [page.dataset.page, page])
    );
    const narrow = matchMedia("(max-width: 720px)");
    const reducedMotion = matchMedia("(prefers-reduced-motion: reduce)");
    // The register page no longer has a form (registration is closed), so the
    // path comes from the "How to get one" link instead.
    const registerPath = new URL(pages.login.querySelector('[data-auth-page="register"]').href).pathname;
    let frame;
    let current = book.dataset.currentPage;

    function settle(focusHeading = false) {
        cancelAnimationFrame(frame);
        frame = undefined;
        layer.hidden = true;
        layer.replaceChildren();
        shadow.style.opacity = 0;
        book.classList.remove("is-turning");
        for (const [name, page] of Object.entries(pages)) {
            page.inert = name !== current;
            if (page.inert) page.setAttribute("aria-hidden", "true");
            else page.removeAttribute("aria-hidden");
        }
        if (focusHeading) pages[current].querySelector("h1").focus({ preventScroll: true });
    }

    function makeFace(page, width, offset, back) {
        const face = document.createElement("div");
        face.className = back ? "strip-face strip-back" : "strip-face";
        const copy = page.cloneNode(true);
        copy.removeAttribute("aria-labelledby");
        copy.removeAttribute("aria-hidden");
        copy.style.width = width + "px";
        copy.style.left = -offset + "px";
        copy.querySelectorAll("[id], [for]").forEach(element => {
            element.removeAttribute("id");
            element.removeAttribute("for");
        });
        copy.querySelectorAll("input").forEach(input => {
            input.removeAttribute("name");
            if (input.type === "password" || input.type === "hidden") input.value = "";
        });
        face.append(copy);
        return face;
    }

    // Show / hide the password. It is hidden again before the form is sent and
    // before the page turns, so a readable password is never copied or left open.
    const password = document.getElementById("login-password");
    const toggle = book.querySelector("[data-password-toggle]");
    function showPassword(visible) {
        password.type = visible ? "text" : "password";
        toggle.textContent = visible ? "Hide" : "Show";
        toggle.setAttribute("aria-label", visible ? "Hide password" : "Show password");
        toggle.setAttribute("aria-pressed", visible);
    }
    toggle.hidden = false;
    toggle.addEventListener("click", () => {
        showPassword(password.type === "password");
        password.focus();
    });
    password.form.addEventListener("submit", () => showPassword(false));

    // Student / Teacher: both use the same form. The buttons only change what the
    // first field is called. The choice is kept for this tab, so a teacher who
    // mistypes the password does not come back to the student wording.
    const picker = book.querySelector("[data-role-picker]");
    const roleButtons = Array.from(picker.querySelectorAll("[data-role]"));
    const identifier = document.getElementById("identifier");
    const roles = {
        student: { label: "Username", placeholder: "student123", hint: "The username your teacher gave you." },
        teacher: { label: "Email", placeholder: "you@example.com", hint: "Teachers and admins sign in with their email." }
    };
    function chooseRole(role) {
        roleButtons.forEach(button => button.setAttribute("aria-pressed", button.dataset.role === role));
        book.querySelector("[data-identifier-label]").textContent = roles[role].label;
        book.querySelector("[data-identifier-hint]").textContent = roles[role].hint;
        identifier.placeholder = roles[role].placeholder;
        try { sessionStorage.setItem("faheem-role", role); } catch (ignored) { /* storage blocked */ }
    }
    let savedRole;
    try { savedRole = sessionStorage.getItem("faheem-role"); } catch (ignored) { /* storage blocked */ }
    chooseRole(savedRole === "teacher" ? "teacher" : "student");
    picker.hidden = false;
    roleButtons.forEach(button => button.addEventListener("click", () => chooseRole(button.dataset.role)));

    function turn(forward) {
        // On a phone the map sits above the page, so the turning paper covers only the page.
        for (const part of [layer, shadow]) {
            part.style.top = pages.login.offsetTop + "px";
            part.style.height = pages.login.offsetHeight + "px";
        }
        const width = pages.login.offsetWidth;
        const singlePage = narrow.matches;
        const stripCount = 18;
        const step = width / stripCount;
        const strips = Array.from({ length: stripCount }, (_, index) => {
            const strip = document.createElement("div");
            strip.className = "paper-strip";
            const stripWidth = index === stripCount - 1 ? step : step + .35;
            strip.style.width = stripWidth + "px";
            strip.append(
                makeFace(pages.login, width, index * step, false),
                makeFace(pages.register, width, width - index * step - stripWidth, true)
            );
            return strip;
        });
        layer.replaceChildren(...strips);
        layer.hidden = false;
        for (const page of Object.values(pages)) {
            page.inert = true;
            page.setAttribute("aria-hidden", "true");
        }
        book.classList.add("is-turning");

        const start = performance.now();
        function draw(now) {
            const time = Math.min(1, Math.max(0, (now - start) / 780));
            const eased = time * time * (3 - 2 * time);
            const position = forward ? eased : 1 - eased;
            const lift = Math.sin(Math.PI * position);
            // A one-page book shifts the hinge so both resting faces fit in the same space.
            let x = singlePage ? width * position : pages.login.offsetLeft;
            let z = 2;
            const hinge = x;

            // Each strip follows the tangent of the paper, with more flex toward the free edge.
            strips.forEach((strip, index) => {
                const distance = (index + .5) / stripCount;
                const angle = -Math.PI * position + lift * (.66 - 1.32 * distance ** 1.35);
                strip.style.transform = "translate3d(" + x + "px, 0, " + z + "px) rotateY(" + angle + "rad)";
                strip.style.setProperty("--shade", lift * (.04 + .21 * distance));
                x += Math.cos(angle) * step;
                z -= Math.sin(angle) * step;
            });
            shadow.style.opacity = lift * .78;
            shadow.style.background = "radial-gradient(ellipse " + (width * .85) +
                "px 85% at " + ((hinge + x) / 2) + "px 50%, #432e6490, transparent 72%)";
            if (time < 1) frame = requestAnimationFrame(draw);
            else settle(true);
        }
        draw(start);
    }

    function showPage(next) {
        if (next === current) return;
        settle();
        showPassword(false);
        book.classList.add("no-cover");
        current = next;
        const registering = current === "register";
        document.title = (registering ? "Teacher accounts" : "Sign in") + " | Faheem";
        if (reducedMotion.matches) settle(true);
        else turn(registering);
    }

    book.addEventListener("click", event => {
        const link = event.target.closest("[data-auth-page]");
        if (!link || link.dataset.authPage === current || event.defaultPrevented || event.button !== 0 ||
            event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        history.pushState(null, "", link.href);
        showPage(link.dataset.authPage);
    });
    window.addEventListener("popstate", () => {
        showPage(window.location.pathname === registerPath ? "register" : "login");
    });
    window.addEventListener("resize", () => {
        if (frame !== undefined) settle(true);
    });
    reducedMotion.addEventListener("change", () => {
        if (frame !== undefined) settle(true);
    });
})();
