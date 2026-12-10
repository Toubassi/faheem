<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Student dashboard | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
</head>
<body>
<%@ include file="student-classroom-nav.jspf" %>
<main class="workspace student-workspace">
    <section class="panel student-overview" aria-labelledby="welcome-title">
        <div class="welcome-copy">
            <%-- Teacher previews read the same dashboard without exposing student-only actions. --%>
            <h1 id="welcome-title"><c:choose><c:when test="${teacherPreview}"><c:out value="${firstName}"/>'s dashboard</c:when><c:otherwise>Welcome back, <c:out value="${firstName}"/>.</c:otherwise></c:choose></h1>
            <p><c:out value="${teacherPreview ? 'Read-only teacher view.' : 'Your subjects and progress, all in one place.'}"/></p>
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

    <c:if test="${not teacherPreview}">
    <c:url var="challengeUrl" value="/student/dashboard/daily-challenge"/>
    <section id="daily-challenge" class="panel" aria-labelledby="challenge-title">
        <header class="section-heading">
            <h2 id="challenge-title">Daily challenge</h2>
            <span class="xp-badge" data-challenge-reward hidden></span>
        </header>
        <form action="<c:out value='${challengeUrl}'/>" method="post" hidden>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <fieldset class="challenge-answers">
                <legend></legend>
                <div data-challenge-choices></div>
                <button class="button" type="submit">Check answer</button>
            </fieldset>
        </form>
        <p class="card-placeholder" role="status">Loading today's challenge…</p>
        <noscript>Enable JavaScript to answer the daily challenge.</noscript>
    </section>
    <section class="panel continue-panel" aria-labelledby="continue-title">
        <h2 id="continue-title" class="eyebrow">Continue learning</h2>
        <c:choose>
            <c:when test="${not empty focusTopic}">
                <div class="focus-heading">
                    <h3><c:out value="${focusTopic.name}"/></h3>
                    <span class="level-badge"><c:out value="${focusTopic.subjectName}"/></span>
                </div>
                <c:if test="${not empty focusTopic.description}"><p><c:out value="${focusTopic.description}"/></p></c:if>
                <c:url value="/student/learning-path" var="focusPathUrl">
                    <c:param name="subjectId" value="${focusTopic.subjectId}"/>
                </c:url>
                <div class="form-actions">
                    <a class="button" href="<c:out value='${focusPathUrl}'/>">Open learning path</a>
                    <a class="button button-outline" href="#subject-${focusTopic.subjectId}">Review subject topics</a>
                </div>
            </c:when>
            <c:otherwise>
                <h3>Explore your subjects</h3>
                <p>See what your teacher has assigned and browse the topics in each subject.</p>
                <div class="form-actions">
                    <a class="button" href="#subjects">View subjects</a>
                    <a class="button button-outline" href="<c:url value='/student/learning-path'/>">Open learning path</a>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    </c:if>

    <div id="progress" class="student-progress-grid">
        <section class="panel" aria-labelledby="review-title">
            <header class="section-heading"><h2 id="review-title">Topics to review</h2></header>
            <c:choose>
                <c:when test="${empty topicsToReview}"><p class="card-placeholder">Topics below 75% mastery will appear here.</p></c:when>
                <c:otherwise>
                    <ul class="data-list">
                        <c:forEach var="topic" items="${topicsToReview}">
                            <li class="topic-metric">
                                <div class="metric-row">
                                    <a href="#subject-${topic.subjectId}"><c:out value="${topic.name}"/></a>
                                    <span><c:out value="${topic.mastery}"/>%</span>
                                </div>
                                <progress value="${topic.mastery}" max="100" aria-label="Mastery of <c:out value='${topic.name}'/>"></progress>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" aria-labelledby="results-title">
            <header class="section-heading"><h2 id="results-title">Recent quiz results</h2></header>
            <c:choose>
                <c:when test="${empty recentQuizzes}"><p class="card-placeholder">Your results will appear here after you complete a quiz.</p></c:when>
                <c:otherwise>
                    <ul class="data-list">
                        <c:forEach var="result" items="${recentQuizzes}">
                            <li class="quiz-result">
                                <div>
                                    <strong><c:out value="${result.subjectName}"/></strong>
                                    <time datetime="${result.completedAt.toLocalDate()}"><c:out value="${result.completedAt.toLocalDate()}"/></time>
                                </div>
                                <span class="score-badge ${result.score ge 80 ? 'score-strong' : (result.score ge 60 ? 'score-okay' : 'score-weak')}"><c:out value="${result.score}"/>%</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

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
    <section id="school-progress" class="school-progress" aria-labelledby="year-heading">
        <header class="section-heading">
            <div>
                <h2 id="year-heading">School-year progress</h2>
                <p><c:out value="${schoolChart.label()}"/> &middot; Monthly average assessment scores by subject</p>
            </div>
            <div class="form-actions">
                <c:if test="${schoolChart.year() gt 1900}">
                    <c:url var="previousYear" value="${dashboardPath}"><c:param name="schoolYear" value="${schoolChart.year() - 1}"/></c:url>
                    <a class="button button-outline" href="<c:out value='${previousYear}'/>#school-progress">Previous year</a>
                </c:if>
                <c:if test="${schoolChart.year() lt schoolChart.latest()}">
                    <c:url var="nextYear" value="${dashboardPath}"><c:param name="schoolYear" value="${schoolChart.year() + 1}"/></c:url>
                    <a class="button button-outline" href="<c:out value='${nextYear}'/>#school-progress">Next year</a>
                </c:if>
            </div>
        </header>
        <c:choose>
            <c:when test="${empty schoolChart.subjects()}"><p class="panel-note">When your teacher assigns subjects, their charts will appear here.</p></c:when>
            <c:otherwise>
                <div class="school-charts">
                    <c:forEach var="chart" items="${schoolChart.subjects()}">
                        <div class="panel" data-school-chart>
                            <h3><c:out value="${chart.subject()}"/></h3>
                            <%-- The same monthly data also serves as the chart's text alternative. --%>
                            <div class="school-chart-canvas" hidden><canvas aria-hidden="true"></canvas></div>
                            <div class="month-chart">
                                <ol>
                                    <c:forEach var="point" items="${chart.points()}">
                                        <li data-month="<c:out value='${point.month()}'/>" data-score="${point.average()}">
                                            <div class="month-bar">
                                                <c:choose>
                                                    <c:when test="${point.count() eq 0}"><span aria-label="No assessments">&ndash;</span></c:when>
                                                    <c:otherwise><strong title="${point.count()} assessment(s)"><c:out value="${point.average()}"/>%</strong><i style="--score: ${point.average()}" aria-hidden="true"></i></c:otherwise>
                                                </c:choose>
                                            </div>
                                            <span><c:out value="${point.month()}"/></span>
                                        </li>
                                    </c:forEach>
                                </ol>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.5.1/dist/chart.umd.min.js" defer></script>
<script src="<c:url value='/js/student-dashboard.js'/>" defer></script>
</body>
</html>
