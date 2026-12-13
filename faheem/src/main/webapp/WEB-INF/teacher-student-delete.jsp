<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Delete student | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <section class="panel" aria-labelledby="delete-title">
        <header class="workspace-title">
            <h1 id="delete-title">Delete <c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/>?</h1>
            <p>This permanently removes the account, quiz results, learning paths and progress for <strong><c:out value="${student.username}"/></strong>.</p>
        </header>
        <form class="actions" method="post" action="<c:url value='/teacher/students/${student.id}/delete'/>">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}'/>">Cancel</a>
            <button class="button button-danger" type="submit" data-confirm="Delete this student for good?">Permanently delete student</button>
        </form>
    </section>
</main>
</body>
</html>
