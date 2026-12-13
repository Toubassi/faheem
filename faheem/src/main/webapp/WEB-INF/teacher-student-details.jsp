<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- One of the teacher's students: numbers, ONE progress chart (overall
     average first, a dropdown switches it to a subject), every assessment
     try, mastery per subject, and the account form.
     Every number is real data from TeacherStudentService.details. --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${student.firstName} ${student.lastName}"/> | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="students"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <%-- ---------- who ---------- --%>
    <section class="panel flex flex-wrap items-center gap-5">
        <span class="grid h-20 w-20 shrink-0 place-items-center rounded-full bg-brand font-fun text-4xl font-extrabold text-white shadow-[0_5px_0_var(--brand-hover)]" aria-hidden="true">
            <c:out value="${fn:toUpperCase(fn:substring(student.firstName, 0, 1))}"/>
        </span>
        <div class="min-w-0 flex-1">
            <h1 class="font-fun text-[2.2rem] font-extrabold leading-tight"><c:out value="${student.firstName} ${student.lastName}"/></h1>
            <p class="text-muted"><span class="user-link">@<c:out value="${student.username}"/></span> &middot; Level <c:out value="${student.level}"/> &middot; <c:out value="${student.totalXp}"/> XP</p>
        </div>
        <div class="flex flex-wrap gap-2">
            <a class="button" href="<c:url value='/teacher/learning-paths?studentId=${student.id}'/>#path-form">&#x1F5FA;&#xFE0F; Learning path</a>
            <a class="button button-outline" href="#account">Edit account</a>
        </div>
    </section>

    <%-- ---------- numbers ---------- --%>
    <section class="mt-5 grid grid-cols-2 gap-4 lg:grid-cols-4" aria-label="Numbers">
        <div class="panel">
            <p class="text-[14px] font-bold uppercase tracking-wide text-faint">Average score</p>
            <p class="mt-1 font-fun text-4xl font-extrabold text-brand"><c:choose><c:when test="${empty averageScore}">-</c:when><c:otherwise><c:out value="${averageScore}"/>%</c:otherwise></c:choose></p>
        </div>
        <div class="panel">
            <p class="text-[14px] font-bold uppercase tracking-wide text-faint">Assessments sent</p>
            <p class="mt-1 font-fun text-4xl font-extrabold"><c:out value="${fn:length(attempts)}"/></p>
        </div>
        <div class="panel">
            <p class="text-[14px] font-bold uppercase tracking-wide text-faint">Passed</p>
            <p class="mt-1 font-fun text-4xl font-extrabold text-good-text"><c:out value="${passedCount}"/></p>
        </div>
        <a class="panel no-underline ${waitingCount gt 0 ? '!border-xp' : ''}" href="#tries">
            <p class="text-[14px] font-bold uppercase tracking-wide text-faint">Waiting for you</p>
            <p class="mt-1 font-fun text-4xl font-extrabold text-xp-text"><c:out value="${waitingCount}"/></p>
        </a>
    </section>

    <%-- ---------- the one chart ---------- --%>
    <section class="panel mt-5" aria-labelledby="chart-title">
        <div class="flex flex-wrap items-end justify-between gap-3">
            <div>
                <h2 id="chart-title">Progress over the school year</h2>
                <p class="panel-note">Average assessment score per month, <c:out value="${chart.label()}"/>.</p>
            </div>
            <div class="flex flex-wrap items-end gap-2">
                <div class="field">
                    <label for="chart-series">Show</label>
                    <select id="chart-series" data-chart-select>
                        <c:forEach var="series" items="${chart.series()}">
                            <option value="${series.key()}"><c:out value="${series.name()}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <c:url var="prevYear" value="/teacher/students/${student.id}"><c:param name="schoolYear" value="${chart.year() - 1}"/></c:url>
                <a class="button button-outline" href="${prevYear}#chart-title" aria-label="Previous school year">&larr;</a>
                <c:if test="${chart.year() lt chart.latest()}">
                    <c:url var="nextYear" value="/teacher/students/${student.id}"><c:param name="schoolYear" value="${chart.year() + 1}"/></c:url>
                    <a class="button button-outline" href="${nextYear}#chart-title" aria-label="Next school year">&rarr;</a>
                </c:if>
            </div>
        </div>

        <div class="relative mt-4">
            <%-- OUTSIDE BASICS: an inline SVG drawn from the numbers.
                 y for a score v is 16 + (100 - v) * 1.92 (see SchoolYearProgressService). --%>
            <svg class="h-auto w-full" viewBox="0 0 640 240" role="img" aria-labelledby="chart-title">
                <c:forTokens var="mark" items="100,75,50,25,0" delims=",">
                    <c:set var="gy" value="${16 + (100 - mark) * 1.92}"/>
                    <line x1="44" x2="624" y1="${gy}" y2="${gy}" stroke="var(--line)" stroke-width="${mark eq '0' ? 2 : 1}" ${mark eq '0' ? '' : 'stroke-dasharray="4 5"'}/>
                    <text x="36" y="${gy + 4}" text-anchor="end" font-size="12" fill="var(--muted)">${mark}</text>
                </c:forTokens>
                <c:forEach var="point" items="${chart.series()[0].points()}">
                    <text x="${point.x()}" y="230" text-anchor="middle" font-size="12" fill="var(--muted)"><c:out value="${chart.months()[point.index()]}"/></text>
                </c:forEach>
                <c:forEach var="series" items="${chart.series()}" varStatus="row">
                    <%-- SVG ignores the HTML "hidden" attribute, so display:none is used. --%>
                    <g data-series="${series.key()}"${row.first ? '' : ' style="display:none"'}>
                        <c:if test="${not empty series.line()}">
                            <polyline points="${series.line()}" fill="none" stroke="var(--brand)" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
                        </c:if>
                        <c:forEach var="point" items="${series.points()}">
                            <c:if test="${not empty point.average()}">
                                <circle cx="${point.x()}" cy="${point.y()}" r="7" fill="var(--paper)" stroke="var(--brand)" stroke-width="4">
                                    <title><c:out value="${chart.months()[point.index()]}"/>: <c:out value="${point.average()}"/>% (<c:out value="${point.count()}"/> ${point.count() == 1 ? 'try' : 'tries'})</title>
                                </circle>
                                <text x="${point.x()}" y="${point.y() - 13}" text-anchor="middle" font-size="12" font-weight="700" fill="var(--ink)">${point.average()}</text>
                            </c:if>
                        </c:forEach>
                    </g>
                </c:forEach>
            </svg>
            <%-- No made-up line: an empty series says so. --%>
            <c:forEach var="series" items="${chart.series()}" varStatus="row">
                <c:if test="${series.isEmpty()}">
                    <p class="absolute inset-0 m-auto grid h-fit w-fit place-items-center rounded-2xl border-2 border-line bg-card px-5 py-3 text-center font-semibold text-muted" data-series-empty="${series.key()}"${row.first ? '' : ' hidden'}>
                        No assessment results <c:out value="${row.first ? 'this school year' : 'in '.concat(series.name())}"/> yet.
                    </p>
                </c:if>
            </c:forEach>
        </div>
        <noscript><p class="panel-note">Turn on JavaScript to switch the chart to one subject.</p></noscript>
    </section>

    <div class="mt-5 grid items-start gap-5 lg:grid-cols-[minmax(0,1.5fr)_minmax(0,1fr)]">
        <%-- ---------- every try ---------- --%>
        <section class="panel" id="tries" aria-labelledby="tries-title">
            <div class="section-heading"><h2 id="tries-title">Assessment tries</h2><span class="count">${fn:length(attempts)}</span></div>
            <c:choose>
                <c:when test="${empty attempts}">
                    <p class="panel-note mt-2">No tries in your subjects yet.</p>
                </c:when>
                <c:otherwise>
                    <ul class="mt-3 grid gap-2">
                        <c:forEach var="attempt" items="${attempts}">
                            <c:choose>
                                <c:when test="${attempt.passed}"><c:set var="badge" value="bg-good-tint text-good-text"/></c:when>
                                <c:when test="${attempt.retake}"><c:set var="badge" value="bg-warn-tint text-warn-text"/></c:when>
                                <c:otherwise><c:set var="badge" value="bg-xp-tint text-xp-text"/></c:otherwise>
                            </c:choose>
                            <li>
                                <a class="flex flex-wrap items-center gap-x-4 gap-y-1 rounded-2xl border-2 px-4 py-3 text-ink no-underline transition hover:border-brand hover:bg-brand-tint ${attempt.reviewable ? 'border-xp' : 'border-line'}" href="<c:url value='/teacher/attempts/${attempt.id}'/>">
                                    <span class="min-w-0 flex-1">
                                        <strong class="block truncate"><c:out value="${attempt.title}"/></strong>
                                        <span class="text-[14px] text-faint"><c:out value="${attempt.subject.name}"/><c:if test="${not empty attempt.attemptNumber}"> &middot; try ${attempt.attemptNumber}</c:if> &middot; <c:out value="${attempt.completedDay}"/></span>
                                    </span>
                                    <span class="font-fun text-xl font-bold">${attempt.score}%</span>
                                    <span class="rounded-full px-3 py-1 text-[14px] font-bold ${badge}"><c:out value="${attempt.reviewable ? 'Review now' : attempt.statusLabel}"/></span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>

        <%-- ---------- mastery per subject ---------- --%>
        <section class="panel" aria-labelledby="mastery-title">
            <h2 id="mastery-title">Mastery in your subjects</h2>
            <c:choose>
                <c:when test="${empty studentSubjects}">
                    <p class="panel-note mt-2">None of your subjects is assigned yet. Tick them under Edit account.</p>
                </c:when>
                <c:otherwise>
                    <ul class="mt-3 grid gap-3">
                        <c:forEach var="subject" items="${studentSubjects}">
                            <c:set var="m" value="${empty masteryBySubject[subject.id] ? 0 : masteryBySubject[subject.id]}"/>
                            <li>
                                <div class="flex justify-between font-semibold"><span><c:out value="${subject.name}"/></span><span>${m}%</span></div>
                                <div class="mt-1 h-3 overflow-hidden rounded-full bg-canvas"><div class="h-full rounded-full ${m ge 80 ? 'bg-good' : (m ge 50 ? 'bg-xp' : 'bg-warn')}" style="width: ${m}%"></div></div>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <%-- ---------- account ---------- --%>
    <section class="panel mt-5 scroll-mt-6" id="account" aria-labelledby="edit-title">
        <h2 id="edit-title">Account</h2>
        <c:if test="${not empty errors}">
            <div class="notice notice-error" role="alert">
                <ul><c:forEach var="problem" items="${errors}"><li><c:out value="${problem}"/></li></c:forEach></ul>
            </div>
        </c:if>
        <form method="post" action="<c:url value='/teacher/students/${student.id}'/>" class="stack-form">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <div class="grid gap-3 sm:grid-cols-3">
                <div class="field"><label for="firstName">First name</label><input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.firstName}'/>"></div>
                <div class="field"><label for="lastName">Last name</label><input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.lastName}'/>"></div>
                <div class="field"><label for="username">Username</label><input id="username" name="username" type="text" required minlength="3" maxlength="50" autocomplete="off" value="<c:out value='${form.username}'/>"></div>
            </div>
            <div class="field max-w-md">
                <label for="password">New password (optional)</label>
                <input id="password" name="password" type="password" minlength="8" maxlength="100" autocomplete="new-password">
                <p class="panel-note">Leave blank to keep the current password.</p>
            </div>
            <c:if test="${not empty availableSubjects}">
                <fieldset class="assignment-list">
                    <legend>Your subjects for this student</legend>
                    <c:forEach var="subject" items="${availableSubjects}">
                        <label><input type="checkbox" name="subjectIds" value="${subject.id}"<c:if test="${form.subjectIds.contains(subject.id)}"> checked</c:if>> <span><c:out value="${subject.name}"/></span></label>
                    </c:forEach>
                </fieldset>
            </c:if>
            <div><button class="button" type="submit">Save changes</button></div>
        </form>
        <div class="mt-5 flex flex-wrap gap-3 border-t-2 border-line pt-4">
            <form method="post" action="<c:url value='/teacher/students/${student.id}/roster/remove'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button class="button button-outline" type="submit" data-confirm-label="Remove" data-confirm="Take ${fn:escapeXml(student.firstName)} off your list? The account and its work stay.">Remove from my list</button>
            </form>
            <form method="post" action="<c:url value='/teacher/students/${student.id}/delete'/>">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button class="button button-danger-outline" type="submit" data-confirm="Delete ${fn:escapeXml(student.firstName)}'s account and all their work? This cannot be undone.">Delete student</button>
            </form>
        </div>
    </section>

    <div class="mt-6"><a class="button button-outline" href="<c:url value='/teacher/students'/>">&larr; Back to My Students</a></div>
</main>
<script src="<c:url value='/js/progress-chart.js'/>" defer></script>
</body>
</html>
