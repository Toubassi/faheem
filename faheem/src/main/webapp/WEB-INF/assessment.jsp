<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${assessmentTitle}"/> | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] outline-none sm:p-7"/>
<c:set var="pillButton" value="inline-flex min-h-[3rem] cursor-pointer items-center justify-center gap-2 rounded-full px-6 font-fun text-lg font-bold no-underline transition active:translate-y-1 active:shadow-none"/>
<c:set var="tile" value="answer-tile flex min-h-[5rem] items-center gap-3 rounded-2xl px-5 py-4 text-lg font-bold shadow-[0_5px_0_rgba(0,0,0,.25)] transition hover:brightness-110 peer-checked:ring-4 peer-checked:ring-ink peer-checked:ring-offset-2 peer-checked:ring-offset-card peer-focus-visible:ring-4 peer-focus-visible:ring-brand"/>
<main class="mx-auto w-[min(100%-1.5rem,48rem)] py-7">
    <h1 class="mb-5 font-fun text-[2rem] font-extrabold leading-tight"><c:out value="${assessmentTitle}"/></h1>

    <section class="${card}" id="assessment-ended" tabindex="-1" ${ended ? '' : 'hidden'}>
        <h2 class="font-fun text-2xl font-bold">Assessment ended</h2>
        <p class="mt-2 text-[17px] text-muted">The 10-second warning ran out, so this sitting did not earn XP.</p>
        <div class="mt-5 flex flex-wrap gap-3">
            <a class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white" href="<c:url value='${retryPath}'/>">Try again with new questions</a>
            <a class="${pillButton} border-2 border-line bg-card text-ink hover:border-brand hover:text-brand" href="<c:url value='/student/assessments'/>">All assessments</a>
        </div>
    </section>
    <c:if test="${not ended}">
        <section class="${card}" id="assessment-complete" tabindex="-1" hidden>
            <h2 class="font-fun text-3xl font-extrabold"><span aria-hidden="true">&#x1F389;</span> Assessment complete</h2>
            <p class="mt-2 text-[17px]" id="assessment-score"></p>
            <%-- Every new attempt waits for the teacher (orange = xp colours). --%>
            <p class="mt-3 rounded-2xl border-2 border-xp bg-xp-tint px-4 py-3 font-semibold text-xp-text" role="status"><span aria-hidden="true">&#x23F3;</span> Waiting for review. Your teacher will mark it passed or not passed.</p>
            <div class="mt-5 flex flex-wrap gap-3">
                <a class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white" id="assessment-results">See my answers</a>
                <a class="${pillButton} border-2 border-line bg-card text-ink hover:border-brand hover:text-brand" href="<c:url value='/student/assessments'/>">All assessments</a>
            </div>
        </section>
        <div id="active-assessment">
            <p class="text-[15px] text-muted">You have one minute per question. Leaving the page or doing nothing for 30 seconds starts a 10-second warning.</p>
            <div class="mt-3 flex items-center justify-between gap-3 rounded-2xl bg-brand-tint px-4 py-3">
                <strong class="font-fun text-lg text-brand" id="assessment-position" aria-live="polite">Question <c:out value="${index + 1}"/> of <c:out value="${questionCount}"/></strong>
                <span class="grid h-12 min-w-12 place-items-center rounded-full bg-brand px-2 font-mono text-lg font-bold text-white" id="question-clock" aria-label="Seconds left"><c:out value="${(questionMillis + 999) div 1000}"/></span>
            </div>
            <p class="mt-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" id="assessment-warning" role="alert" hidden>
                Come back to the page or keep going within <strong id="warning-clock">10</strong> seconds.
            </p>
            <p class="mt-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" id="assessment-connection" role="alert" hidden>Connection lost. Keep this page open and try again.</p>
            <section class="${card} mt-4">
                <h2 class="font-fun text-2xl font-bold leading-snug outline-none" id="assessment-question" tabindex="-1"><c:out value="${question.questionText}"/></h2>
                <form id="timed-assessment" class="mt-5" method="post"
                      action="<c:url value='/student/assessment/session/${submissionToken}/answer'/>"
                      data-presence="<c:url value='/student/assessment/session/${submissionToken}/presence'/>"
                      data-state="<c:url value='/student/assessment/session/${submissionToken}/state'/>"
                      data-results="<c:url value='/student/assessment'/>"
                      data-csrf-header="${_csrf.headerName}"
                      data-question-ms="${questionMillis}" data-warning-ms="${warningMillis}">
                    <input id="exam-csrf" type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <input type="hidden" name="index" value="${index}">
                    <fieldset class="m-0 min-w-0 border-0 p-0">
                        <legend class="sr-only">Choose an answer</legend>
                        <%-- Four coloured answer tiles. timed-assessment.js changes the
                             text inside each tile when the next question arrives. --%>
                        <div class="grid gap-3 sm:grid-cols-2">
                            <label class="block cursor-pointer"><input class="peer sr-only" type="radio" name="answer" value="A" required><span class="${tile} answer-0"><c:out value="${question.optionA}"/></span></label>
                            <label class="block cursor-pointer"><input class="peer sr-only" type="radio" name="answer" value="B"><span class="${tile} answer-1"><c:out value="${question.optionB}"/></span></label>
                            <label class="block cursor-pointer"><input class="peer sr-only" type="radio" name="answer" value="C"><span class="${tile} answer-2"><c:out value="${question.optionC}"/></span></label>
                            <label class="block cursor-pointer"><input class="peer sr-only" type="radio" name="answer" value="D"><span class="${tile} answer-3"><c:out value="${question.optionD}"/></span></label>
                        </div>
                    </fieldset>
                    <button type="submit" class="${pillButton} mt-5 bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover"><c:out value="${index + 1 eq questionCount ? 'Finish assessment' : 'Next question'}"/></button>
                </form>
            </section>
        </div>
    </c:if>
</main>
<script src="<c:url value='/js/timed-assessment.js'/>" defer></script>
</body>
</html>
