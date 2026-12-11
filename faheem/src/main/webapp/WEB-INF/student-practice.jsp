<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Practice | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="studentSection" value="subjects"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <header class="workspace-title">
        <a href="<c:url value='/student/learning-path'/>?subjectId=${subject.id}">Back to learning path</a>
        <h1>Practice</h1>
        <p><c:out value="${subject.name}"/><c:if test="${not empty topic}"> &middot; <c:out value="${topic.name}"/></c:if></p>
    </header>
    <p id="practice-notice" class="notice notice-error" role="alert" hidden></p>
    <div id="practice"><jsp:include page="student-practice-panel.jsp"/></div>
</main>
<script src="<c:url value='/js/student-practice.js'/>" defer></script>
</body>
</html>
