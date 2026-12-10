<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Manage subject | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <a href="<c:url value='/teacher/subjects'/>">All subjects</a>
        <h1><c:out value="${subject.name}"/></h1>
        <c:if test="${not empty subject.description}"><p><c:out value="${subject.description}"/></p></c:if>
        <div class="form-actions subject-header-actions">
            <a class="button button-outline" href="<c:url value='/teacher/assessments/subject/${subject.id}'/>">Assessments for <c:out value="${subject.name}"/></a>
        </div>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <div class="teacher-grid">
        <div class="details-sidebar">
            <section class="panel" id="subject-curriculum" aria-labelledby="curriculum-heading">
                <h2 id="curriculum-heading">Curriculum for <c:out value="${subject.name}"/></h2>
                <c:choose>
                    <c:when test="${fileCount gt 0}">
                        <p class="panel-note"><c:out value="${fileCount}"/> <c:out value="${fileCount eq 1 ? 'file uploaded' : 'files uploaded'}"/>.</p>
                    </c:when>
                    <c:otherwise>
                        <form class="stack-form" method="post" enctype="multipart/form-data" action="<c:url value='/teacher/subjects/${subject.id}/curriculum'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <div class="field"><label for="book">Book or page images</label><input id="book" type="file" name="curriculumFiles" multiple required accept=".pdf,.jpg,.jpeg,.png,.webp" aria-describedby="curriculum-file-hint"></div>
                            <p class="panel-note" id="curriculum-file-hint">Up to 10 files and 20 MB total. Faheem sends these files to Gemini when you generate an assessment.</p>
                            <button class="button" type="submit">Upload to <c:out value="${subject.name}"/></button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </section>
            <section class="panel" aria-labelledby="existing-topics-heading">
                <h2 id="existing-topics-heading">Topics in <c:out value="${subject.name}"/></h2>
                <ul class="classroom-list"><c:forEach var="topic" items="${topics}"><li>
                    <strong><c:out value="${topic.name}"/></strong>
                    <c:if test="${not empty topic.description}"><p class="panel-note"><c:out value="${topic.description}"/></p></c:if>
                </li></c:forEach></ul>
                <c:if test="${empty topics}"><p class="panel-note">Add topics to create a learning path or assessment.</p></c:if>
            </section>
        </div>
        <section class="panel" id="subject-topics" aria-labelledby="add-topic-heading">
            <h2 id="add-topic-heading">Add a topic to <c:out value="${subject.name}"/></h2>
            <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/topics'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="field"><label for="topic-name">Topic name</label><input id="topic-name" name="topicName" maxlength="100" required></div>
                <div class="field"><label for="description">Topic description (optional)</label><textarea id="description" name="description" maxlength="500" rows="3"></textarea></div>
                <div class="field"><label for="difficulty">Difficulty</label><select id="difficulty" name="difficulty"><option value="BEGINNER">Beginner</option><option value="INTERMEDIATE">Intermediate</option><option value="ADVANCED">Advanced</option></select></div>
                <button class="button" type="submit">Add topic to <c:out value="${subject.name}"/></button>
            </form>
        </section>
    </div>
</main>
</body>
</html>
