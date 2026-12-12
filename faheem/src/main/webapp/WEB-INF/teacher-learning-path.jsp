<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Assign learning path | Faheem</title>
    <link rel="stylesheet" href="<c:url value='/css/themes.css'/>">
    <script src="<c:url value='/js/theme-boot.js'/>"></script>
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <%-- The top menu's styles (.student-nav, .dashboard-header) live in
         student-dashboard.css. Without it the menu showed as plain
         underlined links. Every other teacher page already loads it. --%>
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
</head>
<body>
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <header class="workspace-title">
        <a href="<c:url value='/teacher/dashboard'/>#my-students">Back to my students</a>
        <h1>Learning path for <c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></h1>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <section class="panel">
        <c:choose>
            <c:when test="${empty subjects}"><p>Assign one of your subjects to this student first.</p></c:when>
            <c:otherwise>
                <form class="stack-form" method="get" action="<c:url value='/teacher/students/${student.id}/learning-path'/>">
                    <div class="field"><label for="path-subject">Subject</label><select id="path-subject" name="subjectId">
                        <c:forEach var="item" items="${subjects}">
                            <option value="${item.id}" ${item.id eq subject.id ? 'selected' : ''}><c:out value="${item.name}"/></option>
                        </c:forEach>
                    </select></div>
                    <div class="actions"><button class="button button-outline" type="submit">Choose subject</button></div>
                </form>
                <h2 class="teacher-path-topics">Topics in <c:out value="${subject.name}"/></h2>
                <c:choose>
                    <c:when test="${empty topics}"><p>Add topics to this subject first.</p></c:when>
                    <c:otherwise>
                        <p>Number the topics in the order the student should study them. Leave a topic blank to skip it.</p>
                        <form class="stack-form" method="post" action="<c:url value='/teacher/students/${student.id}/learning-path'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <input type="hidden" name="subjectId" value="${subject.id}">
                            <c:forEach var="topic" items="${topics}">
                                <div class="field"><label for="step-${topic.id}"><c:out value="${topic.name}"/></label>
                                    <input id="step-${topic.id}" name="step_${topic.id}" type="number" min="1"
                                           max="${topics.size()}" value="<c:out value='${order[topic.id]}'/>">
                                </div>
                            </c:forEach>
                            <div class="actions"><button class="button" type="submit">Save learning path</button></div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
