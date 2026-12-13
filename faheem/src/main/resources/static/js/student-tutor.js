(() => {
    // OUTSIDE BASICS: fetch + DOMParser + history.pushState. Choosing a
    // subject, topic, tutor or look loads the same page in the background and
    // swaps only <main>, so the page and the sidebar do not reload.
    // The listeners sit on document, so they keep working after a swap.
    const notice = () => document.getElementById("tutor-notice");
    const scrollChat = () => {
        const messages = document.querySelector(".tutor-messages");
        if (messages) messages.scrollTop = messages.scrollHeight;
    };
    scrollChat();
    // With JavaScript the selects apply on change, so their Go buttons are not needed.
    const hideGoButtons = () => document.querySelectorAll("[data-autosubmit-button]").forEach(button => { button.hidden = true; });
    hideGoButtons();

    async function swap(url, options, push) {
        const response = await fetch(url, options);
        if (new URL(response.url).pathname.endsWith("/login")) {
            location.assign(response.url);
            return;
        }
        if (!response.ok) throw new Error();
        const page = new DOMParser().parseFromString(await response.text(), "text/html");
        document.querySelector("main").replaceWith(page.querySelector("main"));
        if (push) history.pushState(null, "", response.url);
        hideGoButtons();
        scrollChat();
    }

    document.addEventListener("change", event => {
        if (event.target.matches("[data-autosubmit]") && event.target.value) event.target.form.requestSubmit();
    });

    document.addEventListener("submit", event => {
        const form = event.target;
        if (!form.matches("[data-swap]")) return;
        event.preventDefault();
        // new FormData(form, submitter) includes the clicked button's name and value (tutor / skin).
        const data = new URLSearchParams(new FormData(form, event.submitter));
        const get = form.method === "get";
        const url = get ? form.action + "?" + data : form.action;
        swap(url, get ? {} : { method: "POST", body: data }, true)
            .catch(() => (get ? location.assign(url) : form.submit()));
    });

    window.addEventListener("popstate", () => swap(location.href, {}, false).catch(() => location.reload()));

    // Suggested prompts fill the message box.
    document.addEventListener("click", event => {
        const button = event.target.closest("[data-prompt]");
        const textarea = document.getElementById("message");
        if (!button || !textarea) return;
        textarea.value = button.dataset.prompt;
        textarea.focus();
    });

    // Enter sends the message. Shift+Enter inserts a line break.
    document.addEventListener("keydown", event => {
        if (event.target.id !== "message" || event.key !== "Enter" || event.shiftKey || event.isComposing) return;
        event.preventDefault();
        const composer = document.getElementById("tutor-composer");
        if (!composer.querySelector('button[type="submit"]').disabled) composer.requestSubmit();
    });

    // Render both chat messages as text so generated content cannot become HTML.
    // The tutor's messages show the tutor's picture next to them.
    function addMessage(messages, text, isStudent) {
        const bubble = document.createElement(isStudent ? "li" : "div");
        bubble.className = isStudent ? "chat-message chat-user" : "chat-message";
        const label = document.createElement("strong");
        label.textContent = isStudent ? "You" : messages.dataset.tutor;
        const body = document.createElement("p");
        body.textContent = text;
        bubble.append(label, body);
        let item = bubble;
        if (!isStudent) {
            item = document.createElement("li");
            item.className = "flex items-end gap-2";
            const avatar = document.createElement("img");
            avatar.className = "h-9 w-9 shrink-0 rounded-full object-cover";
            avatar.src = messages.dataset.avatar;
            avatar.alt = "";
            item.append(avatar, bubble);
        }
        messages.append(item);
        messages.scrollTop = messages.scrollHeight;
        return item;
    }

    // Post the message with its CSRF token and add the reply without a page reload.
    document.addEventListener("submit", async event => {
        const composer = event.target;
        if (composer.id !== "tutor-composer") return;
        event.preventDefault();
        const textarea = composer.querySelector("#message");
        const sendButton = composer.querySelector('button[type="submit"]');
        const messages = document.querySelector(".tutor-messages");
        const suggestions = document.querySelectorAll("[data-prompt]");
        if (sendButton.disabled || !textarea.value.trim()) return;
        const data = new URLSearchParams(new FormData(composer));
        const pending = addMessage(messages, textarea.value.trim(), true);
        sendButton.disabled = true;
        textarea.readOnly = true;
        suggestions.forEach(button => { button.disabled = true; });
        sendButton.textContent = "Thinking...";
        notice().hidden = true;
        try {
            const response = await fetch(composer.dataset.messageUrl, {
                method: "POST",
                headers: { Accept: "application/json" },
                body: data
            });
            if (response.redirected && new URL(response.url).pathname.endsWith("/login")) {
                location.assign(response.url);
                return;
            }
            if (response.redirected || response.status === 403) {
                throw new Error("Your session may have expired. Reload and sign in again.");
            }
            const result = response.headers.get("content-type")?.includes("application/json")
                ? await response.json() : {};
            if (!response.ok || typeof result.reply !== "string") {
                throw new Error(result.error || "The tutor could not reply. Please try again.");
            }
            addMessage(messages, result.reply, false);
            textarea.value = "";
        } catch (error) {
            pending.remove();
            notice().textContent = error instanceof TypeError ? "Could not reach the tutor. Please try again." : error.message;
            notice().hidden = false;
        } finally {
            sendButton.disabled = false;
            textarea.readOnly = false;
            suggestions.forEach(button => { button.disabled = false; });
            sendButton.textContent = "Send";
            textarea.focus();
        }
    });
})();
