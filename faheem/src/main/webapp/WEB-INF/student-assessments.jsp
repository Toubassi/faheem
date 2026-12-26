<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
    The student's assessments, grouped by subject (StudentAssessmentService.overview).
    Every card shows its state:
      NOT_STARTED  -> Start
      WAITING      -> orange "Waiting for review" (one try, then the teacher decides)
      PASSED       -> green, the XP was added by the teacher
      RETAKE       -> the teacher opened one more try
    Below: every try the student sent, newest first.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Assessments - Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>

<main class="mx-auto max-w-6xl px-4 py-6 sm:px-6">
    <header class="page-hero">
        <span class="page-hero-icon" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-shield"></use></svg></span>
        <div class="page-hero-copy">
            <h1>Assessments</h1>
            <p>Show your teacher what you know. Take your time, you get one try at each one.</p>
        </div>
    </header>

    <%-- How it works, in three short steps instead of one long paragraph. --%>
    <ol class="mt-5 grid gap-3 sm:grid-cols-3" aria-label="How assessments work">
        <li class="flex items-center gap-3 rounded-2xl border-2 border-line bg-card p-3.5 text-[16px] leading-snug">
            <span class="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-brand-tint font-fun text-lg font-extrabold text-brand" aria-hidden="true">1</span>
            <span>You answer every question and send it.</span></li>
        <li class="flex items-center gap-3 rounded-2xl border-2 border-line bg-card p-3.5 text-[16px] leading-snug">
            <span class="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-brand-tint font-fun text-lg font-extrabold text-brand" aria-hidden="true">2</span>
            <span>Your teacher marks it <strong class="text-good-text">Passed</strong> or opens a <strong class="text-warn-text">Retake</strong>.</span></li>
        <li class="flex items-center gap-3 rounded-2xl border-2 border-line bg-card p-3.5 text-[16px] leading-snug">
            <span class="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-xp-tint font-fun text-lg font-extrabold text-xp-text" aria-hidden="true">3</span>
            <span>Passed? You get <strong class="text-xp-text">${xpPerCorrect} XP</strong> for every right answer.</span></li>
    </ol>

    <c:choose>
        <c:when test="${empty groups}">
            <div class="mt-7 rounded-3xl border-2 border-line bg-card p-10 text-center shadow-[0_6px_0_var(--line)]">
                <div class="text-4xl" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-shield"></use></svg></div>
                <h2 class="mt-2 font-fun text-xl font-bold">No subjects yet</h2>
                <p class="mx-auto mt-2 max-w-sm text-[16px] text-muted">Your teacher assigns subjects to you. Their assessments show up here.</p>
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach var="group" items="${groups}">
                <section id="subject-${group.subject().id}" class="mt-8 scroll-mt-24">
                    <h2 class="flex items-center gap-2 font-fun text-2xl font-bold">
                        <span aria-hidden="true"><c:set var="iconSubject" value="${group.subject().name}"/><%@ include file="subject-icon.jspf" %></span>
                        <c:out value="${group.subject().name}"/>
                    </h2>
                    <c:choose>
                        <c:when test="${empty group.cards()}">
                            <p class="mt-3 rounded-2xl border-2 border-dashed border-line px-4 py-5 text-[16px] text-muted">
                                No assessments in this subject yet. Your teacher will publish one soon.
                            </p>
                        </c:when>
                        <c:otherwise>
                            <div class="mt-3 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                                <c:forEach var="card" items="${group.cards()}">
                                    <c:choose>
                                        <c:when test="${card.state() eq 'PASSED'}"><c:set var="badge" value="bg-good-tint text-good-text"/><c:set var="badgeText" value="&#x2714; Passed"/></c:when>
                                        <c:when test="${card.state() eq 'WAITING'}"><c:set var="badge" value="bg-xp-tint text-xp-text"/><c:set var="badgeText" value="<svg class='game-icon' aria-hidden='true'><use href='#game-hourglass'></use></svg> Waiting for review"/></c:when>
                                        <c:when test="${card.state() eq 'RETAKE'}"><c:set var="badge" value="bg-warn-tint text-warn-text"/><c:set var="badgeText" value="&#x21BB; Retake"/></c:when>
                                        <c:otherwise><c:set var="badge" value="bg-brand-tint text-brand"/><c:set var="badgeText" value="New"/></c:otherwise>
                                    </c:choose>
                                    <article class="flex flex-col rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
                                        <%-- The state sits above the title, so a long title keeps the full width. --%>
                                        <span class="self-start rounded-full px-3 py-1 text-[15px] font-bold ${badge}">${badgeText}</span>
                                        <h3 class="mt-2.5 font-fun text-xl font-bold leading-tight"><c:out value="${card.assessment().title}"/></h3>
                                        <p class="mt-1 text-[16px] text-muted">
                                            ${card.questionCount()} ${card.questionCount() == 1 ? 'question' : 'questions'}
                                            <c:if test="${card.tries() > 0}">&middot; ${card.tries()} ${card.tries() == 1 ? 'try' : 'tries'}</c:if>
                                        </p>
                                        <c:if test="${not empty card.latest()}">
                                            <p class="mt-3 text-[16px]">
                                                Last score: <strong class="font-fun text-lg"><c:out value="${card.latest().score}"/>%</strong>
                                                <span class="text-faint">&middot; <c:out value="${card.latest().completedDay}"/></span>
                                            </p>
                                        </c:if>
                                        <c:if test="${card.state() eq 'RETAKE'}">
                                            <p class="mt-2 text-[16px] text-warn-text">Your teacher opened one more try. Look at your last result, then try again.</p>
                                        </c:if>
                                        <c:if test="${card.state() eq 'WAITING'}">
                                            <p class="mt-2 text-[16px] text-xp-text">Sent! Your teacher will check it soon.</p>
                                        </c:if>
                                        <div class="mt-auto flex flex-wrap gap-2 pt-4">
                                            <c:if test="${card.canStart()}">
                                                <a class="inline-flex min-h-[3rem] flex-1 items-center justify-center gap-2 rounded-full bg-brand px-5 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none"
                                                   href="<c:url value='/student/assessments/${card.assessment().id}'/>">
                                                    ${card.state() eq 'RETAKE' ? 'Start retake' : 'Start'} <span aria-hidden="true">&rarr;</span>
                                                </a>
                                            </c:if>
                                            <c:if test="${not empty card.latest()}">
                                                <a class="inline-flex min-h-[3rem] flex-1 items-center justify-center rounded-full border-2 border-line bg-card px-5 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_var(--line)] transition hover:bg-brand-tint active:translate-y-1 active:shadow-none"
                                                   href="<c:url value='/student/assessment/${card.latest().id}/result'/>">See result</a>
                                            </c:if>
                                        </div>
                                    </article>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>

    <section class="mt-10 rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
        <h2 class="font-fun text-2xl font-bold">Your results</h2>
        <c:choose>
            <c:when test="${empty history}">
                <p class="mt-2 text-[16px] text-muted">Nothing sent yet. Your tries will be listed here.</p>
            </c:when>
            <c:otherwise>
                <ul class="mt-3 grid gap-2">
                    <c:forEach var="attempt" items="${history}">
                        <c:choose>
                            <c:when test="${attempt.passed}"><c:set var="badge" value="bg-good-tint text-good-text"/></c:when>
                            <c:when test="${attempt.retake}"><c:set var="badge" value="bg-warn-tint text-warn-text"/></c:when>
                            <c:when test="${attempt.waitingForReview}"><c:set var="badge" value="bg-xp-tint text-xp-text"/></c:when>
                            <c:otherwise><c:set var="badge" value="bg-canvas text-muted"/></c:otherwise>
                        </c:choose>
                        <li>
                            <a class="flex flex-wrap items-center gap-x-4 gap-y-1 rounded-2xl border-2 border-line px-4 py-3 text-ink no-underline transition hover:border-brand hover:bg-brand-tint"
                               href="<c:url value='/student/assessment/${attempt.id}/result'/>">
                                <span class="min-w-0 basis-full sm:flex-1 sm:basis-0">
                                    <strong class="block text-[17px]"><c:out value="${attempt.title}"/></strong>
                                    <span class="text-[15px] text-faint">
                                        <c:out value="${attempt.subject.name}"/>
                                        <c:if test="${not empty attempt.attemptNumber}">&middot; try ${attempt.attemptNumber}</c:if>
                                        &middot; <c:out value="${attempt.completedDay}"/>
                                    </span>
                                </span>
                                <span class="font-fun text-xl font-bold"><c:out value="${attempt.score}"/>%</span>
                                <span class="rounded-full px-3 py-1 text-[15px] font-bold ${badge}"><c:out value="${attempt.statusLabel}"/></span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
