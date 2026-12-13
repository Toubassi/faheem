// The question editor on New assessment and Edit assessment.
// "Add question" copies the first question box (empty); "Remove" deletes a
// box (at least one stays). There is no upper limit on questions.
(() => {
    const form = document.querySelector("[data-question-editor]");
    if (!form) return;

    const list = form.querySelector("[data-questions]");
    const add = form.querySelector("[data-add-question]");
    const count = form.querySelector("[data-question-count]");
    form.noValidate = true;

    // Opens the box with the first problem and shows the browser's message.
    function validate(fields) {
        const invalid = Array.from(fields).find(field => field.willValidate && !field.validity.valid);
        if (!invalid) return true;
        const question = invalid.closest("details");
        if (question) question.open = true;
        invalid.reportValidity();
        return false;
    }

    function update() {
        const size = list.children.length;
        count.textContent = size === 1 ? "1 question" : size + " questions";
        Array.from(list.children).forEach((question, index) => {
            question.querySelector("[data-question-number]").textContent = "Question " + (index + 1);
            question.querySelector(".remove-question").disabled = size === 1;
        });
    }

    add.addEventListener("click", () => {
        const row = list.firstElementChild.cloneNode(true);
        row.querySelectorAll("input, textarea").forEach(field => { field.value = ""; });
        row.querySelector("select").selectedIndex = 0;
        list.querySelectorAll("details").forEach(other => { other.open = false; });
        list.append(row);
        row.open = true;
        update();
        row.querySelector("textarea").focus();
    });
    list.addEventListener("click", event => {
        if (!event.target.matches(".remove-question") || list.children.length === 1) return;
        const row = event.target.closest("details");
        const next = row.nextElementSibling || row.previousElementSibling;
        row.remove();
        next.open = true;
        update();
        next.querySelector("summary").focus();
    });

    form.addEventListener("submit", event => {
        // Only the buttons that save check the fields (not "Back").
        if (!validate(form.elements)) event.preventDefault();
    });
    update();
})();
