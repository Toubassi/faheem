<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Manage students | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Teacher</p>
        <h1>My Students</h1>
        <p>Create student accounts and share their usernames and passwords with them. You only see your own students.</p>
    </div>

    <c:if test="${not empty errors}">
        <div role="alert" class="notice notice-error">
            <ul>
                <c:forEach var="error" items="${errors}">
                    <li><c:out value="${error}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <%-- One column: the add-student form folds into a dropdown bar, so both
         tables use the full width. It opens by itself when the form has errors,
         and the browser opens it for the dashboard's #add-student link.
         OUTSIDE BASICS: <details>/<summary> (plain HTML, no JavaScript). --%>
    <div class="grid gap-5">
        <details class="group panel"${not empty errors ? ' open' : ''}>
            <summary class="flex min-h-[2.75rem] cursor-pointer list-none items-center justify-between gap-3 [&::-webkit-details-marker]:hidden">
                <span>
                    <span class="block font-fun text-xl font-bold">Add a student</span>
                    <span class="panel-note">Student accounts are created by teachers only.</span>
                </span>
                <span class="button">
                    <span class="group-open:hidden">+ New student</span><span class="hidden group-open:inline">Close</span>
                </span>
            </summary>
            <form id="add-student" method="post" action="${pageContext.request.contextPath}/teacher/students" class="stack-form grid gap-4 md:grid-cols-2">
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
                <div class="actions md:col-span-2">
                    <button type="submit" class="button">Create student account</button>
                </div>
            </form>
        </details>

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
                        <div class="text-4xl" aria-hidden="true">&#x1F393;</div>
                        <h3>No students yet</h3>
                        <p>Press "+ New student" above to create the first account.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table roster-table">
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
                                    <%-- The username opens the student's profile. --%>
                                    <td class="username"><a class="user-link" href="<c:url value='/teacher/students/${student.id}'/>"><c:out value="${student.username}"/></a></td>
                                    <td>
                                        <div class="actions">
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}'/>"
                                               aria-label="View details for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">Details</a>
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

    </div>
</main>
</body>
</html>
