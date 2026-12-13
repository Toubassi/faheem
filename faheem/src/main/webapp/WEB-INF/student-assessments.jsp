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

<main class="mx-auto max-w-6xl px-6 py-9">
    <h1 class="font-fun text-[2rem] font-extrabold leading-tight">Assessments</h1>
    <p class="mt-1.5 max-w-2xl text-[16px] text-muted">
        You get one try at each assessment. Your teacher checks it and marks it <strong class="text-good-text">Passed</strong>
        or opens a <strong class="text-warn-text">Retake</strong>. You earn ${xpPerCorrect} XP for every right answer once it is passed.
    </p>

    <c:choose>
        <c:when test="${empty groups}">
            <div class="mt-7 rounded-3xl border-2 border-line bg-card p-10 text-center shadow-[0_6px_0_var(--line)]">
                <div class="text-4xl" aria-hidden="true">&#x1F4DD;</div>
                <h2 class="mt-2 font-fun text-xl font-bold">No subjects yet</h2>
                <p class="mx-auto mt-2 max-w-sm text-[16px] text-muted">Your teacher assigns subjects to you. Their assessments show up here.</p>
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach var="group" items="${groups}">
                <section id="subject-${group.subject().id}" class="mt-8 scroll-mt-24">
                    <h2 class="flex items-center gap-2 font-fun text-2xl font-bold">
                        <span aria-hidden="true"><c:choose><c:when test="${empty group.subject().icon}">&#x1F4D8;</c:when><c:otherwise><c:out value="${group.subject().icon}"/></c:otherwise></c:choose></span>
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
                                        <c:when test="${card.state() eq 'WAITING'}"><c:set var="badge" value="bg-xp-tint text-xp-text"/><c:set var="badgeText" value="&#x23F3; Waiting for review"/></c:when>
                                        <c:when test="${card.state() eq 'RETAKE'}"><c:set var="badge" value="bg-warn-tint text-warn-text"/><c:set var="badgeText" value="&#x21BB; Retake"/></c:when>
                                        <c:otherwise><c:set var="badge" value="bg-brand-tint text-brand"/><c:set var="badgeText" value="New"/></c:otherwise>
                                    </c:choose>
                                    <article class="flex flex-col rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
                                        <div class="flex items-start justify-between gap-3">
                                            <h3 class="font-fun text-xl font-bold leading-tight"><c:out value="${card.assessment().title}"/></h3>
                                            <span class="shrink-0 rounded-full px-3 py-1 text-[14px] font-bold ${badge}">${badgeText}</span>
                                        </div>
                                        <p class="mt-1 text-[15px] text-muted">
                                            ${card.questionCount()} ${card.questionCount() == 1 ? 'question' : 'questions'}
                                            <c:if test="${card.tries() > 0}">&middot; ${card.tries()} ${card.tries() == 1 ? 'try' : 'tries'}</c:if>
                                        </p>
                                        <c:if test="${not empty card.latest()}">
                                            <p class="mt-3 text-[15px]">
                                                Last score: <strong class="font-fun text-lg"><c:out value="${card.latest().score}"/>%</strong>
                                                <span class="text-faint">&middot; <c:out value="${card.latest().completedDay}"/></span>
                                            </p>
                                        </c:if>
                                        <c:if test="${card.state() eq 'RETAKE'}">
                                            <p class="mt-2 text-[15px] text-warn-text">Your teacher opened one more try. Look at your last result, then try again.</p>
                                        </c:if>
                                        <c:if test="${card.state() eq 'WAITING'}">
                                            <p class="mt-2 text-[15px] text-xp-text">Sent! Your teacher will check it soon.</p>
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
                                <span class="min-w-0 flex-1">
                                    <strong class="block truncate text-[16px]"><c:out value="${attempt.title}"/></strong>
                                    <span class="text-[14px] text-faint">
                                        <c:out value="${attempt.subject.name}"/>
                                        <c:if test="${not empty attempt.attemptNumber}">&middot; try ${attempt.attemptNumber}</c:if>
                                        &middot; <c:out value="${attempt.completedDay}"/>
                                    </span>
                                </span>
                                <span class="font-fun text-xl font-bold"><c:out value="${attempt.score}"/>%</span>
                                <span class="rounded-full px-3 py-1 text-[14px] font-bold ${badge}"><c:out value="${attempt.statusLabel}"/></span>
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
