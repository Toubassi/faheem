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
})();
