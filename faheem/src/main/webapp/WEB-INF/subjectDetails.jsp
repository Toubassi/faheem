<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	One subject: overall mastery and the actions (practice, assessments,
	AI tutor).

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"   (Jakarta JSTL)
	2. The numbers come ready from StudentService, so the page does no
	   queries and no arithmetic.
	3. The logout form POSTs with a hidden _csrf input.
	4. Tailwind CDN + /js/faheem-theme.js for the design-system colours.
	5. stroke-dasharray on an SVG circle (the mastery ring)
	   The circle is drawn as a dashed line whose first dash is exactly
	   as long as the slice we want filled. circumference = 2 * PI * r.
	   With r=52 that is about 327, so the dash is 327 * mastery / 100.
	   The page works ringFill out with <c:set>.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${subject.name}"/> - Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">

	<c:set var="studentSection" value="subjects"/>
<%@ include file="student-classroom-nav.jspf" %>
	

	<main class="mx-auto max-w-6xl px-4 py-6 sm:px-6">

		<a href="<c:url value='/student/subjects'/>" class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover"><span aria-hidden="true">&larr;</span> My subjects</a>

		<%-- band the overall number the same way the cards do --%>
		<c:choose>
			<c:when test="${overallMastery >= masteredFrom}">
				<c:set var="ringStroke" value="var(--teal)" /><c:set var="overallText" value="text-good-text" /><c:set var="overallBand" value="Mastered" />
			</c:when>
			<c:when test="${overallMastery >= weakBelow}">
				<c:set var="ringStroke" value="var(--amber)" /><c:set var="overallText" value="text-xp-text" /><c:set var="overallBand" value="Getting there" />
			</c:when>
			<c:otherwise>
				<c:set var="ringStroke" value="var(--danger)" /><c:set var="overallText" value="text-warn-text" /><c:set var="overallBand" value="Needs work" />
			</c:otherwise>
		</c:choose>

		<%-- OUTSIDE BASICS: see note 5. 327 is the circle's circumference. --%>
		<c:set var="ringFill" value="${(327 * overallMastery) / 100}" />

		<div class="mt-3 rounded-3xl border-2 border-line bg-card p-6 shadow-[0_6px_0_var(--line)]">
			<div class="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">

				<div class="flex min-w-0 flex-col gap-5 sm:flex-row sm:items-center">
					<div class="relative h-[120px] w-[120px] shrink-0">
						<svg width="120" height="120" viewBox="0 0 120 120" class="-rotate-90" aria-hidden="true">
							<circle cx="60" cy="60" r="52" fill="none" stroke="var(--brand-tint)" stroke-width="12"></circle>
							<circle cx="60" cy="60" r="52" fill="none" stroke="${ringStroke}" stroke-width="12"
							        stroke-linecap="round"
							        stroke-dasharray="${ringFill} 327"></circle>
						</svg>
						<div class="absolute inset-0 flex flex-col items-center justify-center">
							<span class="font-fun text-[30px] font-extrabold leading-none">${overallMastery}%</span>
							<span class="mt-0.5 text-[14px] font-semibold uppercase tracking-wide text-faint">mastery</span>
						</div>
					</div>

					<div class="min-w-0">
						<h1 class="flex items-center gap-3 font-fun text-[1.8rem] sm:text-[2.2rem] font-extrabold leading-tight"><span aria-hidden="true"><c:set var="iconSubject" value="${subject.name}"/><%@ include file="subject-icon.jspf" %></span><span class="min-w-0 [overflow-wrap:anywhere]"><c:out value="${subject.name}"/></span></h1>
						<p class="mt-1 max-w-md text-[17px] leading-relaxed text-muted"><c:out value="${subject.description}"/></p>
						<p class="mt-2.5 text-[17px] font-bold ${overallText}">
							${overallBand}
							<span class="font-normal text-muted">&middot; ${activityCount} ${activityCount == 1 ? 'activity' : 'activities'} done</span>
						</p>
					</div>
				</div>

				<div class="flex shrink-0 flex-col gap-2.5 sm:w-56">
					<a href="<c:url value='/student/practice/subject/${subject.id}'/>"
					   class="inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full bg-brand px-6 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none">
						Practice <span aria-hidden="true">&rarr;</span>
					</a>
					<a href="<c:url value='/student/assessments'/>#subject-${subject.id}"
					   class="inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full border-2 border-line bg-card px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_var(--line)] transition hover:bg-brand-tint active:translate-y-1 active:shadow-none">
						<span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-shield"></use></svg></span> Assessments
					</a>
					<a href="<c:url value='/student/tutor?subjectId=${subject.id}'/>"
					   class="inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full border-2 border-line bg-card px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_var(--line)] transition hover:bg-brand-tint active:translate-y-1 active:shadow-none">
						<span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-robot"></use></svg></span> Ask the AI tutor
					</a>
				</div>
			</div>
		</div>

		<c:if test="${overallMastery lt weakBelow}">
			<div class="mt-4 rounded-3xl border-2 border-warn-border bg-warn-tint p-5">
				<div class="font-fun text-xl font-bold text-warn-text">A little more practice will help</div>
				<p class="mt-1 text-[17px] text-warn-text">
					You are below ${weakBelow}% in this subject. A few practice rounds move it up quickly.
				</p>
			</div>
		</c:if>

	</main>

</body>
</html>
