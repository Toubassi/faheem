<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Teacher assessments | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <c:if test="${not empty subject}"><a href="<c:url value='/teacher/assessments'/>">All assessment subjects</a></c:if>
        <h1><c:out value="${empty subject ? 'Assessments' : subject.name}"/></h1>
        <p>Create tests by hand or generate a draft from your curriculum.</p>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <c:choose>
        <c:when test="${empty subject}">
            <section class="panel">
                <h2>Choose a subject</h2>
                <c:if test="${empty subjects}"><a href="<c:url value='/teacher/subjects'/>">Add a subject</a></c:if>
                <ul class="classroom-list"><c:forEach var="item" items="${subjects}">
                    <li><a href="<c:url value='/teacher/assessments/subject/${item.id}'/>"><c:out value="${item.name}"/></a></li>
                </c:forEach></ul>
            </section>
        </c:when>
        <c:otherwise>
            <section class="panel">
                <h2>Saved assessments</h2>
                <c:if test="${empty assessments}"><p class="panel-note">No assessments saved for this subject yet.</p></c:if>
                <ul class="classroom-list"><c:forEach var="test" items="${assessments}">
                    <li><a href="<c:url value='/teacher/assessments/${test.id}'/>"><c:out value="${test.title}"/></a>
                        <span class="count"><c:out value="${test.published ? 'Published' : 'Draft'}"/></span></li>
                </c:forEach></ul>
            </section>
            <c:choose>
                <c:when test="${empty topics}">
                    <div class="notice">Add at least one topic before creating a test. <a href="<c:url value='/teacher/subjects/${subject.id}'/>#subject-topics">Manage topics</a></div>
                </c:when>
                <c:otherwise>
                    <div class="teacher-grid assessment-authoring" id="assessment-authoring">
                        <section class="panel">
                            <h2>Generate with Faheem AI</h2>
                            <c:choose>
                                <c:when test="${not hasCurriculum}"><p><a href="<c:url value='/teacher/subjects/${subject.id}'/>#subject-curriculum">Upload a curriculum</a> to generate questions.</p></c:when>
                                <c:when test="${not geminiConfigured}"><p class="panel-note">Faheem AI is unavailable until the server has an API key.</p></c:when>
                                <c:otherwise>
                                    <form class="stack-form" method="post" action="<c:url value='/teacher/assessments/subject/${subject.id}/generate'/>">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <div class="field"><label>Assessment title<input name="title" maxlength="100" required></label></div>
                                        <div class="field"><label>Topic<select name="topicId" required>
                                            <c:forEach var="topic" items="${topics}"><option value="${topic.id}"<c:if test="${topic.id eq selectedTopicId}"> selected</c:if>><c:out value="${topic.name}"/></option></c:forEach>
                                        </select></label></div>
                                        <div class="field"><label>Difficulty<select name="difficulty">
                                            <c:forEach var="level" items="${difficulties}"><option><c:out value="${level}"/></option></c:forEach>
                                        </select></label></div>
                                        <%-- Each timed sitting contains ten questions. --%>
                                        <input type="hidden" name="count" value="10">
                                        <p class="panel-note">Generates ten questions with one minute per question.</p>
                                        <button class="button" type="submit">Generate draft</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </section>
                        <section class="panel">
                            <h2>Write a manual assessment</h2>
                            <p class="panel-note">Add each question as you finish it. You need ${questionLimit} distinct questions to publish.</p>
                            <form id="manual-assessment" class="stack-form" method="post" action="<c:url value='/teacher/assessments/subject/${subject.id}/manual'/>" data-question-limit="${questionLimit}">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <div class="field"><label>Assessment title<input name="title" maxlength="100" required value="<c:out value='${manualTitle}'/>"></label></div>
                                <div class="field"><label>Topic<select name="topicId" required>
                                    <c:forEach var="topic" items="${topics}"><option value="${topic.id}"<c:if test="${topic.id eq (empty manualTopicId ? selectedTopicId : manualTopicId)}"> selected</c:if>><c:out value="${topic.name}"/></option></c:forEach>
                                </select></label></div>
                                <div class="field"><label>Difficulty<select name="difficulty">
                                    <c:forEach var="level" items="${difficulties}"><option<c:if test="${level eq manualDifficulty}"> selected</c:if>><c:out value="${level}"/></option></c:forEach>
                                </select></label></div>
                                <div id="manual-questions">
                                    <c:forEach var="row" items="${manualRows}" varStatus="step">
                                        <details class="author-question" name="manual-question"${step.first ? ' open' : ''}>
                                            <summary>Question ${step.count}</summary>
                                            <fieldset>
                                                <div class="field"><label>Prompt<textarea name="question" maxlength="500" rows="2" required><c:out value="${row.question()}"/></textarea></label></div>
                                                <div class="option-grid">
                                                    <div class="field"><label>Choice A<input name="a" maxlength="200" required value="<c:out value='${row.a()}'/>"></label></div>
                                                    <div class="field"><label>Choice B<input name="b" maxlength="200" required value="<c:out value='${row.b()}'/>"></label></div>
                                                    <div class="field"><label>Choice C<input name="c" maxlength="200" required value="<c:out value='${row.c()}'/>"></label></div>
                                                    <div class="field"><label>Choice D<input name="d" maxlength="200" required value="<c:out value='${row.d()}'/>"></label></div>
                                                </div>
                                                <div class="field"><label>Correct choice<select name="correct">
                                                    <c:forTokens var="letter" items="A,B,C,D" delims=","><option<c:if test="${row.correct() eq letter}"> selected</c:if>><c:out value="${letter}"/></option></c:forTokens>
                                                </select></label></div>
                                                <div class="field"><label>Explanation (optional)<textarea name="explanation" maxlength="1000" rows="2"><c:out value="${row.explanation()}"/></textarea></label></div>
                                                <button class="button button-outline remove-question" type="button">Remove question</button>
                                            </fieldset>
                                        </details>
                                    </c:forEach>
                                </div>
                                <p id="question-count" class="panel-note" role="status"></p>
                                <div class="form-actions">
                                    <button class="button button-outline" id="add-question" type="button">Add next question</button>
                                    <button class="button" type="submit" id="publish-manual">Publish manual assessment</button>
                                </div>
                            </form>
                        </section>
                    </div>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</main>
<script src="<c:url value='/js/teacher-assessments.js'/>" defer></script>
</body>
</html>
