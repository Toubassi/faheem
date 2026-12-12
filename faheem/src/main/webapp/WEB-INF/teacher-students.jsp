<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Manage students | Faheem</title>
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
    <div class="workspace-title">
        <p class="eyebrow">Teacher workspace</p>
        <h1>Your students<c:if test="${not empty teacherName}">, <c:out value="${teacherName}"/></c:if></h1>
        <p>Create student accounts and share their usernames and passwords with them.</p>
    </div>

    <c:if test="${param.created != null}">
        <div role="status" class="notice">
            Student account created successfully.
        </div>
    </c:if>
    <c:if test="${not empty status}">
        <div role="status" class="notice"><c:out value="${status}"/></div>
    </c:if>
    <c:if test="${not empty errors}">
        <div role="alert" class="notice notice-error">
            <ul>
                <c:forEach var="error" items="${errors}">
                    <li><c:out value="${error}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <div class="teacher-grid">
        <section class="panel">
            <h2 id="add-student">Add a student</h2>
            <p class="panel-note">Student accounts are created by teachers only.</p>
            <form method="post" action="${pageContext.request.contextPath}/teacher/students" class="stack-form">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" autocomplete="given-name"
                           value="<c:out value='${form.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" autocomplete="family-name"
                           value="<c:out value='${form.lastName}'/>">
                </div>
                <div class="field">
                    <label for="username">Student username</label>
                    <input id="username" name="username" type="text" required minlength="3" maxlength="50" autocomplete="off"
                           value="<c:out value='${form.username}'/>">
                    <p class="panel-note">Use a username without @. Students sign in with this name.</p>
                </div>
                <div class="field">
                    <label for="password">Temporary password</label>
                    <input id="password" name="password" type="password" required minlength="8" maxlength="100" autocomplete="new-password">
                </div>
                <div class="actions">
                    <button type="submit" class="button">Create student account</button>
                </div>
            </form>
        </section>

        <section class="panel">
            <div class="section-heading">
                <div>
                    <h2 id="my-students">My students</h2>
                    <p class="panel-note">Students you teach.</p>
                </div>
                <span class="count"><c:out value="${myStudents.size()}"/> total</span>
            </div>
            <c:choose>
                <c:when test="${empty myStudents}">
                    <div class="empty-state">
                        <p>No students yet</p>
                        <p class="panel-note">Create one with the form, or add an existing student below.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table">
                            <thead>
                            <tr>
                                <th scope="col">Student</th>
                                <th scope="col">Username</th>
                                <th scope="col">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="student" items="${myStudents}">
                                <tr>
                                    <td><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></td>
                                    <td><c:out value="${student.username}"/></td>
                                    <td>
                                        <div class="actions">
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}'/>"
                                               aria-label="View details for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">View details</a>
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/dashboard'/>"
                                               aria-label="View progress for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">View progress</a>
                                            <%@ include file="teacher-roster-actions.jspf" %>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="panel">
            <div class="section-heading">
                <div>
                    <h2>Other students</h2>
                    <p class="panel-note">Students you do not teach. Add one to your own list.</p>
                </div>
                <span class="count"><c:out value="${otherStudents.size()}"/> total</span>
            </div>
            <c:choose>
                <c:when test="${empty otherStudents}">
                    <div class="empty-state">
                        <p>Nobody else</p>
                        <p class="panel-note">Every student account already has you as a teacher.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table">
                            <thead>
                            <tr>
                                <th scope="col">Student</th>
                                <th scope="col">Username</th>
                                <th scope="col">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="student" items="${otherStudents}">
                                <tr>
                                    <td><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></td>
                                    <td><c:out value="${student.username}"/></td>
                                    <td>
                                        <%-- POST, not a link: this changes data, and Spring Security
                                             only accepts a POST carrying the CSRF token. --%>
                                        <div class="actions">
                                            <form method="post" action="<c:url value='/teacher/students/${student.id}/roster'/>">
                                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                                <button type="submit" class="button button-outline">Add to my students</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</body>
</html>
