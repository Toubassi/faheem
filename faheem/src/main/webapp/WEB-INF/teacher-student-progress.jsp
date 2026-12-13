<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Student progress | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
    <link rel="stylesheet" href="<c:url value='/css/student-readability.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-game.css'/>">
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%-- The teacher's read-only View progress page for one student
     (/teacher/students/{id}/dashboard). It keeps the full stats layout;
     the student's own dashboard is student-dashboard.jsp. --%>
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>

<main class="workspace student-workspace">
    <section class="panel student-overview" aria-labelledby="welcome-title">
        <div class="welcome-copy">
            <h1 id="welcome-title"><c:out value="${firstName}"/>'s dashboard</h1>
            <p>Read-only teacher view.</p>
            <div class="actions preview-links">
                <a class="button button-outline" href="<c:url value='/teacher/students/${previewStudentId}'/>">Student details</a>
                <a class="button button-outline" href="<c:url value='/teacher/students/${previewStudentId}/learning-path'/>">Learning path</a>
            </div>
            <div class="xp-progress">
                <div class="metric-row">
                    <label for="level-progress">Progress to level <c:out value="${level + 1}"/></label>
                    <span id="xp-this-level"><c:out value="${xpThisLevel}"/> / 100 XP</span>
                </div>
                <progress id="level-progress" value="${xpThisLevel}" max="100"></progress>
            </div>
            <div class="xp-progress">
                <div class="metric-row">
                    <label for="curriculum-progress">Curriculum progress</label>
                    <span><c:out value="${curriculumProgress}"/>% &middot; <c:out value="${measuredTopicCount}"/>/<c:out value="${curriculumTopicCount}"/> topics</span>
                </div>
                <progress id="curriculum-progress" value="${curriculumProgress}" max="100"></progress>
            </div>
        </div>
        <div class="mastery-summary">
            <div class="mastery-ring" style="--mastery: ${empty mastery ? 0 : mastery}%" aria-hidden="true">
                <div>
                    <strong><c:choose><c:when test="${empty mastery}">—</c:when><c:otherwise><c:out value="${mastery}"/>%</c:otherwise></c:choose></strong>
                    <span>mastery</span>
                </div>
            </div>
            <div>
                <h2>Overall mastery</h2>
                <c:choose>
                    <c:when test="${empty mastery}"><p>No topics measured yet</p></c:when>
                    <c:otherwise><p><c:out value="${mastery}"/>% across <c:out value="${measuredTopicCount}"/> measured <c:choose><c:when test="${measuredTopicCount eq 1}">topic</c:when><c:otherwise>topics</c:otherwise></c:choose></p></c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>

    <%-- Badges are worked out from data the app already keeps
         (StudentRewardsService); nothing new is stored. --%>
    <section class="panel badges-panel" aria-labelledby="badges-title">
        <header class="section-heading">
            <h2 id="badges-title">Badges</h2>
            <span class="count"><c:out value="${earnedBadgeCount}"/> earned</span>
        </header>
        <c:choose>
            <c:when test="${earnedBadgeCount eq 0}">
                <p class="card-placeholder">No badges earned yet.</p>
            </c:when>
            <c:otherwise>
                <ul class="badge-row">
                    <c:forEach var="badge" items="${badges}">
                        <c:if test="${badge.earned()}">
                        <li class="earned-badge">
                            <span class="badge-icon" aria-hidden="true"><c:out value="${badge.icon()}"/></span>
                            <span>
                                <strong><c:out value="${badge.name()}"/></strong>
                                <span class="badge-note"><c:out value="${badge.description()}"/></span>
                            </span>
                        </li>
                        </c:if>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <%-- Students see these panels on their own My Progress page
         (student-progress.jsp); the teacher's View progress page keeps
         them here, under the overview. --%>
    <section id="subjects" aria-labelledby="subjects-title">
        <header class="section-heading subjects-heading">
            <h2 id="subjects-title">Your subjects</h2>
            <span class="count"><c:out value="${subjects.size()}"/> assigned</span>
        </header>
        <c:choose>
            <c:when test="${empty subjects}">
                <div class="panel empty-state">
                    <span class="subject-mark" aria-hidden="true"></span>
                    <h3>No subjects assigned yet</h3>
                    <p>Your subjects will appear here once a teacher assigns them.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="subject-grid">
                    <c:forEach var="subject" items="${subjects}">
                        <c:set var="topics" value="${subjectTopics[subject.id]}"/>
                        <details id="subject-${subject.id}" class="panel subject-card">
                            <summary>
                                <span class="subject-mark" aria-hidden="true"></span>
                                <span class="subject-name"><c:out value="${subject.name}"/></span>
                                <span class="subject-chevron" aria-hidden="true">⌄</span>
                                <c:if test="${not empty subject.description}"><span class="subject-description"><c:out value="${subject.description}"/></span></c:if>
                                <span class="subject-count"><c:out value="${empty topics ? 0 : topics.size()}"/> <c:choose><c:when test="${not empty topics and topics.size() eq 1}">topic</c:when><c:otherwise>topics</c:otherwise></c:choose></span>
                                <c:if test="${not empty topics}"><span class="subject-count"><c:out value="${subjectCoverage[subject.id]}"/>% explored</span></c:if>
                            </summary>
                            <c:choose>
                                <c:when test="${empty topics}"><p class="card-placeholder">No topics have been added to this subject yet.</p></c:when>
                                <c:otherwise>
                                    <ul class="data-list">
                                        <c:forEach var="topic" items="${topics}">
                                            <li class="subject-topic">
                                                <strong><c:out value="${topic.name}"/></strong>
                                                <c:if test="${not empty topic.description}"><p><c:out value="${topic.description}"/></p></c:if>
                                            </li>
                                        </c:forEach>
                                    </ul>
                                </c:otherwise>
                            </c:choose>
                        </details>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    <%@ include file="student-progress-panels.jspf" %>
</main>
<script src="<c:url value='/js/student-dashboard.js'/>" defer></script>
</body>
</html>
