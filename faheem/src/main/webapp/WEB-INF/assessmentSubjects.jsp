<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Assessments | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <h1>Choose an assessment</h1>
        <p>Take a published test for one of your assigned subjects.</p>
    </header>
    <%-- Explain when a subject lacks the distinct published questions required for a retry. --%>
    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${empty subjects}"><section class="panel empty-state"><h2>No subjects assigned yet</h2></section></c:if>
    <div class="classroom-cards">
        <c:forEach var="subject" items="${subjects}">
            <section id="subject-${subject.id}" class="panel">
                <h2><c:out value="${subject.name}"/></h2>
                <p class="panel-note"><c:out value="${subject.description}"/></p>
                <c:set var="tests" value="${publishedTests[subject.id]}"/>
                <c:set var="hasLegacy" value="${legacySubjects.contains(subject.id)}"/>
                <c:if test="${empty tests and not hasLegacy}"><p class="panel-note">No published assessments yet.</p></c:if>
                <ul class="classroom-list">
                    <c:forEach var="test" items="${tests}">
                        <li><a class="button button-outline" href="<c:url value='/student/assessment/test/${test.id}'/>"><c:out value="${test.title}"/></a></li>
                    </c:forEach>
                    <c:if test="${hasLegacy}">
                        <li><a class="button button-outline" href="<c:url value='/student/assessment/start/${subject.id}'/>">Start subject assessment</a></li>
                    </c:if>
                </ul>
            </section>
        </c:forEach>
    </div>
</main>
</body>
</html>
