<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	One subject: overall mastery, the two actions, and every topic in it
	with how this student is doing on each.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"   (Jakarta JSTL)
	2. ${masteryByTopic[topic.id]}
	   Reading a Map by key in EL. The controller built it with one
	   database call, so the page does no queries and no arithmetic.
	3. The logout form POSTs with a hidden _csrf input.
	4. Tailwind CDN + /js/faheem-theme.js for the design-system colours.
	5. stroke-dasharray on an SVG circle (the mastery ring)
	   The circle is drawn as a dashed line whose first dash is exactly
	   as long as the slice we want filled. circumference = 2 * PI * r.
	   With r=52 that is about 327, so the dash is 327 * mastery / 100.
	   The controller sends ringFill ready to use.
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
	

	<main class="mx-auto max-w-6xl px-6 py-9">

		<a href="<c:url value='/student/subjects'/>" class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover"><span aria-hidden="true">&larr;</span> My subjects</a>

		<%-- band the overall number the same way the cards do --%>
		<c:choose>
			<c:when test="${overallMastery >= masteredFrom}">
				<c:set var="ringStroke" value="#20B8A5" /><c:set var="overallText" value="text-good-text" /><c:set var="overallBand" value="Mastered" />
			</c:when>
			<c:when test="${overallMastery >= weakBelow}">
				<c:set var="ringStroke" value="#F59E0B" /><c:set var="overallText" value="text-xp-text" /><c:set var="overallBand" value="Getting there" />
			</c:when>
			<c:otherwise>
				<c:set var="ringStroke" value="#E87979" /><c:set var="overallText" value="text-warn-text" /><c:set var="overallBand" value="Needs work" />
			</c:otherwise>
		</c:choose>

		<%-- OUTSIDE BASICS: see note 5. 327 is the circle's circumference. --%>
		<c:set var="ringFill" value="${(327 * overallMastery) / 100}" />

		<div class="mt-4 rounded-xl border border-line bg-card p-6">
			<div class="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between">

				<div class="flex items-center gap-5">
					<div class="relative h-[120px] w-[120px] shrink-0">
						<svg width="120" height="120" viewBox="0 0 120 120" class="-rotate-90">
							<circle cx="60" cy="60" r="52" fill="none" stroke="var(--brand-tint)" stroke-width="12"></circle>
							<circle cx="60" cy="60" r="52" fill="none" stroke="${ringStroke}" stroke-width="12"
							        stroke-linecap="round"
							        stroke-dasharray="${ringFill} 327"></circle>
						</svg>
						<div class="absolute inset-0 flex flex-col items-center justify-center">
							<span class="font-display text-[28px] font-semibold leading-none">${overallMastery}%</span>
							<span class="mt-0.5 text-[14px] font-semibold uppercase tracking-wide text-faint">mastery</span>
						</div>
					</div>

					<div>
						<h1 class="font-display text-[26px] font-semibold"><c:out value="${subject.name}"/></h1>
						<p class="mt-1 max-w-md text-[16px] text-muted"><c:out value="${subject.description}"/></p>
						<p class="mt-2.5 text-[15px] font-semibold ${overallText}">
							${overallBand}
							<c:if test="${not empty weakTopics}">
								<span class="font-normal text-muted">&middot; ${weakCount} topics need work</span>
							</c:if>
						</p>
					</div>
				</div>

				<div class="flex shrink-0 flex-col gap-2.5 sm:w-52">
					<a href="<c:url value='/student/practice/subject/${subject.id}'/>"
					   class="inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full bg-brand px-6 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none">
						Practice <span aria-hidden="true">&rarr;</span>
					</a>
				</div>
			</div>
		</div>

		<%-- the weak topics called out, so where to go next is obvious --%>
		<c:if test="${not empty weakTopics}">
			<div class="mt-4 rounded-xl border border-warn-border bg-warn-tint p-5">
				<div class="font-display text-[16px] font-semibold text-warn-text">Start with these</div>
				<p class="mt-1 text-[15px] text-warn-text">
					Below ${weakBelow}% mastery. Clearing one of these moves the whole subject the most.
				</p>
				<div class="mt-3 flex flex-wrap gap-2">
					<c:forEach var="weak" items="${weakTopics}">
						<a href="<c:url value='/student/practice/topic/${weak.id}'/>?from=subjects"
						   class="rounded-full border border-warn-border bg-card px-3 py-1.5 text-[14px] font-semibold text-warn-text hover:border-warn">
							<c:out value="${weak.name}"/> &middot; ${masteryByTopic[weak.id] == null ? 0 : masteryByTopic[weak.id]}%
						</a>
					</c:forEach>
				</div>
			</div>
		</c:if>

		<div class="mt-4 rounded-xl border border-line bg-card p-5">
			<h2 class="font-display text-base font-semibold">Topics in this subject</h2>
			<p class="mt-1.5 text-[15px] text-muted">Your mastery on each one. Practice any topic on its own.</p>

			<c:choose>
				<c:when test="${empty topics}">
					<p class="mt-5 rounded-lg border border-line bg-canvas px-4 py-6 text-center text-[16px] text-muted">
						Your teacher has not added topics to this subject yet.
					</p>
				</c:when>

				<c:otherwise>
					<div class="mt-4 flex flex-col gap-2.5">
						<c:forEach var="topic" items="${topics}">

							<%-- a topic with no progress row has no entry in the Map, which means 0 --%>
							<c:set var="tm" value="${masteryByTopic[topic.id] == null ? 0 : masteryByTopic[topic.id]}" />

							<c:choose>
								<c:when test="${tm >= masteredFrom}">
									<c:set var="tFill" value="bg-good" /><c:set var="tText" value="text-good-text" /><c:set var="tBand" value="Mastered" />
								</c:when>
								<c:when test="${tm >= weakBelow}">
									<c:set var="tFill" value="bg-xp" /><c:set var="tText" value="text-xp-text" /><c:set var="tBand" value="Getting there" />
								</c:when>
								<c:otherwise>
									<c:set var="tFill" value="bg-warn" /><c:set var="tText" value="text-warn-text" /><c:set var="tBand" value="Needs work" />
								</c:otherwise>
							</c:choose>

							<div class="flex flex-col gap-3.5 rounded-lg border border-line px-4 py-4 sm:flex-row sm:items-center">

								<div class="min-w-0 flex-1">
									<div class="flex items-center gap-2.5">
									<span class="text-[16px] font-semibold"><c:out value="${topic.name}"/></span>

									</div>
									<c:if test="${not empty topic.description}">
									<p class="mt-1 text-[14px] text-muted"><c:out value="${topic.description}"/></p>
									</c:if>
								</div>

								<div class="sm:w-48">
									<div class="flex items-baseline justify-between">
										<span class="text-[14px] text-faint">${tBand}</span>
										<span class="text-[15px] font-semibold ${tText}">${tm}%</span>
									</div>
									<div class="mt-1.5 h-2 w-full overflow-hidden rounded-full bg-canvas">
										<div class="h-full rounded-full ${tFill}" style="width: ${tm}%"></div>
									</div>
								</div>

								<a href="<c:url value='/student/practice/topic/${topic.id}'/>?from=subjects"
								   class="shrink-0 rounded-lg border border-line px-4 py-2 text-center text-[15px] font-semibold text-brand hover:border-brand hover:bg-brand-tint">
									Practice
								</a>
							</div>
						</c:forEach>
					</div>
				</c:otherwise>
			</c:choose>
		</div>

	</main>

</body>
</html>
