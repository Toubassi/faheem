<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Review assessment | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<%-- One column: the curriculum analysis and the questions share the same width. --%>
<main class="workspace compact-workspace grid gap-4">
    <header class="workspace-title !mb-0">
        <a class="inline-flex min-h-[2.75rem] items-center gap-1.5 rounded-full border border-line bg-card px-4 text-sm font-semibold text-brand no-underline hover:border-brand hover:bg-brand-tint"
           href="<c:url value='/teacher/assessments/subject/${assessment.subject.id}'/>"><span aria-hidden="true">&larr;</span> Back to assessments</a>
        <h1><c:out value="${assessment.title}"/></h1>
        <p>
            <span class="rounded-full px-3 py-1 text-sm font-semibold ${assessment.published ? 'bg-good-tint text-good-text' : 'bg-warn-tint text-warn-text'}"><c:out value="${assessment.published ? 'Published' : 'AI draft'}"/></span>
            <c:out value="${assessment.subject.name}"/> &middot; <c:out value="${assessment.questions.size()}"/> questions
        </p>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${not empty assessment.curriculumSummary}">
        <section class="panel"><h2>Curriculum analysis</h2><p class="mt-2"><c:out value="${assessment.curriculumSummary}"/></p></section>
    </c:if>

    <c:choose>
        <c:when test="${assessment.published}">
            <%-- Published: read only, the right choice marked in green. --%>
            <ol class="grid gap-3">
                <c:forEach var="item" items="${assessment.questions}" varStatus="step">
                    <li class="panel">
                        <h2 class="text-base"><c:out value="${step.count}"/>. <c:out value="${item.questionText}"/></h2>
                        <ul class="mt-3 grid gap-2 sm:grid-cols-2">
                            <c:forTokens var="letter" items="A,B,C,D" delims=",">
                                <c:set var="choiceText" value="${letter eq 'A' ? item.optionA : letter eq 'B' ? item.optionB : letter eq 'C' ? item.optionC : item.optionD}"/>
                                <li class="rounded-lg border px-3 py-2 ${letter eq item.correctAnswer ? 'border-good bg-good-tint font-semibold text-good-text' : 'border-line'}">
                                    <c:out value="${letter}"/>. <c:out value="${choiceText}"/><c:if test="${letter eq item.correctAnswer}"> <span aria-hidden="true">&#x2713;</span><span class="sr-only">(correct answer)</span></c:if>
                                </li>
                            </c:forTokens>
                        </ul>
                        <c:if test="${not empty item.explanation}"><p class="panel-note mt-3"><c:out value="${item.explanation}"/></p></c:if>
                    </li>
                </c:forEach>
            </ol>
        </c:when>
        <c:otherwise>
            <%-- Draft: teacher-assessments.js adds and removes question rows (1 to the limit). --%>
            <form class="panel grid gap-4" method="post" action="<c:url value='/teacher/assessments/${assessment.id}/publish'/>" data-question-limit="${questionLimit}">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="flex flex-wrap items-center justify-between gap-2">
                    <h2>Questions</h2>
                    <p class="panel-note" role="status" data-question-count></p>
                </div>
                <p class="panel-note">Review the questions, choices, and answer key before publishing. Remove any question you don't want, or add your own.</p>
                <div class="grid gap-2" data-questions>
                    <c:forEach var="row" items="${draftRows}" varStatus="step">
                        <details class="author-question" name="draft-question"${step.first ? ' open' : ''}>
                            <summary>Question ${step.count}</summary>
                            <fieldset>
                                <div class="field"><label>Prompt<textarea name="question" rows="2" required maxlength="500"><c:out value="${row.question()}"/></textarea></label></div>
                                <div class="option-grid">
                                    <div class="field"><label>Choice A<input name="a" required maxlength="200" value="<c:out value='${row.a()}'/>"></label></div>
                                    <div class="field"><label>Choice B<input name="b" required maxlength="200" value="<c:out value='${row.b()}'/>"></label></div>
                                    <div class="field"><label>Choice C<input name="c" required maxlength="200" value="<c:out value='${row.c()}'/>"></label></div>
                                    <div class="field"><label>Choice D<input name="d" required maxlength="200" value="<c:out value='${row.d()}'/>"></label></div>
                                </div>
                                <div class="field"><label>Correct answer<select name="correct" required>
                                    <option value="">Choose the correct answer</option>
                                    <c:forTokens var="letter" items="A,B,C,D" delims=",">
                                        <option value="${letter}" ${letter eq row.correct() ? 'selected' : ''}><c:out value="${letter}"/></option>
                                    </c:forTokens>
                                </select></label></div>
                                <div class="field"><label>Explanation (optional)<textarea name="explanation" rows="2" maxlength="1000"><c:out value="${row.explanation()}"/></textarea></label></div>
                                <button class="button button-outline remove-question" type="button">Remove question</button>
                            </fieldset>
                        </details>
                    </c:forEach>
                </div>
                <div><button class="button button-outline" type="button" data-add-question>+ Add a question</button></div>

                <%-- The confirmation as a clear tick box card. --%>
                <label class="flex cursor-pointer items-center gap-3 rounded-xl border-2 border-line bg-canvas p-4 font-semibold has-[:checked]:border-good has-[:checked]:bg-good-tint">
                    <input class="h-6 w-6 shrink-0 cursor-pointer accent-[var(--teal)]" type="checkbox" name="confirmed" value="true">
                    I reviewed the questions and correct answers.
                </label>
                <div class="actions">
                    <button class="button button-outline" type="submit">Save draft</button>
                    <button class="button" type="submit" name="publish" value="true" data-publish>Confirm and publish</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</main>
<script src="<c:url value='/js/teacher-assessments.js'/>" defer></script>
</body>
</html>
