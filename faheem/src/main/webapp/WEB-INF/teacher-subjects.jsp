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
            <h2 id="existing-subjects-heading">My subjects</h2>
            <ul class="classroom-list subject-directory">
                <c:forEach var="subject" items="${subjects}">
                    <li>
                        <div>
                            <h3><c:out value="${subject.name}"/></h3>
                            <c:if test="${not empty subject.description}"><p class="panel-note"><c:out value="${subject.description}"/></p></c:if>
                        </div>
                        <div class="actions">
                            <a class="button" href="<c:url value='/teacher/subjects/${subject.id}'/>#subject-topics">Add topic</a>
                            <a class="button button-outline" href="<c:url value='/teacher/subjects/${subject.id}'/>">Manage</a>
                        </div>
                    </li>
                </c:forEach>
            </ul>
            <c:if test="${empty subjects}"><p class="panel-note">Your subjects will appear here after you add them.</p></c:if>
        </section>
        <div class="details-sidebar">
        <section class="panel" aria-labelledby="subject-library-heading">
            <h2 id="subject-library-heading">Subject library</h2>
            <c:choose>
                <c:when test="${empty availableSubjects}"><p class="panel-note">No other subjects are available to add.</p></c:when>
                <c:otherwise>
                    <p class="panel-note">Add a copy of a subject’s name and topics to My subjects.</p>
                    <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/reuse'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <div class="field">
                            <label for="existing-subject">Existing subject</label>
                            <select id="existing-subject" name="sourceId" required>
                                <option value="">Choose a subject</option>
                                <c:forEach var="entry" items="${availableSubjects}">
                                    <option value="${entry.id}"><c:out value="${entry.name}"/> · <c:out value="${entry.teacher.firstName}"/> <c:out value="${entry.teacher.lastName}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="actions"><button class="button button-outline" type="submit">Add to My subjects</button></div>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" id="create-subject" aria-labelledby="new-subject-heading">
            <h2 id="new-subject-heading">Create a new subject</h2>
            <form class="stack-form" method="post" enctype="multipart/form-data" action="<c:url value='/teacher/subjects'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="field"><label for="subject-name">Subject name</label><input id="subject-name" name="name" required maxlength="80" value="<c:out value='${subjectName}'/>"></div>
                <div class="field"><label for="description">Subject description (optional)</label><textarea id="description" name="description" maxlength="500" rows="3"><c:out value="${description}"/></textarea></div>
                <div class="field">
                    <label for="book">Curriculum for the new subject (optional)</label>
                    <input id="book" type="file" name="curriculumFiles" accept=".pdf,.jpg,.jpeg,.png,.webp" multiple aria-describedby="file-hint">
                    <p class="panel-note" id="file-hint">Upload the book or page images for this subject. PDF, JPEG, PNG, or WebP. Up to 10 files and 20 MB total. Faheem sends these files to Gemini when you generate an assessment.</p>
                </div>
                <div class="actions"><button class="button" type="submit">Create subject</button></div>
            </form>
        </section>
        </div>
    </div>
</main>
</body>
</html>
