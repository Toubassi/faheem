<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Learning Path | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/learning-path.css'/>">
</head>
<body>
<c:set var="studentSection" value="path"/>
<%-- was layout/student-header.jspf --%>
<%@ include file="student-classroom-nav.jspf" %>
<header class="site-header student-header">
    <div class="site-bar">
        <a class="brand" href="<c:url value='/student/dashboard'/>" aria-label="Faheem dashboard">
            <%-- was layout/brand.jspf --%>
            <img class="brand-mark" src="<c:url value='/images/faheem-mark.svg'/>" width="32" height="32" alt="">
            <span class="brand-wordmark">
                <span class="brand-arabic" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
                <span class="brand-latin">Faheem</span>
            </span>
        </a>
        <nav class="student-nav" aria-label="Student navigation">
            <a href="<c:url value='/student/dashboard'/>"<c:if test="${studentSection eq 'dashboard'}"> aria-current="page"</c:if>>Dashboard</a>
            <a href="<c:url value='/student/subjects'/>">Subjects</a>
            <a href="<c:url value='/student/learning-path'/>"<c:if test="${studentSection eq 'path'}"> aria-current="page"</c:if>>Learning Path</a>
            <a href="<c:url value='/student/dashboard'/>#progress">My Progress</a>
        </nav>
        <div class="student-account">
            <span class="xp-badge"><fmt:formatNumber value="${totalXp}"/> XP</span>
            <span class="level-badge">Level <c:out value="${level}"/></span>
            <details class="account-menu">
                <summary><span class="account-name"><c:out value="${firstName}"/></span><span aria-hidden="true">&#x2304;</span></summary>
                <form method="post" action="<c:url value='/logout'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <button class="button button-outline" type="submit">Sign out</button>
                </form>
            </details>
        </div>
    </div>
</header>
<main class="workspace learning-workspace">
    <header class="learning-heading">
        <div>
            <h1>Your learning path</h1>
            <p><c:choose>
                <c:when test="${not empty path.aiSummary}"><c:out value="${path.aiSummary}"/></c:when>
                <c:otherwise>Choose a subject to see what to study next.</c:otherwise>
            </c:choose></p>
        </div>
        <c:if test="${not empty steps}">
            <span class="path-progress"><c:out value="${completedSteps}"/> of <c:out value="${steps.size()}"/> completed</span>
        </c:if>
    </header>
    <c:if test="${not empty status}"><div class="notice" role="status"><c:out value="${status}"/></div></c:if>
    <c:if test="${not empty subjects}">
        <nav class="path-subjects" aria-label="Learning path subjects">
            <c:forEach var="subject" items="${subjects}">
                <c:url value="/student/learning-path" var="subjectPath"><c:param name="subjectId" value="${subject.id}"/></c:url>
                <a class="button button-outline" href="<c:out value='${subjectPath}'/>"<c:if test="${selectedSubject.id eq subject.id}"> aria-current="page"</c:if>><c:out value="${subject.name}"/></a>
            </c:forEach>
        </nav>
    </c:if>
    <c:choose>
        <c:when test="${empty selectedSubject}">
            <div class="panel empty-state">
                <h2>No subjects assigned yet</h2>
                <p>Your learning path will be available when your teacher assigns you a subject.</p>
            </div>
        </c:when>
        <c:when test="${canCreate}">
            <div class="panel empty-state">
                <h2>Start your <c:out value="${selectedSubject.name}"/> learning path</h2>
                <p>Get an ordered list of topics to review based on the subject and your progress so far.</p>
                <form method="post" action="<c:url value='/student/learning-path/${selectedSubject.id}'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <button class="button" type="submit">Create learning path</button>
                </form>
            </div>
        </c:when>
        <c:when test="${empty steps}">
            <div class="panel empty-state"><h2>No topics available yet</h2><p>Your teacher can add topics to this subject.</p></div>
        </c:when>
        <c:otherwise>
            <ol class="learning-steps">
                <c:forEach var="step" items="${steps}" varStatus="order">
                    <c:set var="isNext" value="${not empty nextStep and step.id eq nextStep.id}"/>
                    <li class="learning-step${step.completed ? ' step-completed' : (isNext ? ' step-next' : '')}">
                        <span class="step-number" aria-hidden="true"><c:choose><c:when test="${step.completed}">✓</c:when><c:otherwise><c:out value="${order.count}"/></c:otherwise></c:choose></span>
                        <section class="panel step-card">
                            <div class="step-heading">
                                <h2><c:out value="${step.topic.name}"/></h2>
                                <span class="level-badge step-difficulty"><c:out value="${step.difficulty}"/></span>
                                <c:if test="${isNext}"><span class="level-badge">Up next</span></c:if>
                                <c:if test="${step.completed}"><span class="score-badge score-strong">Completed</span></c:if>
                            </div>
                            <c:if test="${not step.completed}">
                                <c:if test="${not empty step.recommendation}"><p><c:out value="${step.recommendation}"/></p></c:if>
                                <c:if test="${not empty step.topic.description}"><p><c:out value="${step.topic.description}"/></p></c:if>
                            </c:if>
                            <form class="form-actions" method="post" action="<c:url value='/student/learning-path/${selectedSubject.id}/steps/${step.id}'/>">
                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                <input type="hidden" name="completed" value="${not step.completed}">
                                <a class="button button-outline" href="<c:url value='/student/practice/topic/${step.topic.id}'/>">Practice</a>
                                <c:choose>
                                    <c:when test="${step.completed}"><button class="button button-outline" type="submit">Mark incomplete</button></c:when>
                                    <c:otherwise>
                                        <a class="button button-outline" href="<c:url value='/student/dashboard'/>#subject-${selectedSubject.id}">View subject topics</a>
                                        <button class="button${isNext ? '' : ' button-outline'}" type="submit">Mark complete</button>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </section>
                    </li>
                </c:forEach>
            </ol>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
