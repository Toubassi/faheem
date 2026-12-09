(() => {
    const list = document.getElementById("manual-questions");
    const add = document.getElementById("add-question");
    if (!list || !add) return;
    function update() {
        add.disabled = list.children.length >= 10;
        for (const fieldset of list.children) {
            fieldset.querySelector(".remove-question").disabled = list.children.length === 1;
        }
    }
    add.addEventListener("click", () => {
        if (list.children.length >= 10) return;
        const row = list.firstElementChild.cloneNode(true);
        row.querySelectorAll("input, textarea").forEach(field => { field.value = ""; });
        row.querySelector("select").selectedIndex = 0;
        list.append(row);
        update();
        row.querySelector("textarea").focus();
    });
    list.addEventListener("click", event => {
        if (event.target.matches(".remove-question") && list.children.length > 1) {
            event.target.closest("fieldset").remove();
            update();
            add.focus();
        }
    });
    update();
})();
