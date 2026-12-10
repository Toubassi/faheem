<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Teacher dashboard | Faheem</title>
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="dashboard"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title"><h1>Teacher workspace</h1><p><c:out value="${name}"/></p></header>
    <div class="classroom-cards">
        <section class="panel"><h2>Students</h2><p class="panel-note">Manage student accounts and assignments.</p><p><a href="<c:url value='/teacher/students'/>">Open students</a></p></section>
        <section class="panel"><h2>Subjects</h2><p class="panel-note">Add topics and upload curriculum books.</p><p><a href="<c:url value='/teacher/subjects'/>">Open subjects</a></p></section>
        <section class="panel"><h2>Assessments</h2><p class="panel-note">Write tests or review AI-generated drafts.</p><p><a href="<c:url value='/teacher/assessments'/>">Open assessments</a></p></section>
    </div>
</main>
</body>
</html>
