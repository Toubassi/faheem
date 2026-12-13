// The one delete confirm box for every page (student, teacher and admin).
// A submit button with data-confirm="..." opens the Faheem dialog from
// page-feedback.jspf instead of sending its form. "Delete" sends the form,
// "Cancel" or Escape does nothing. data-confirm-label changes the red
// button's text (e.g. "Remove").
// The same file closes the message pop-ups (toasts).
// OUTSIDE BASICS: <dialog>.showModal() and event.submitter (the button that
// sent the form).
(() => {
    const dialog = document.querySelector("[data-confirm-dialog]");
    let pending = null;

    document.addEventListener("submit", event => {
        const button = event.submitter;
        const message = button && button.getAttribute("data-confirm");
        if (!message || button.dataset.confirmed === "yes") return;
        event.preventDefault();
        // Without the dialog (a page with no menu) fall back to the browser's box.
        if (!dialog || typeof dialog.showModal !== "function") {
            if (window.confirm(message)) send(event.target, button);
            return;
        }
        pending = { form: event.target, button };
        dialog.querySelector("[data-confirm-message]").textContent = message;
        dialog.querySelector("[data-confirm-yes]").textContent = button.getAttribute("data-confirm-label") || "Delete";
        dialog.returnValue = "";
        dialog.showModal();
    });

    if (dialog) {
        dialog.addEventListener("close", () => {
            if (dialog.returnValue === "confirm" && pending) send(pending.form, pending.button);
            pending = null;
        });
        // A click on the dark area around the box cancels.
        dialog.addEventListener("click", event => { if (event.target === dialog) dialog.close("cancel"); });
    }

    // Sends the form as if the same button was pressed again, now confirmed.
    function send(form, button) {
        button.dataset.confirmed = "yes";
        form.requestSubmit(button);
        delete button.dataset.confirmed;
    }

    document.querySelectorAll("[data-toast-close]").forEach(close =>
        close.addEventListener("click", () => close.closest("[data-toast]").remove()));
})();
