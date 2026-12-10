<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Delete student | Faheem</title>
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
<main class="workspace compact-workspace">
    <section class="panel" aria-labelledby="delete-title">
        <header class="workspace-title">
            <h1 id="delete-title">Delete <c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/>?</h1>
            <p>This permanently removes the account, quiz results, learning paths and progress for <strong><c:out value="${student.username}"/></strong>.</p>
        </header>
        <form class="form-actions" method="post" action="<c:url value='/teacher/students/${student.id}/delete'/>">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}'/>">Cancel</a>
            <button class="button button-danger" type="submit">Permanently delete student</button>
        </form>
    </section>
</main>
</body>
</html>
