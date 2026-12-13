<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Delete teacher | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%@ include file="admin-nav.jspf" %>
<main class="workspace compact-workspace">
    <section class="panel" aria-labelledby="delete-title">
        <header class="workspace-title">
            <h1 id="delete-title">Delete <c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/>?</h1>
            <p>Account: <strong><c:out value="${teacher.email}"/></strong></p>
        </header>
        <c:choose>
            <c:when test="${subjectCount > 0}">
                <div class="notice notice-error" role="alert">
                    This teacher still owns <c:out value="${subjectCount}"/> subject<c:if test="${subjectCount != 1}">s</c:if>.
                    Deleting them now would also delete those subjects, their topics and questions, so it is blocked.
                    Disable the account instead, or the teacher deletes those subjects first.
                </div>
                <div class="actions"><a class="button button-outline" href="<c:url value='/admin/teachers'/>">Back to teachers</a></div>
            </c:when>
            <c:otherwise>
                <p>The account is removed for good. Their students are kept (only the link to this teacher goes), and any questions they wrote are kept without an author.</p>
                <form class="actions" method="post" action="<c:url value='/admin/teachers/${teacher.id}/delete'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <a class="button button-outline" href="<c:url value='/admin/teachers'/>">Cancel</a>
                    <button class="button button-danger" type="submit" data-confirm="Delete this teacher for good?">Permanently delete teacher</button>
                </form>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
