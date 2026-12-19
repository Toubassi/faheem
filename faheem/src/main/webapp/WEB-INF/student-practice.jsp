<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Practice | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<%-- Opened from the learning path (?from=path): stay on that tab and go back there. --%>
<c:set var="fromPath" value="${from eq 'path'}"/>
<c:set var="studentSection" value="${fromPath ? 'path' : 'subjects'}"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="mx-auto max-w-3xl px-4 py-6 sm:px-6">
    <div>
        <c:url var="backUrl" value="${fromPath ? '/student/learning-path' : '/student/subjects/' += subject.id}"/>
        <a class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover" href="${backUrl}"><span aria-hidden="true">&larr;</span> Back to <c:out value="${fromPath ? 'learning path' : subject.name}"/></a>
    </div>
    <header class="page-hero mb-6 mt-2">
        <span class="page-hero-icon" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-target"></use></svg></span>
        <div class="page-hero-copy">
            <h1>Practice: <c:out value="${subject.name}"/></h1>
            <p>Mistakes are fine here. Every right answer earns XP.</p>
        </div>
    </header>
    <p id="practice-notice" class="mb-4 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="alert" hidden></p>
    <div id="practice"><jsp:include page="student-practice-panel.jsp"/></div>
</main>
<script src="<c:url value='/js/student-practice.js'/>" defer></script>
</body>
</html>
