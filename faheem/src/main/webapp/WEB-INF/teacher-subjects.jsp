<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Subjects | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="subjects"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title"><h1>Your subjects</h1><p>Open a subject to manage its topics, curriculum, and assessments.</p></header>
    <%@ include file="classroom-messages.jspf" %>
    <div class="teacher-grid">
        <section class="panel" aria-labelledby="existing-subjects-heading">
            <h2 id="existing-subjects-heading">Existing subjects</h2>
            <ul class="classroom-list subject-directory">
                <c:forEach var="subject" items="${subjects}">
                    <li>
                        <div>
                            <h3><c:out value="${subject.name}"/></h3>
                            <c:if test="${not empty subject.description}"><p class="panel-note"><c:out value="${subject.description}"/></p></c:if>
                        </div>
                        <a class="button button-outline" href="<c:url value='/teacher/subjects/${subject.id}'/>"
                           aria-label="Manage <c:out value='${subject.name}'/>">Manage subject</a>
                    </li>
                </c:forEach>
            </ul>
            <c:if test="${empty subjects}"><p class="panel-note">Your subjects will appear here after you add them.</p></c:if>
        </section>
        <section class="panel" id="create-subject" aria-labelledby="new-subject-heading">
            <h2 id="new-subject-heading">Create a new subject</h2>
            <form class="stack-form" method="post" enctype="multipart/form-data" action="<c:url value='/teacher/subjects'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="field"><label for="subject-name">Subject name</label><input id="subject-name" name="name" required maxlength="80" value="<c:out value='${subjectName}'/>"></div>
                <div class="field"><label for="description">Subject description (optional)</label><textarea id="description" name="description" maxlength="500" rows="3"><c:out value="${description}"/></textarea></div>
                <div class="field">
                    <label for="book">Curriculum for the new subject</label>
                    <input id="book" type="file" name="curriculumFiles" accept=".pdf,.jpg,.jpeg,.png,.webp" multiple required aria-describedby="file-hint">
                    <p class="panel-note" id="file-hint">Upload the book or page images for this subject. PDF, JPEG, PNG, or WebP. Up to 10 files and 20 MB total. Faheem sends these files to Gemini when you generate an assessment.</p>
                </div>
                <%@ include file="teacher-topic-choices.jspf" %>
                <button class="button" type="submit">Create subject</button>
            </form>
        </section>
    </div>
</main>
</body>
</html>
