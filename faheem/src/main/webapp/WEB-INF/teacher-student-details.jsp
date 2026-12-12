<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Student details | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <a href="<c:url value='/teacher/students'/>">← All students</a>
        <h1><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></h1>
        <p>Student details</p>
        <c:if test="${canViewProgress}">
            <div class="actions subject-header-actions">
                <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/dashboard'/>">View progress</a>
            </div>
        </c:if>
    </header>
    <c:if test="${not empty status}"><div class="notice" role="status"><c:out value="${status}"/></div></c:if>
    <c:if test="${not empty errors}">
        <div class="notice notice-error" role="alert">
            <ul><c:forEach var="error" items="${errors}"><li><c:out value="${error}"/></li></c:forEach></ul>
        </div>
    </c:if>
    <div class="teacher-grid student-details-grid">
        <section class="panel" aria-labelledby="edit-title">
            <h2 id="edit-title">Edit account</h2>
            <form method="post" action="<c:url value='/teacher/students/${student.id}'/>" class="stack-form">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" autocomplete="given-name" value="<c:out value='${form.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" autocomplete="family-name" value="<c:out value='${form.lastName}'/>">
                </div>
                <div class="field">
                    <label for="username">Username</label>
                    <input id="username" name="username" type="text" required minlength="3" maxlength="50" autocomplete="off" value="<c:out value='${form.username}'/>">
                </div>
                <div class="field">
                    <label for="password">New password (optional)</label>
                    <input id="password" name="password" type="password" minlength="8" maxlength="100" autocomplete="new-password" aria-describedby="password-help">
                    <p id="password-help" class="panel-note">Leave blank to keep the current password.</p>
                </div>
                <c:if test="${not empty availableSubjects}">
                    <fieldset class="assignment-list">
                        <legend>Assign subjects</legend>
                        <c:forEach var="subject" items="${availableSubjects}">
                            <label><input type="checkbox" name="subjectIds" value="${subject.id}"<c:if test="${form.subjectIds.contains(subject.id)}"> checked</c:if>>
                                <span><c:out value="${subject.name}"/></span>
                            </label>
                        </c:forEach>
                    </fieldset>
                </c:if>
                <div class="actions"><button class="button" type="submit">Save changes</button></div>
            </form>
        </section>
        <div class="details-sidebar">
            <section class="panel" aria-labelledby="summary-title">
                <h2 id="summary-title">Student overview</h2>
                <dl class="details-stats">
                    <div><dt>Level</dt><dd><c:out value="${student.level}"/></dd></div>
                    <div><dt>Total XP</dt><dd><c:out value="${student.totalXp}"/></dd></div>
                    <div><dt>Created</dt><dd><time datetime="${student.createdAt.toLocalDate()}"><c:out value="${student.createdAt.toLocalDate()}"/></time></dd></div>
                </dl>
                <h3>Assigned subjects</h3>
                <c:choose>
                    <c:when test="${empty student.assignedSubjects}"><p class="panel-note">No subjects assigned yet.</p></c:when>
                    <c:otherwise><ul><c:forEach var="subject" items="${student.assignedSubjects}"><li><c:out value="${subject.name}"/></li></c:forEach></ul></c:otherwise>
                </c:choose>
            </section>
            <section class="panel" aria-labelledby="teachers-title">
                <h2 id="teachers-title">Teachers</h2>
                <p class="panel-note">Who teaches this student. A student can have more than one.</p>

                <c:choose>
                    <c:when test="${empty studentTeachers}">
                        <p class="panel-note">Nobody teaches this student yet.</p>
                    </c:when>
                    <c:otherwise>
                        <ul class="data-list">
                            <c:forEach var="teacher" items="${studentTeachers}">
                                <li class="subject-topic teacher-row">
                                    <strong><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/></strong>
                                    <%-- POST, not a link: it changes data, and Spring Security
                                         only accepts a POST carrying the CSRF token. --%>
                                    <form class="actions" method="post" action="<c:url value='/teacher/students/${student.id}/teachers/${teacher.id}/remove'/>">
                                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                        <button type="submit" class="button button-outline"
                                                aria-label="Remove <c:out value='${teacher.firstName}'/> <c:out value='${teacher.lastName}'/> from this student">Remove</button>
                                    </form>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>

                <c:if test="${not empty addableTeachers}">
                    <h3>Add a teacher</h3>
                    <form method="post" action="<c:url value='/teacher/students/${student.id}/teachers'/>" class="stack-form">
                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                        <div class="field">
                            <label for="teacherId">Teacher</label>
                            <select id="teacherId" name="teacherId" required>
                                <c:forEach var="candidate" items="${addableTeachers}">
                                    <option value="${candidate.id}"><c:out value="${candidate.firstName}"/> <c:out value="${candidate.lastName}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="actions"><button class="button" type="submit">Add teacher</button></div>
                    </form>
                </c:if>
            </section>
            <section class="panel" aria-labelledby="delete-title">
                <h2 id="delete-title">Delete account</h2>
                <p class="panel-note">This permanently removes the account and its learning history.</p>
                <div class="actions">
                    <a class="button button-danger-outline" href="<c:url value='/teacher/students/${student.id}/delete'/>">Delete student</a>
                </div>
            </section>
        </div>
    </div>
</main>
</body>
</html>
