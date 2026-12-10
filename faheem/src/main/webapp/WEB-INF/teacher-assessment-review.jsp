<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Review assessment | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <header class="workspace-title">
        <a href="<c:url value='/teacher/assessments/subject/${assessment.subject.id}'/>">Back to assessments</a>
        <h1><c:out value="${assessment.title}"/></h1>
        <p><c:out value="${assessment.published ? 'Published' : 'AI draft'}"/></p>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${not empty assessment.curriculumSummary}">
        <section class="panel"><h2>Curriculum analysis</h2><p><c:out value="${assessment.curriculumSummary}"/></p></section>
    </c:if>
    <ol class="review-questions">
        <c:forEach var="item" items="${assessment.questions}">
            <li class="panel">
                <h2><c:out value="${item.questionText}"/></h2>
                <ol type="A"><li><c:out value="${item.optionA}"/></li><li><c:out value="${item.optionB}"/></li>
                    <li><c:out value="${item.optionC}"/></li><li><c:out value="${item.optionD}"/></li></ol>
                <p><strong>Correct answer: <c:out value="${item.correctAnswer}"/></strong></p>
                <p class="panel-note"><c:out value="${item.explanation}"/></p>
            </li>
        </c:forEach>
    </ol>
    <c:if test="${not assessment.published}">
        <form method="post" action="<c:url value='/teacher/assessments/${assessment.id}/publish'/>">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <button class="button" type="submit">Publish assessment</button>
        </form>
    </c:if>
</main>
</body>
</html>
