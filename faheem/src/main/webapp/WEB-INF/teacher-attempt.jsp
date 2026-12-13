<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- One student's try: the answers, every try of the same assessment
     (each try is its own record, never overwritten) and the teacher's
     decision: Passed (adds the XP) or Retake (opens exactly one new try). --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Review try | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow"><c:out value="${attempt.subject.name}"/></p>
        <h1><c:out value="${attempt.title}"/></h1>
        <p>
            <a class="user-link" href="<c:url value='/teacher/students/${attempt.student.id}'/>"><c:out value="${attempt.student.firstName} ${attempt.student.lastName}"/></a>
            <c:if test="${not empty attempt.attemptNumber}"> &middot; try ${attempt.attemptNumber}</c:if>
            &middot; sent <c:out value="${attempt.completedDay}"/>
        </p>
    </div>

    <div class="grid items-start gap-5 lg:grid-cols-[minmax(0,1.6fr)_minmax(0,1fr)]">
        <div class="grid gap-5">
            <section class="panel">
                <div class="flex flex-wrap items-center gap-5">
                    <div class="grid h-24 w-24 shrink-0 place-items-center rounded-full" style="background: conic-gradient(var(--brand) ${attempt.score}%, var(--brand-tint) 0);">
                        <div class="grid h-[4.75rem] w-[4.75rem] place-items-center rounded-full bg-card font-fun text-2xl font-extrabold">${attempt.score}%</div>
                    </div>
                    <div class="min-w-0 flex-1">
                        <h2>${attempt.correctAnswers} of ${attempt.totalQuestions} right</h2>
                        <p class="panel-note">Passing adds <strong>${attempt.xpEarned} XP</strong> for the student and completes this subject on their learning paths.</p>
                    </div>
                </div>

                <c:choose>
                    <c:when test="${attempt.reviewable}">
                        <div class="mt-5 flex flex-wrap gap-3 rounded-2xl border-2 border-dashed border-xp bg-xp-tint p-4">
                            <p class="w-full font-bold text-xp-text">&#x23F3; Waiting for your review</p>
                            <form method="post" action="<c:url value='/teacher/attempts/${attempt.id}/review'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <input type="hidden" name="passed" value="true">
                                <button class="button" type="submit">&#x2714; Passed</button>
                            </form>
                            <form method="post" action="<c:url value='/teacher/attempts/${attempt.id}/review'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <input type="hidden" name="passed" value="false">
                                <button class="button button-danger-outline" type="submit">&#x21BB; Retake</button>
                            </form>
                        </div>
                    </c:when>
                    <c:when test="${attempt.passed}">
                        <p class="notice mt-5">&#x2714; Passed on <c:out value="${attempt.reviewedAt.toLocalDate()}"/>. The XP was added.</p>
                    </c:when>
                    <c:otherwise>
                        <p class="notice notice-error mt-5">&#x21BB; Retake asked on <c:out value="${attempt.reviewedAt.toLocalDate()}"/>. The student has one new try.</p>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="panel">
                <h2>Answers</h2>
                <ol class="mt-3 grid gap-3">
                    <c:forEach var="answer" items="${answers}" varStatus="row">
                        <c:set var="q" value="${answer.question}"/>
                        <c:set var="picked" value="${answer.selectedAnswer eq 'A' ? q.optionA : answer.selectedAnswer eq 'B' ? q.optionB : answer.selectedAnswer eq 'C' ? q.optionC : answer.selectedAnswer eq 'D' ? q.optionD : ''}"/>
                        <c:set var="right" value="${q.correctAnswer eq 'A' ? q.optionA : q.correctAnswer eq 'B' ? q.optionB : q.correctAnswer eq 'C' ? q.optionC : q.optionD}"/>
                        <li class="rounded-2xl border-2 p-4 ${answer.correct ? 'border-good-border bg-good-tint' : 'border-warn-border bg-warn-tint'}">
                            <p class="font-bold">${row.count}. <c:out value="${q.questionText}"/></p>
                            <p class="mt-1 text-[15px]">Answer: <strong><c:choose><c:when test="${empty picked}">No answer</c:when><c:otherwise><c:out value="${answer.selectedAnswer}"/>. <c:out value="${picked}"/></c:otherwise></c:choose></strong>
                                <c:if test="${not answer.correct}"> &middot; Right: <strong><c:out value="${q.correctAnswer}"/>. <c:out value="${right}"/></strong></c:if>
                            </p>
                        </li>
                    </c:forEach>
                </ol>
            </section>
        </div>

        <aside class="panel">
            <h2>All tries</h2>
            <p class="panel-note mt-1">Every try is kept. The newest is at the bottom.</p>
            <ol class="mt-3 grid gap-2">
                <c:forEach var="tryRow" items="${tries}">
                    <c:choose>
                        <c:when test="${tryRow.passed}"><c:set var="badge" value="bg-good-tint text-good-text"/></c:when>
                        <c:when test="${tryRow.retake}"><c:set var="badge" value="bg-warn-tint text-warn-text"/></c:when>
                        <c:otherwise><c:set var="badge" value="bg-xp-tint text-xp-text"/></c:otherwise>
                    </c:choose>
                    <li>
                        <a class="flex items-center gap-3 rounded-2xl border-2 px-3 py-2 text-ink no-underline hover:border-brand ${tryRow.id eq attempt.id ? 'border-brand bg-brand-tint' : 'border-line'}" href="<c:url value='/teacher/attempts/${tryRow.id}'/>">
                            <span class="flex-1">
                                <strong>Try <c:out value="${empty tryRow.attemptNumber ? '' : tryRow.attemptNumber}"/></strong>
                                <span class="block text-[14px] text-faint"><c:out value="${tryRow.completedDay}"/></span>
                            </span>
                            <span class="font-fun text-lg font-bold">${tryRow.score}%</span>
                            <span class="rounded-full px-2.5 py-0.5 text-[13px] font-bold ${badge}"><c:out value="${tryRow.statusLabel}"/></span>
                        </a>
                    </li>
                </c:forEach>
            </ol>
        </aside>
    </div>

    <div class="mt-6 flex flex-wrap gap-3">
        <a class="button button-outline" href="<c:url value='/teacher/students/${attempt.student.id}'/>">&larr; Back to <c:out value="${attempt.student.firstName}"/></a>
        <a class="button button-outline" href="<c:url value='/teacher/dashboard'/>#reviews">Dashboard</a>
    </div>
</main>
</body>
</html>
