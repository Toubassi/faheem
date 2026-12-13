<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Student | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <a href="<c:url value='/admin/students'/>">&larr; All students</a>
        <h1><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></h1>
        <p>Username <strong><c:out value="${student.username}"/></strong> &middot; <c:out value="${student.totalXp}"/> XP</p>
    </header>

    <c:if test="${not empty errors}">
        <div class="notice notice-error" role="alert">
            <ul><c:forEach var="error" items="${errors}"><li><c:out value="${error}"/></li></c:forEach></ul>
        </div>
    </c:if>

    <div class="grid gap-5 lg:grid-cols-2">
        <section class="panel" aria-labelledby="edit-title">
            <h2 id="edit-title">Edit account</h2>
            <form method="post" action="<c:url value='/admin/students/${student.id}'/>" class="stack-form">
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
                </div>
                <div class="field">
                    <label for="password">New password (optional)</label>
                    <input id="password" name="password" type="password" minlength="8" maxlength="72" autocomplete="new-password">
                    <p class="panel-note">Leave blank to keep the current password.</p>
                </div>
                <div class="actions"><button class="button" type="submit">Save changes</button></div>
            </form>
        </section>

        <div class="grid content-start gap-5">
            <section class="panel" id="teachers" aria-labelledby="teachers-title">
                <h2 id="teachers-title">Teachers</h2>
                <p class="panel-note">Tick the teachers this student has. To move them, untick one and tick another. Untick all to leave them with no teacher (and no school).</p>
                <form method="post" action="<c:url value='/admin/students/${student.id}/teachers'/>" class="stack-form mt-3">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <fieldset class="assignment-list">
                        <legend class="sr-only">Teachers</legend>
                        <c:forEach var="teacher" items="${allTeachers}">
                            <label><input type="checkbox" name="teacherIds" value="${teacher.id}"<c:if test="${linkedTeacherIds.contains(teacher.id)}"> checked</c:if>>
                                <span><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/>
                                    <span class="panel-note"><c:out value="${empty teacher.school ? 'No school' : teacher.school.name}"/></span></span>
                            </label>
                        </c:forEach>
                    </fieldset>
                    <div class="actions"><button class="button" type="submit">Save teachers</button></div>
                </form>
            </section>
            <section class="panel" aria-labelledby="delete-title">
                <h2 id="delete-title">Delete account</h2>
                <p class="panel-note">Removes the account and all of its learning history.</p>
                <form class="actions" method="post" action="<c:url value='/admin/students/${student.id}/delete'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <button type="submit" class="button button-danger-outline" data-confirm="Delete this student and all of their learning history?">Delete student</button>
                </form>
            </section>
        </div>
    </div>
</main>
</body>
</html>
