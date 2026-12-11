(() => {
    const textarea = document.getElementById("message");
    const composer = document.getElementById("tutor-composer");
    const messages = document.querySelector(".tutor-messages");
    if (messages) messages.scrollTop = messages.scrollHeight;
    if (!textarea || !composer) return;
    const sendButton = composer.querySelector('button[type="submit"]');
    const notice = document.getElementById("tutor-notice");
    const suggestions = document.querySelectorAll("[data-prompt]");
    suggestions.forEach(button => {
        button.addEventListener("click", () => {
            textarea.value = button.dataset.prompt;
            textarea.focus();
        });
    });
    // Enter sends the message. Shift+Enter inserts a line break.
    textarea.addEventListener("keydown", event => {
        if (event.key !== "Enter" || event.shiftKey || event.isComposing) return;
        event.preventDefault();
        if (!sendButton.disabled) composer.requestSubmit();
    });

    // Render both chat messages as text so generated content cannot become HTML.
    function addMessage(author, text, isStudent) {
        const item = document.createElement("li");
        item.className = isStudent ? "chat-message chat-user" : "chat-message";
        const label = document.createElement("strong");
        label.textContent = author;
        const body = document.createElement("p");
        body.textContent = text;
        item.append(label, body);
        messages.append(item);
        messages.scrollTop = messages.scrollHeight;
        return item;
    }

    // Post the form with its CSRF token and update the existing chat without a page reload.
    composer.addEventListener("submit", async event => {
        event.preventDefault();
        if (sendButton.disabled || !textarea.value.trim()) return;
        const data = new URLSearchParams(new FormData(composer));
        const pending = addMessage("You", textarea.value.trim(), true);
        sendButton.disabled = true;
        textarea.readOnly = true;
        suggestions.forEach(button => { button.disabled = true; });
        sendButton.textContent = "Getting a reply...";
        notice.hidden = true;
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
            addMessage("AI Tutor", result.reply, false);
            textarea.value = "";
        } catch (error) {
            pending.remove();
            notice.textContent = error instanceof TypeError ? "Could not reach the tutor. Please try again." : error.message;
            notice.hidden = false;
        } finally {
            sendButton.disabled = false;
            textarea.readOnly = false;
            suggestions.forEach(button => { button.disabled = false; });
            sendButton.textContent = "Send message";
            textarea.focus();
        }
    });
})();
