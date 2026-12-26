<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%--
    One assessment on one page. All questions are inside ONE form, so
    moving between them never loses an answer: assessment-take.js only
    shows one question at a time (without JavaScript every question shows).
    The server scores the form (StudentAssessmentService.submit); the token
    makes a double click count as one try.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${assessment.title}"/> - Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>

<main class="mx-auto max-w-3xl px-4 py-6 sm:px-6">
    <a href="<c:url value='/student/assessments'/>" class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover"><span aria-hidden="true">&larr;</span> Assessments</a>

    <div class="mt-3 flex flex-wrap items-end justify-between gap-3">
        <div>
            <p class="text-[14px] font-bold uppercase tracking-[.12em] text-brand"><c:out value="${assessment.subject.name}"/></p>
            <h1 class="font-fun text-[2rem] font-extrabold leading-tight"><c:out value="${assessment.title}"/></h1>
        </div>
        <p class="rounded-full bg-xp-tint px-4 py-1.5 font-fun text-lg font-bold text-xp-text" data-answered-count>
            ${fn:length(assessment.questions)} questions
        </p>
    </div>
    <p class="mt-2 text-[17px] text-muted">You have one try, so take your time. Answer every question, then press <strong>Send to my teacher</strong>.</p>

    <%-- The question dots: jump to any question; a filled dot is answered. --%>
    <nav class="mt-5 hidden flex-wrap gap-2" aria-label="Questions" data-question-dots>
        <c:forEach var="question" items="${assessment.questions}" varStatus="row">
            <button class="grid h-11 w-11 cursor-pointer place-items-center rounded-full border-2 border-line bg-card font-fun text-lg font-bold text-muted transition hover:border-brand data-[answered=true]:border-brand data-[answered=true]:bg-brand-tint data-[answered=true]:text-brand data-[current=true]:!bg-brand data-[current=true]:!text-white"
                    type="button" data-goto="${row.index}" aria-label="Question ${row.count}">${row.count}</button>
        </c:forEach>
    </nav>

    <form class="mt-5" method="post" action="<c:url value='/student/assessments/${assessment.id}'/>" data-assessment-form data-assessment-id="${assessment.id}">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <input type="hidden" name="token" value="<c:out value='${token}'/>">

        <c:forEach var="question" items="${assessment.questions}" varStatus="row">
            <fieldset class="mb-5 rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]" data-question="${row.index}">
                <legend class="sr-only">Question ${row.count}</legend>
                <p class="text-[14px] font-bold uppercase tracking-[.12em] text-faint">Question ${row.count} of ${fn:length(assessment.questions)}</p>
                <p class="mt-2 whitespace-pre-line font-fun text-2xl font-bold leading-snug"><c:out value="${question.questionText}"/></p>
                <div class="mt-4 grid gap-3 sm:grid-cols-2">
                    <c:forEach var="letter" items="A,B,C,D" varStatus="choice">
                        <c:set var="choiceText" value="${letter eq 'A' ? question.optionA : letter eq 'B' ? question.optionB : letter eq 'C' ? question.optionC : question.optionD}"/>
                        <label class="answer-tile answer-${choice.index} flex min-h-[4.5rem] cursor-pointer items-center gap-3 rounded-2xl px-5 py-3 text-lg font-bold shadow-[0_4px_0_rgb(0_0_0/.18)] transition has-[:checked]:ring-4 has-[:checked]:ring-ink has-[:checked]:ring-offset-2 has-[:checked]:ring-offset-card has-[:focus-visible]:outline has-[:focus-visible]:outline-2">
                            <input class="sr-only" type="radio" name="answer_${question.id}" value="${letter}">
                            <span class="min-w-0 flex-1"><c:out value="${choiceText}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </fieldset>
        </c:forEach>

        <div class="flex flex-wrap items-center justify-between gap-3">
            <button class="hidden min-h-[3rem] cursor-pointer items-center rounded-full border-2 border-line bg-card px-6 font-fun text-lg font-bold text-ink shadow-[0_4px_0_var(--line)] hover:bg-canvas active:translate-y-1 active:shadow-none disabled:opacity-40" type="button" data-prev>&larr; Previous</button>
            <button class="hidden min-h-[3rem] cursor-pointer items-center rounded-full bg-brand px-6 font-fun text-lg font-bold text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover active:translate-y-1 active:shadow-none" type="button" data-next>Next &rarr;</button>
            <button class="ml-auto inline-flex min-h-[3rem] cursor-pointer items-center gap-2 rounded-full bg-good-text px-7 font-fun text-lg font-bold text-white shadow-[0_4px_0_rgb(0_0_0/.25)] hover:opacity-95 active:translate-y-1 active:shadow-none disabled:cursor-wait disabled:opacity-60"
                    type="submit" data-send>Send to my teacher <span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-rocket"></use></svg></span></button>
        </div>
        <p class="mt-3 text-right text-[15px] text-muted" data-unanswered hidden></p>
    </form>
</main>
<script src="<c:url value='/js/assessment-take.js'/>" defer></script>
</body>
</html>
