// Admin Students page: hides the table rows that do not match the search box.
// Plain DOM: an "input" event, textContent and the hidden property.
document.addEventListener("DOMContentLoaded", function () {
    var box = document.querySelector("[data-student-filter]");
    var rows = document.querySelectorAll("[data-student-row]");
    var empty = document.querySelector("[data-student-empty]");
    if (!box) return;

    box.addEventListener("input", function () {
        var search = box.value.trim().toLowerCase();
        var shown = 0;
        for (var i = 0; i < rows.length; i++) {
            var matches = rows[i].textContent.toLowerCase().indexOf(search) !== -1;
            rows[i].hidden = !matches;
            if (matches) shown++;
        }
        if (empty) empty.hidden = shown !== 0;
    });
});
