<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Manage subject | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="subjects"/>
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
    <div class="teacher-grid">
        <div class="details-sidebar">
            <section class="panel" id="subject-topics" aria-labelledby="add-topic-heading">
                <h2 id="add-topic-heading">Add a topic to <c:out value="${subject.name}"/></h2>
                <%@ include file="classroom-messages.jspf" %>
                <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/topics'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <div class="field"><label for="topic-name">Topic name</label><input id="topic-name" name="topicName" required maxlength="100" value="<c:out value='${topicName}'/>"></div>
                    <details <c:if test="${not empty topicName}">open</c:if>>
                        <summary>Description and difficulty (optional)</summary>
                        <div class="field"><label for="topic-description">Description</label><textarea id="topic-description" name="description" maxlength="500" rows="3"><c:out value="${topicDescription}"/></textarea></div>
                        <div class="field"><label for="difficulty">Difficulty</label><select id="difficulty" name="difficulty">
                            <option value="BEGINNER">Beginner</option>
                            <option value="INTERMEDIATE" ${topicDifficulty eq 'INTERMEDIATE' ? 'selected' : ''}>Intermediate</option>
                            <option value="ADVANCED" ${topicDifficulty eq 'ADVANCED' ? 'selected' : ''}>Advanced</option>
                        </select></div>
                    </details>
                    <div><button class="button" type="submit">Add topic</button></div>
                </form>
            </section>
            <section class="panel" aria-labelledby="existing-topics-heading">
                <h2 id="existing-topics-heading">Topics in <c:out value="${subject.name}"/></h2>
                <ul class="classroom-list"><c:forEach var="topic" items="${topics}"><li>
                    <strong><c:out value="${topic.name}"/></strong>
                    <span class="panel-note"><c:out value="${topic.difficulty}"/></span>
                    <c:if test="${not empty topic.description}"><p class="panel-note"><c:out value="${topic.description}"/></p></c:if>
                    <c:set var="editing" value="${editingTopicId eq topic.id}"/>
                    <div class="topic-row-actions">
                        <c:url var="topicAssessmentUrl" value="/teacher/assessments/subject/${subject.id}">
                            <c:param name="topicId" value="${topic.id}"/>
                        </c:url>
                        <a class="button button-outline" href="<c:out value='${topicAssessmentUrl}'/>#assessment-authoring">Create assessment</a>
                        <details ${editing ? 'open' : ''}>
                            <summary>Edit topic</summary>
                            <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/topics/${topic.id}/edit'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <div class="field"><label>Topic name<input name="topicName" required maxlength="100" value="<c:out value='${editing ? editTopicName : topic.name}'/>"></label></div>
                                <div class="field"><label>Description<textarea name="description" maxlength="500" rows="2"><c:out value="${editing ? editTopicDescription : topic.description}"/></textarea></label></div>
                                <div class="field"><label>Difficulty<select name="difficulty">
                                    <c:forTokens var="level" items="BEGINNER,INTERMEDIATE,ADVANCED" delims=",">
                                        <option value="${level}" ${(editing ? editTopicDifficulty : topic.difficulty) eq level ? 'selected' : ''}><c:out value="${level}"/></option>
                                    </c:forTokens>
                                </select></label></div>
                                <div><button class="button" type="submit">Save topic</button></div>
                            </form>
                        </details>
                        <details>
                            <summary>Delete topic</summary>
                            <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/topics/${topic.id}/delete'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <p class="panel-note">Permanently delete <c:out value="${topic.name}"/>? Topics with questions or student work are protected.</p>
                                <div><button class="button button-danger-outline" type="submit">Confirm deletion</button></div>
                            </form>
                        </details>
                    </div>
                </li></c:forEach></ul>
                <c:if test="${empty topics}"><p class="panel-note">Add your first topic above.</p></c:if>
            </section>
        </div>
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
            <section class="panel" aria-labelledby="edit-subject-heading">
                <h2 id="edit-subject-heading">Edit subject</h2>
                <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/edit'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <div class="field"><label for="subject-name">Name</label><input id="subject-name" name="name" required maxlength="80" value="<c:out value='${subject.name}'/>"></div>
                    <div class="field"><label for="subject-description">Description</label><textarea id="subject-description" name="description" maxlength="500" rows="3"><c:out value="${subject.description}"/></textarea></div>
                    <div><button class="button button-outline" type="submit">Save changes</button></div>
                </form>
                <details>
                    <summary>Delete subject</summary>
                    <p class="panel-note">Permanently delete this subject, its topics, and curriculum. Subjects linked to student work or assessments must be kept.</p>
                    <form method="post" action="<c:url value='/teacher/subjects/${subject.id}/delete'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <button class="button button-danger-outline" type="submit">Confirm deletion</button>
                    </form>
                </details>
            </section>
        </div>
        <section class="panel" id="add-topic">
            <h2>Add a topic to <c:out value="${subject.name}"/></h2>
            <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/topics'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="field"><label for="topic-name">Topic name</label><input id="topic-name" name="topicName" required maxlength="100"></div>
                <div class="field"><label for="description">Topic description (optional)</label><textarea id="description" name="description" maxlength="500" rows="3"></textarea></div>
                <button class="button" type="submit">Add topic</button>
            </form>
        </section>
    </div>
</main>
</body>
</html>
