<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Teacher dashboard | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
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

    <%@ include file="classroom-messages.jspf" %>
    <div class="grid gap-4 lg:grid-cols-3">
        <%-- The reward for the top of the students' Leaderboards. --%>
        <section class="panel scroll-mt-24" id="rewards" aria-labelledby="rewards-heading">
            <h2 id="rewards-heading">Leaderboard reward</h2>
            <p class="panel-note mt-1">Motivate your class: the student with the most XP this week or month wins it.</p>
            <c:if test="${not empty teacher.rewardName}">
                <p class="mt-3 flex items-center gap-3 rounded-lg bg-brand-tint px-3 py-2 font-semibold text-brand"><span class="text-2xl" aria-hidden="true"><c:out value="${teacher.rewardEmoji}"/></span> <c:out value="${teacher.rewardName}"/> &middot; <c:out value="${teacher.rewardPeriod eq 'MONTHLY' ? 'monthly' : 'weekly'}"/></p>
            </c:if>
            <c:if test="${not empty rewardError}"><p class="notice notice-error" role="alert"><c:out value="${rewardError}"/></p></c:if>
            <form class="mt-3 grid gap-3" method="post" action="<c:url value='/teacher/rewards'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <div class="grid grid-cols-2 gap-3">
                    <div class="field"><label for="reward-period">How often</label>
                        <select id="reward-period" name="period">
                            <option value="WEEKLY">Weekly</option>
                            <option value="MONTHLY" ${teacher.rewardPeriod eq 'MONTHLY' ? 'selected' : ''}>Monthly</option>
                        </select></div>
                    <div class="field"><label for="reward-emoji">Emoji</label>
                        <select id="reward-emoji" name="emoji">
                            <c:forEach var="emoji" items="${['🍪','🍭','🍦','⭐','🏆','🎨','⚽','🎮','📚','🎁']}">
                                <option value="${emoji}" ${teacher.rewardEmoji eq emoji ? 'selected' : ''}>${emoji}</option>
                            </c:forEach>
                        </select></div>
                </div>
                <div class="field"><label for="reward-name">Reward</label>
                    <input id="reward-name" name="name" maxlength="60" required placeholder="A cookie" value="<c:out value='${teacher.rewardName}'/>"></div>
                <div class="actions"><button class="button" type="submit">Save reward</button></div>
            </form>
        </section>

        <%-- Classroom items students bought with gold. --%>
        <section class="panel scroll-mt-24" id="requests" aria-labelledby="requests-heading">
            <header class="section-heading"><h2 id="requests-heading">Shop requests</h2><span class="count"><c:out value="${requests.size()}"/></span></header>
            <c:choose>
                <c:when test="${empty requests}"><p class="panel-note mt-2">Nothing to hand out. Students buy items with the gold they earn.</p></c:when>
                <c:otherwise>
                    <ul class="mt-3 grid gap-2">
                        <c:forEach var="request" items="${requests}">
                            <li class="flex items-center gap-3 rounded-lg border border-line px-3 py-2">
                                <span class="text-2xl" aria-hidden="true"><c:out value="${request.shopItem.emoji}"/></span>
                                <span class="min-w-0 flex-1"><strong class="block"><c:out value="${request.shopItem.title}"/></strong>
                                    <span class="text-sm text-muted"><c:out value="${request.student.firstName}"/> <c:out value="${request.student.lastName}"/></span></span>
                                <form method="post" action="<c:url value='/teacher/purchases/${request.id}/done'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <button class="button button-outline" type="submit">Done</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <%-- Practice questions students think are wrong. --%>
        <section class="panel scroll-mt-24" id="reports" aria-labelledby="reports-heading">
            <header class="section-heading"><h2 id="reports-heading">Questions to check</h2><span class="count"><c:out value="${reports.size()}"/></span></header>
            <c:choose>
                <c:when test="${empty reports}"><p class="panel-note mt-2">No reported questions. Students can flag a question at the end of a practice set.</p></c:when>
                <c:otherwise>
                    <ul class="mt-3 grid gap-2">
                        <c:forEach var="report" items="${reports}">
                            <li class="rounded-lg border border-line px-3 py-2">
                                <p class="font-semibold"><c:out value="${report.questionText}"/></p>
                                <p class="mt-1 text-sm text-muted"><c:out value="${report.topic.name}"/> &middot; <c:out value="${report.student.firstName}"/> answered <strong class="text-ink"><c:out value="${report.studentAnswer}"/></strong>; marked right: <strong class="text-ink"><c:out value="${report.correctAnswer}"/></strong></p>
                                <form class="mt-2" method="post" action="<c:url value='/teacher/reports/${report.id}/resolve'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <button class="button button-outline" type="submit">Mark checked</button>
                                </form>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <%-- Every student assessment waits here until the teacher decides.
         Passed completes the learning path steps whose topic scored 80%+. --%>
    <section class="panel scroll-mt-24" id="reviews" aria-labelledby="reviews-heading">
        <header class="section-heading"><h2 id="reviews-heading">Assessments to review</h2><span class="count"><c:out value="${reviews.size()}"/></span></header>
        <c:choose>
            <c:when test="${empty reviews}"><p class="panel-note mt-2">No assessments waiting. Students' results appear here after they submit.</p></c:when>
            <c:otherwise>
                <ul class="mt-3 grid gap-2">
                    <c:forEach var="row" items="${reviews}">
                        <c:set var="attempt" value="${row.attempt()}"/>
                        <li class="flex flex-wrap items-center justify-between gap-3 rounded-lg border border-line px-3 py-2">
                            <div>
                                <p class="font-semibold"><c:out value="${attempt.student.firstName}"/> <c:out value="${attempt.student.lastName}"/> &middot; <c:out value="${attempt.subject.name}"/></p>
                                <p class="mt-1 text-sm text-muted"><strong class="text-ink"><c:out value="${attempt.score}"/>%</strong> (<c:out value="${attempt.correctAnswers}"/> of <c:out value="${attempt.totalQuestions}"/>) &middot; <c:out value="${attempt.completedAt.toLocalDate()}"/></p>
                                <p class="mt-1 text-sm text-muted"><c:choose>
                                    <c:when test="${empty row.strongTopics()}">No topic reached <c:out value="${passMark}"/>%, so passing completes no learning path step.</c:when>
                                    <c:otherwise>Passing completes the learning path step for: <strong class="text-ink"><c:forEach var="name" items="${row.strongTopics()}" varStatus="loop"><c:out value="${name}"/><c:if test="${not loop.last}">, </c:if></c:forEach></strong> (<c:out value="${passMark}"/>%+).</c:otherwise>
                                </c:choose></p>
                            </div>
                            <div class="actions">
                                <form method="post" action="<c:url value='/teacher/attempts/${attempt.id}/review'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <input type="hidden" name="passed" value="true">
                                    <button class="button" type="submit">Passed</button>
                                </form>
                                <form method="post" action="<c:url value='/teacher/attempts/${attempt.id}/review'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <input type="hidden" name="passed" value="false">
                                    <button class="button button-outline" type="submit">Not passed</button>
                                </form>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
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
                    <table class="student-table roster-table" aria-labelledby="roster-heading">
                        <thead><tr><c:if test="${leastFirst}"><th scope="col">Rank</th></c:if><th scope="col">Student</th><c:if test="${leastFirst}"><th scope="col">XP and activity</th></c:if><th scope="col">Latest assessment</th><th scope="col">Actions</th></tr></thead>
                        <tbody>
                            <c:forEach var="student" items="${roster}" varStatus="rank">
                                <tr>
                                    <c:if test="${leastFirst}"><td><c:out value="${rank.count}"/></td></c:if>
                                    <td>
                                        <strong><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/></strong>
                                        <div class="username"><a class="user-link" href="<c:url value='/teacher/students/${student.id}'/>"><c:out value="${student.username}"/></a></div>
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
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/dashboard'/>" aria-label="View progress for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">Progress</a>
                                            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}/learning-path'/>" aria-label="Learning path for <c:out value='${student.firstName}'/> <c:out value='${student.lastName}'/>">Path</a>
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
