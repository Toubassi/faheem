(() => {
    // Used by the manual assessment form and the AI draft review form.
    // A manual assessment needs exactly the limit; a draft keeps 1 to the limit.
    const form = document.querySelector("[data-question-limit]");
    if (!form) return;

    const list = form.querySelector("[data-questions]");
    const add = form.querySelector("[data-add-question]");
    const publish = form.querySelector("[data-publish]");
    const count = form.querySelector("[data-question-count]");
    const limit = Number(form.dataset.questionLimit);
    const exact = form.hasAttribute("data-exact");
    form.noValidate = true;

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
        count.textContent = `${size} of ${limit} questions`;
        add.disabled = size >= limit;
        publish.disabled = exact && size !== limit;
        Array.from(list.children).forEach((question, index) => {
            question.querySelector("summary").textContent = `Question ${index + 1}`;
            question.querySelector(".remove-question").disabled = size === 1;
        });
    }

    add.addEventListener("click", () => {
        if (list.children.length >= limit || !validate(list.querySelectorAll("input, textarea, select"))) return;
        const row = list.firstElementChild.cloneNode(true);
        row.open = false;
        row.querySelectorAll("input, textarea").forEach(field => { field.value = ""; });
        row.querySelector("select").selectedIndex = 0;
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
        if ((exact && list.children.length !== limit) || !validate(form.elements)) event.preventDefault();
    });
    update();
})();
