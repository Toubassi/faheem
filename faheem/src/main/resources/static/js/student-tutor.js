(() => {
    const textarea = document.getElementById("message");
    const composer = document.getElementById("tutor-composer");
    const messages = document.querySelector(".tutor-messages");
    if (messages) messages.scrollTop = messages.scrollHeight;
    if (!textarea || !composer) return;
    document.querySelectorAll("[data-prompt]").forEach(button => {
        button.addEventListener("click", () => {
            textarea.value = button.dataset.prompt;
            textarea.focus();
        });
    });
    composer.addEventListener("submit", () => {
        const button = composer.querySelector("button[type=submit]");
        button.disabled = true;
        button.textContent = "Getting a reply...";
    });
})();
