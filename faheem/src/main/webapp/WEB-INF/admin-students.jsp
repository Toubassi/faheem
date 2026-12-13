<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Students | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
    <script src="<c:url value='/js/admin-students.js'/>" defer></script>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Students</h1>
        <p>Every student account, who teaches them and their school. A student's school comes from their teachers.</p>
    </div>

    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${not empty errors}">
        <div role="alert" class="notice notice-error">
            <ul><c:forEach var="error" items="${errors}"><li><c:out value="${error}"/></li></c:forEach></ul>
        </div>
    </c:if>

    <details class="group panel mb-5"${not empty errors ? ' open' : ''}>
        <summary class="flex min-h-[2.75rem] cursor-pointer list-none items-center justify-between gap-3 [&::-webkit-details-marker]:hidden">
            <span>
                <span class="block font-display text-lg font-semibold">Add a student</span>
                <span class="panel-note">Pick their teacher(s) now or later. With no teacher they have no school.</span>
            </span>
            <span class="button">
                <span class="group-open:hidden">+ New student</span><span class="hidden group-open:inline">Close</span>
            </span>
        </summary>
        <form method="post" action="<c:url value='/admin/students'/>" class="stack-form mt-4 grid gap-4 md:grid-cols-2">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <div class="field">
                <label for="firstName">First name</label>
                <input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.firstName}'/>">
            </div>
            <div class="field">
                <label for="lastName">Last name</label>
                <input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.lastName}'/>">
            </div>
            <div class="field">
                <label for="username">Username</label>
                <input id="username" name="username" type="text" required minlength="3" maxlength="50" autocomplete="off" value="<c:out value='${form.username}'/>">
                <p class="panel-note">No @ or spaces. Students sign in with this.</p>
            </div>
            <div class="field">
                <label for="password">Temporary password</label>
                <input id="password" name="password" type="password" required minlength="8" maxlength="72" autocomplete="new-password">
            </div>
            <fieldset class="assignment-list md:col-span-2">
                <legend>Teachers (optional)</legend>
                <c:forEach var="teacher" items="${allTeachers}">
                    <label><input type="checkbox" name="teacherIds" value="${teacher.id}"<c:if test="${chosenTeacherIds.contains(teacher.id)}"> checked</c:if>>
                        <span><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/>
                            <span class="panel-note"><c:out value="${empty teacher.school ? 'No school' : teacher.school.name}"/></span></span>
                    </label>
                </c:forEach>
            </fieldset>
            <div class="actions md:col-span-2"><button type="submit" class="button">Create student account</button></div>
        </form>
    </details>

    <section class="panel">
        <div class="section-heading">
            <div class="field grow">
                <label for="student-filter">Find a student</label>
                <input id="student-filter" type="search" placeholder="Name, username or teacher" autocomplete="off" data-student-filter>
            </div>
            <span class="count"><c:out value="${students.size()}"/> total</span>
        </div>
        <c:choose>
            <c:when test="${empty students}">
                <div class="empty-state"><p>No students yet</p><p class="panel-note">Teachers add students from their Students page.</p></div>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="student-table">
                        <thead>
                        <tr>
                            <th scope="col">Student</th>
                            <th scope="col">Username</th>
                            <th scope="col">Teacher(s)</th>
                            <th scope="col">School</th>
                            <th scope="col">XP</th>
                            <th scope="col">Created</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="student" items="${students}">
                            <tr data-student-row>
                                <td><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></td>
                                <td class="username"><a class="user-link" href="<c:url value='/admin/students/${student.id}'/>"><c:out value="${student.username}"/></a></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty student.teachers}"><span class="panel-note">No teacher</span></c:when>
                                        <c:otherwise>
                                            <c:forEach var="teacher" items="${student.teachers}" varStatus="loop">
                                                <c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/><c:if test="${!loop.last}">, </c:if>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <%-- Worked out from the teachers: see Student.getSchoolNames(). --%>
                                    <c:choose>
                                        <c:when test="${empty student.schoolNames}"><span class="panel-note">No school</span></c:when>
                                        <c:otherwise><c:forEach var="schoolName" items="${student.schoolNames}" varStatus="loop"><c:out value="${schoolName}"/><c:if test="${!loop.last}">, </c:if></c:forEach></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><c:out value="${student.totalXp}"/></td>
                                <td><c:out value="${student.createdAt.toLocalDate()}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <p class="panel-note mt-3" data-student-empty hidden>No student matches that search.</p>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
