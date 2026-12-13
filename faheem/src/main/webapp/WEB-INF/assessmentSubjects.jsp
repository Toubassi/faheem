<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Assessments | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6"/>
<main class="mx-auto w-[min(100%-1.5rem,80rem)] py-7">
    <header class="mb-5">
        <h1 class="font-fun text-[2rem] font-extrabold leading-tight">Choose an assessment</h1>
        <p class="text-[17px] text-muted">Take a published test for one of your subjects. Every right answer earns XP.</p>
    </header>
    <%-- Explains when a subject lacks the distinct published questions needed for a retry. --%>
    <c:if test="${not empty status}"><p class="mb-4 rounded-2xl border-2 border-good-border bg-good-tint px-4 py-3 font-semibold text-good-text" role="status"><c:out value="${status}"/></p></c:if>
    <c:if test="${not empty error}"><p class="mb-4 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="alert"><c:out value="${error}"/></p></c:if>
    <c:if test="${empty subjects}"><section class="${card} text-center"><h2 class="font-fun text-2xl font-bold">No subjects yet</h2><p class="text-muted">Your teacher adds you to subjects.</p></section></c:if>
    <div class="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
        <c:forEach var="subject" items="${subjects}">
            <section id="subject-${subject.id}" class="${card}">
                <h2 class="font-fun text-2xl font-bold"><c:out value="${subject.name}"/></h2>
                <p class="text-muted"><c:out value="${subject.description}"/></p>
                <c:set var="tests" value="${publishedTests[subject.id]}"/>
                <c:set var="hasLegacy" value="${legacySubjects.contains(subject.id)}"/>
                <c:if test="${empty tests and not hasLegacy}"><p class="mt-3 text-muted">No published assessments yet.</p></c:if>
                <ul class="mt-4 grid gap-3">
                    <c:forEach var="test" items="${tests}">
                        <c:set var="best" value="${bestScores[test.id]}"/>
                        <c:set var="testName" value="${test.title}"/>
                        <c:url var="testUrl" value="/student/assessment/test/${test.id}"/>
                        <%@ include file="student-assessment-tile.jspf" %>
                    </c:forEach>
                    <c:if test="${hasLegacy}">
                        <c:set var="best" value="${subjectBestScores[subject.id]}"/>
                        <c:set var="testName" value="Start subject assessment"/>
                        <c:url var="testUrl" value="/student/assessment/start/${subject.id}"/>
                        <%@ include file="student-assessment-tile.jspf" %>
                    </c:if>
                </ul>
            </section>
        </c:forEach>
    </div>

    <%-- Newest results with the teacher's review. Each opens its result page. --%>
    <c:if test="${not empty recentAttempts}">
        <section class="${card} mt-6" aria-labelledby="recent-heading">
            <h2 id="recent-heading" class="font-fun text-2xl font-bold">Your recent results</h2>
            <ul class="mt-4 grid gap-3">
                <c:forEach var="attempt" items="${recentAttempts}">
                    <li><a class="flex flex-wrap items-center justify-between gap-3 rounded-2xl border-2 border-line bg-canvas px-4 py-3 text-ink no-underline transition hover:border-brand hover:text-ink" href="<c:url value='/student/assessment/${attempt.id}/result'/>">
                        <span><strong class="font-fun text-lg"><c:out value="${attempt.subject.name}"/></strong>
                            <span class="text-muted"> &middot; <c:out value="${attempt.score}"/>% &middot; <c:out value="${attempt.completedAt.toLocalDate()}"/></span></span>
                        <c:choose>
                            <c:when test="${attempt.waitingForReview}"><span class="rounded-full border-2 border-xp bg-xp-tint px-3 py-1 text-sm font-bold text-xp-text">Waiting for review</span></c:when>
                            <c:when test="${attempt.passed}"><span class="rounded-full bg-good-tint px-3 py-1 text-sm font-bold text-good-text">Passed</span></c:when>
                            <c:when test="${attempt.notPassed}"><span class="rounded-full bg-warn-tint px-3 py-1 text-sm font-bold text-warn-text">Not passed</span></c:when>
                        </c:choose>
                    </a></li>
                </c:forEach>
            </ul>
        </section>
    </c:if>
</main>
</body>
</html>
