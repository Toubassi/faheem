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
    <section class="panel">
        <c:choose>
            <c:when test="${empty topic}">
                <h2>Choose a topic</h2>
                <ul class="classroom-list"><c:forEach var="item" items="${topics}"><li>
                    <a href="<c:url value='/student/practice/topic/${item.id}'/>"><c:out value="${item.name}"/></a>
                </li></c:forEach></ul>
                <c:if test="${empty topics}"><p class="panel-note">This subject has no topics yet.</p></c:if>
            </c:when>
            <c:when test="${empty practice}">
                <h2>No question available</h2>
                <p><c:out value="${empty message ? 'Open Trivia DB may not cover this topic or may be temporarily unavailable.' : message}"/></p>
                <a class="button button-outline" href="<c:url value='/student/practice/topic/${topic.id}'/>">Try another question</a>
            </c:when>
            <c:otherwise>
                <c:if test="${not empty practice.category()}">
                    <p class="panel-note">Category practice from <a href="https://opentdb.com/">Open Trivia DB</a> &middot;
                        <c:out value="${practice.category()}"/> &middot; <a href="https://creativecommons.org/licenses/by-sa/4.0/">CC BY-SA 4.0</a></p>
                </c:if>
                <h2 class="practice-question"><c:out value="${practice.text()}"/></h2>
                <c:choose>
                    <c:when test="${answered}">
                        <div class="notice ${correct ? '' : 'notice-error'}" role="status">
                            <strong><c:out value="${correct ? 'Correct!' : 'Keep practicing.'}"/></strong>
                            Correct answer: <c:out value="${practice.choices()[practice.correctIndex()]}"/>
                            <c:if test="${xpEarned gt 0}"> &middot; +<c:out value="${xpEarned}"/> XP</c:if>
                        </div>
                        <c:if test="${not empty practice.explanation()}"><p><c:out value="${practice.explanation()}"/></p></c:if>
                        <a class="button" href="<c:url value='/student/practice/topic/${topic.id}'/>">Next question</a>
                    </c:when>
                    <c:otherwise>
                        <form class="stack-form" method="post" action="<c:url value='/student/practice/topic/${topic.id}'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <input type="hidden" name="token" value="${practiceToken}">
                            <fieldset class="assignment-list">
                                <legend>Choose an answer</legend>
                                <c:forEach var="choice" items="${practice.choices()}" varStatus="option">
                                    <label><input type="radio" name="choice" value="${option.index}" required><span><c:out value="${choice}"/></span></label>
                                </c:forEach>
                            </fieldset>
                            <button class="button" type="submit">Check answer</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
