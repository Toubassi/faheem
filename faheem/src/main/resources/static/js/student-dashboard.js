(() => {
    function openSubject(hash) {
        const subject = document.getElementById(hash.slice(1));
        if (subject?.matches("details.subject-card")) subject.open = true;
    }

    document.querySelectorAll('a[href^="#subject-"]').forEach(link => {
        link.addEventListener("click", () => openSubject(link.hash));
    });
    window.addEventListener("hashchange", () => openSubject(location.hash));
    openSubject(location.hash);

    // Read the existing monthly results. A blank month remains empty on the chart.
    if (typeof window.Chart !== "function") return;
    document.querySelectorAll("[data-school-chart]").forEach(panel => {
        const container = panel.querySelector(".school-chart-canvas");
        const summary = panel.querySelector(".month-chart");
        const months = Array.from(summary.querySelectorAll("[data-month]"));
        container.hidden = false;
        new window.Chart(container.querySelector("canvas"), {
            type: "bar",
            data: {
                labels: months.map(month => month.dataset.month),
                datasets: [{
                    label: "Average score",
                    data: months.map(month => month.dataset.score === "" ? null : Number(month.dataset.score)),
                    backgroundColor: "#50846f",
                    borderRadius: 5
                }]
            },
            options: {
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: { callbacks: { label: item => `Average score: ${item.raw}%` } }
                },
                scales: { y: { min: 0, max: 100, ticks: { callback: value => `${value}%` } } }
            }
        });
        summary.classList.add("chart-text-alternative");
    });
})();
