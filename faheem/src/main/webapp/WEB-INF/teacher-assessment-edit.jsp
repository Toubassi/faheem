<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Edit one assessment. Once a student sent a try ("locked") the questions
     are shown read-only, so every result keeps matching its questions. --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${assessment.title}"/> | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow"><c:out value="${assessment.subject.name}"/></p>
        <h1><c:out value="${assessment.title}"/></h1>
        <p>
            <c:choose>
                <c:when test="${locked}">Students already took this assessment, so it is read-only.</c:when>
                <c:when test="${assessment.published}">Published. Changes reach students straight away.</c:when>
                <c:when test="${assessment.aiGenerated}">An AI draft. Check every question, then publish it.</c:when>
                <c:otherwise>A draft. Publish it when it is ready.</c:otherwise>
            </c:choose>
        </p>
    </div>

    <c:choose>
        <c:when test="${locked}">
            <section class="panel">
                <ol class="grid gap-3">
                    <c:forEach var="row" items="${rows}" varStatus="step">
                        <li class="rounded-2xl border-2 border-line p-4">
                            <p class="font-fun text-lg font-bold">${step.count}. <c:out value="${row.question()}"/></p>
                            <ul class="mt-2 grid gap-1 sm:grid-cols-2">
                                <c:forTokens var="letter" items="A,B,C,D" delims=",">
                                    <c:set var="text" value="${letter eq 'A' ? row.a() : letter eq 'B' ? row.b() : letter eq 'C' ? row.c() : row.d()}"/>
                                    <li class="rounded-xl px-3 py-1.5 ${row.correct() eq letter ? 'bg-good-tint font-bold text-good-text' : 'bg-canvas'}"><c:out value="${letter}"/>. <c:out value="${text}"/></li>
                                </c:forTokens>
                            </ul>
                            <c:if test="${not empty row.explanation()}"><p class="panel-note mt-2"><c:out value="${row.explanation()}"/></p></c:if>
                        </li>
                    </c:forEach>
                </ol>
            </section>
        </c:when>
        <c:otherwise>
            <section class="panel">
                <c:if test="${not empty error}"><p class="notice notice-error" role="alert"><c:out value="${error}"/></p></c:if>
                <c:if test="${assessment.aiGenerated and not empty assessment.curriculumSummary}">
                    <p class="notice">&#x2728; <c:out value="${assessment.curriculumSummary}"/></p>
                </c:if>
                <form class="stack-form" method="post" action="<c:url value='/teacher/assessments/${assessment.id}'/>" data-question-editor>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <div class="field"><label>Title<input name="title" maxlength="100" required value="<c:out value='${title}'/>"></label></div>
                    <%@ include file="assessment-question-rows.jspf" %>
                    <c:if test="${not assessment.published and assessment.aiGenerated}">
                        <label class="mt-2 flex cursor-pointer items-center gap-2 font-semibold">
                            <input class="h-5 w-5 accent-[var(--brand)]" type="checkbox" name="confirmed" value="true">
                            I checked every question and answer.
                        </label>
                    </c:if>
                    <div class="mt-2 flex flex-wrap gap-3 border-t-2 border-line pt-4">
                        <c:choose>
                            <c:when test="${assessment.published}">
                                <button class="button" type="submit" name="publish" value="true">Save changes</button>
                            </c:when>
                            <c:otherwise>
                                <button class="button" type="submit" name="publish" value="true">Publish</button>
                                <button class="button button-outline" type="submit" name="publish" value="false">Save draft</button>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </form>
            </section>
        </c:otherwise>
    </c:choose>

    <%-- The way back is at the end of the page. --%>
    <div class="mt-6">
        <a class="button button-outline" href="<c:url value='/teacher/assessments'/>">&larr; Back to Assessments</a>
    </div>
</main>
<script src="<c:url value='/js/teacher-assessments.js'/>" defer></script>
</body>
</html>
