// Every page (teacher, student and admin heads load this file):
// a submit button with data-confirm="..." asks "are you sure?" before its
// form is sent. Pressing Cancel stops the form, so nothing is deleted.
// OUTSIDE BASICS: event.submitter - the button that sent the form (part of the "submit" event).
document.addEventListener("submit", function (event) {
    var button = event.submitter;
    var message = button && button.getAttribute("data-confirm");
    if (message && !window.confirm(message)) {
        event.preventDefault();
    }
});
