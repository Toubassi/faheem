<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- New assessment: write it by hand (published at once) or let Faheem AI
     draft it from the subject's curriculum (checked before publishing). --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>New assessment | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Assessments</p>
        <h1>New assessment</h1>
        <p>Pick a subject, then write the questions yourself or let Faheem AI draft them.</p>
    </div>

    <div class="grid items-start gap-5 lg:grid-cols-[minmax(0,1.6fr)_minmax(0,1fr)]">
        <section class="panel">
            <h2>Write it yourself</h2>
            <p class="panel-note mt-1">Published for your students as soon as you save it.</p>
            <c:if test="${not empty error}"><p class="notice notice-error" role="alert"><c:out value="${error}"/></p></c:if>
            <form class="stack-form" method="post" action="<c:url value='/teacher/assessments/manual'/>" data-question-editor>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="grid gap-3 sm:grid-cols-2">
                    <div class="field"><label>Subject<select name="subjectId" required>
                        <option value="">Choose a subject</option>
                        <c:forEach var="subject" items="${subjects}"><option value="${subject.id}"<c:if test="${subject.id eq selectedSubjectId}"> selected</c:if>><c:out value="${subject.name}"/></option></c:forEach>
                    </select></label></div>
                    <div class="field"><label>Title<input name="title" maxlength="100" required value="<c:out value='${title}'/>"></label></div>
                </div>
                <%@ include file="assessment-question-rows.jspf" %>
                <div class="mt-2 flex flex-wrap gap-3 border-t-2 border-line pt-4">
                    <button class="button" type="submit">Publish assessment</button>
                </div>
            </form>
        </section>

        <section class="panel">
            <h2>&#x2728; Draft with Faheem AI</h2>
            <p class="panel-note mt-1">Faheem AI reads the subject's curriculum and writes the questions. You check them before students see anything.</p>
            <c:choose>
                <c:when test="${not geminiConfigured}">
                    <p class="notice">Faheem AI is off until the server has a Gemini API key.</p>
                </c:when>
                <c:otherwise>
                    <form class="stack-form" method="post" action="<c:url value='/teacher/assessments/generate'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <div class="field"><label>Subject<select name="subjectId" required>
                            <option value="">Choose a subject</option>
                            <c:forEach var="subject" items="${subjects}">
                                <option value="${subject.id}"<c:if test="${subject.id eq selectedSubjectId}"> selected</c:if><c:if test="${not curriculumBySubject[subject.id]}"> disabled</c:if>>
                                    <c:out value="${subject.name}"/><c:if test="${not curriculumBySubject[subject.id]}"> (upload a curriculum first)</c:if>
                                </option>
                            </c:forEach>
                        </select></label></div>
                        <div class="field"><label>Title<input name="title" maxlength="100" required></label></div>
                        <div class="field max-w-[12rem]"><label>Number of questions<input name="count" type="number" min="1" value="10" required></label></div>
                        <div><button class="button" type="submit">Draft questions</button></div>
                    </form>
                    <p class="panel-note mt-3">A subject needs a curriculum file. Upload one on <a href="<c:url value='/teacher/subjects'/>">My Subjects</a>.</p>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <%-- The way back is at the end of the page. --%>
    <div class="mt-6">
        <a class="button button-outline" href="<c:url value='/teacher/assessments'/>">&larr; Back to Assessments</a>
    </div>
</main>
<script src="<c:url value='/js/teacher-assessments.js'/>" defer></script>
</body>
</html>
