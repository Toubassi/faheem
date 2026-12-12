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
<main class="workspace teacher-dashboard">
    <header class="teacher-dashboard-heading">
        <h1>Welcome<c:if test="${not empty teacherDisplayName}">, <c:out value="${teacherDisplayName}"/></c:if>.</h1>
        <div class="actions">
            <a class="button" href="<c:url value='/teacher/assessments'/>">Create assessment</a>
            <a class="button button-outline" href="<c:url value='/teacher/students'/>#add-student">Add student</a>
            <a class="button button-outline" href="<c:url value='/teacher/subjects'/>#create-subject">Add subject</a>
            <a class="button button-outline" href="<c:url value='/teacher/dashboard'/>?leastFirst=true#my-students">See student ranks</a>
        </div>
    </header>

    <section class="panel top-roster-student" aria-labelledby="top-student-heading">
        <h2 id="top-student-heading">Top-performing student</h2>
        <c:choose>
            <c:when test="${empty topStudent}">
                <p class="panel-note">No student activity or points recorded yet.</p>
            </c:when>
            <c:otherwise>
                <div class="top-roster-result">
                    <div>
                        <strong><c:out value="${topStudent.firstName}"/> <c:out value="${topStudent.lastName}"/></strong>
                        <p class="panel-note"><c:out value="${topStudent.activityCount}"/> completed practice and assessment activities</p>
                    </div>
                    <span class="xp-badge"><c:out value="${topStudent.totalXp}"/> XP</span>
                    <div class="actions">
                        <a class="button button-outline" href="<c:url value='/teacher/students/${topStudent.id}/dashboard'/>" aria-label="View progress for top student">View progress</a>
                    </div>
                </div>
                <p class="panel-note">Ranked by total XP, then completed activities.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="panel" aria-labelledby="drafts-heading">
        <header class="section-heading"><h2 id="drafts-heading">Assessment drafts to review</h2></header>
        <c:choose>
            <c:when test="${empty drafts}">
                <p class="panel-note">No drafts to review.</p>
            </c:when>
            <c:otherwise>
                <ul class="classroom-list dashboard-drafts">
                    <c:forEach var="draft" items="${drafts}">
                        <li>
                            <div>
                                <strong><c:out value="${draft.title}"/></strong>
                                <p class="panel-note"><c:out value="${draft.subject.name}"/></p>
                            </div>
                            <div class="actions">
                                <a class="button button-outline" href="<c:url value='/teacher/assessments/${draft.id}'/>" aria-label="Review draft: <c:out value='${draft.title}'/>">Review draft</a>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="panel" id="my-students" aria-labelledby="roster-heading">
        <header class="section-heading">
            <h2 id="roster-heading">My students</h2>
            <a href="<c:url value='/teacher/students'/>">Manage students</a>
        </header>
        <%@ include file="classroom-messages.jspf" %>
        <form class="dashboard-roster-search" method="get" action="<c:url value='/teacher/dashboard'/>#my-students">
            <div class="field">
                <label for="roster-search">Name or username</label>
                <input type="search" id="roster-search" name="search" value="<c:out value='${search}'/>">
            </div>
            <div class="field">
                <label for="roster-subject">Subject</label>
                <select id="roster-subject" name="subjectId">
                    <option value="">All subjects</option>
                    <c:forEach var="subject" items="${subjects}">
                        <option value="${subject.id}" ${selectedSubject eq subject.id ? 'selected' : ''}><c:out value="${subject.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="field">
                <label for="roster-order">Order</label>
                <select id="roster-order" name="leastFirst">
                    <option value="false">Name</option>
                    <option value="true" ${leastFirst ? 'selected' : ''}>Lowest XP first</option>
                </select>
            </div>
            <button class="button" type="submit">Apply</button>
            <c:if test="${not empty search or not empty selectedSubject or not leastFirst}">
                <a href="<c:url value='/teacher/dashboard'/>#my-students">Clear filters</a>
            </c:if>
        </form>
        <c:if test="${leastFirst and not empty roster}"><p class="panel-note">Rank 1 is the lowest XP among the students shown. Completed activities break ties.</p></c:if>

        <c:choose>
            <c:when test="${empty roster}">
                <p class="panel-note"><c:choose><c:when test="${not empty search or not empty selectedSubject}">No students match these filters.</c:when><c:otherwise>No students on your roster yet.</c:otherwise></c:choose></p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="student-table" aria-labelledby="roster-heading">
                        <thead><tr><c:if test="${leastFirst}"><th scope="col">Rank</th></c:if><th scope="col">Student</th><c:if test="${leastFirst}"><th scope="col">XP and activity</th></c:if><th scope="col">Latest assessment</th><th scope="col">Actions</th></tr></thead>
                        <tbody>
                            <c:forEach var="student" items="${roster}" varStatus="rank">
                                <tr>
                                    <c:if test="${leastFirst}"><td><c:out value="${rank.count}"/></td></c:if>
                                    <td>
                                        <strong><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></strong>
                                        <div class="panel-note"><c:out value="${student.username}"/></div>
                                    </td>
                                    <c:if test="${leastFirst}"><td><c:out value="${student.totalXp}"/> XP
                                        <div class="panel-note"><c:out value="${student.activityCount}"/> completed activities</div>
                                    </td></c:if>
                                    <td>
                                        <c:choose>
                                            <c:when test="${empty student.completedAt}"><span class="panel-note">No assessment yet</span></c:when>
                                            <c:otherwise>
                                                <strong><c:out value="${student.score}"/>%</strong>
                                                <div class="panel-note"><c:out value="${student.subjectName}"/> &middot; <time datetime="${student.completedAt.toLocalDate()}"><c:out value="${student.completedAt.toLocalDate()}"/></time></div>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="actions">
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/dashboard'/>" aria-label="View progress for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">View progress</a>
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/learning-path'/>">Learning path</a>
                                            <%@ include file="teacher-roster-actions.jspf" %>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
