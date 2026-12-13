// The progress chart on the teacher's student page. The dropdown shows one
// line at a time: "Overall average" first, or one subject. All lines are
// already in the page (drawn by the server), so this only hides and shows.
(() => {
    const select = document.querySelector("[data-chart-select]");
    if (!select) return;
    select.addEventListener("change", () => {
        document.querySelectorAll("[data-series]").forEach(group => { group.style.display = group.dataset.series === select.value ? "" : "none"; });
        document.querySelectorAll("[data-series-empty]").forEach(note => { note.hidden = note.dataset.seriesEmpty !== select.value; });
    });
})();
