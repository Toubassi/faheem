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
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title><c:out value="${subject.name}"/> - Faheem</title>
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="/js/faheem-theme.js"></script>
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<c:set var="studentSection" value="subjects"/>
<%@ include file="student-classroom-nav.jspf" %>
	<header class="border-b border-line bg-card">
		<div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-3.5">
			<div class="flex items-center gap-7">
				<a href="/student/dashboard" class="flex items-center gap-2.5">
					<svg width="30" height="30" viewBox="0 0 48 48" role="img" aria-label="Faheem">
						<rect width="48" height="48" rx="13" fill="#5B42C3"></rect>
						<path d="M24 7 L25.6 11.4 L30 13 L25.6 14.6 L24 19 L22.4 14.6 L18 13 L22.4 11.4 Z" fill="#F59E0B"></path>
						<path d="M24 23 C20 20.5 14 20 9 21.5 V37.5 C14 36 20 36.5 24 39 Z" fill="#FFFFFF"></path>
						<path d="M24 23 C28 20.5 34 20 39 21.5 V37.5 C34 36 28 36.5 24 39 Z" fill="#C9BCFF"></path>
					</svg>
					<span class="font-display text-[15px] font-semibold">Faheem</span>
				</a>
				<nav class="hidden items-center gap-6 sm:flex">
					<a href="/student/dashboard" class="text-[13.5px] text-muted hover:text-ink">Dashboard</a>
					<a href="/student/subjects" class="text-[13.5px] font-semibold text-brand">My subjects</a>
					<a href="/student/learning-path" class="text-[13.5px] text-muted hover:text-ink">Learning path</a>
					<a href="/student/assessments" class="text-[13.5px] text-muted hover:text-ink">Assessments</a>
				</nav>
			</div>
			<div class="flex items-center gap-3.5">
				<span class="rounded-full bg-xp-tint px-3 py-1.5 text-[12.5px] font-semibold text-xp-text">
					${student.totalXp} XP
				</span>
				<%-- OUTSIDE BASICS: POST + CSRF, note 3 at the top --%>
				<form action="/logout" method="post">
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
					<button type="submit" class="text-[13px] text-muted hover:text-ink">Log out</button>
				</form>
			</div>
		</div>
	</header>

	<main class="mx-auto max-w-6xl px-6 py-9">

		<a href="/student/subjects" class="text-[13px] font-semibold text-brand hover:text-brand-hover">&#8249; My subjects</a>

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
							<span class="mt-0.5 text-[11px] font-semibold uppercase tracking-wide text-faint">mastery</span>
						</div>
					</div>

					<div>
						<h1 class="font-display text-[26px] font-semibold"><c:out value="${subject.name}"/></h1>
						<p class="mt-1 max-w-md text-[13.5px] text-muted"><c:out value="${subject.description}"/></p>
						<p class="mt-2.5 text-[13px] font-semibold ${overallText}">
							${overallBand}
							<c:if test="${not empty weakTopics}">
								<span class="font-normal text-muted">&middot; ${weakCount} topics need work</span>
							</c:if>
						</p>
					</div>
				</div>

				<div class="flex shrink-0 flex-col gap-2.5 sm:w-52">
					<a href="/student/quiz/diagnostic/${subject.id}"
					   class="block rounded-lg bg-brand px-4 py-3 text-center text-[13.5px] font-semibold text-white hover:bg-brand-hover">
						Take diagnostic quiz
					</a>
					<a href="/student/practice/subject/${subject.id}"
					   class="block rounded-lg border border-brand px-4 py-3 text-center text-[13.5px] font-semibold text-brand hover:bg-brand-tint">
						Practice
					</a>
				</div>
			</div>
		</div>

		<%-- the weak topics called out, so where to go next is obvious --%>
		<c:if test="${not empty weakTopics}">
			<div class="mt-4 rounded-xl border border-warn-border bg-warn-tint p-5">
				<div class="font-display text-[15px] font-semibold text-warn-text">Start with these</div>
				<p class="mt-1 text-[13px] text-warn-text">
					Below ${weakBelow}% mastery. Clearing one of these moves the whole subject the most.
				</p>
				<div class="mt-3 flex flex-wrap gap-2">
					<c:forEach var="weak" items="${weakTopics}">
						<a href="/student/practice/topic/${weak.id}"
						   class="rounded-full border border-warn-border bg-card px-3 py-1.5 text-[12.5px] font-semibold text-warn-text hover:border-warn">
							<c:out value="${weak.name}"/> &middot; ${masteryByTopic[weak.id] == null ? 0 : masteryByTopic[weak.id]}%
						</a>
					</c:forEach>
				</div>
			</div>
		</c:if>

		<div class="mt-4 rounded-xl border border-line bg-card p-5">
			<h2 class="font-display text-base font-semibold">Topics in this subject</h2>
			<p class="mt-1.5 text-[13px] text-muted">Your mastery on each one. Practice any topic on its own.</p>

			<c:choose>
				<c:when test="${empty topics}">
					<p class="mt-5 rounded-lg border border-line bg-canvas px-4 py-6 text-center text-[13.5px] text-muted">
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
									<span class="text-[14.5px] font-semibold"><c:out value="${topic.name}"/></span>
										<span class="rounded-full bg-canvas px-2 py-0.5 text-[11px] font-semibold uppercase tracking-wide text-faint">
											${topic.difficulty}
										</span>
									</div>
									<c:if test="${not empty topic.description}">
									<p class="mt-1 text-[12.5px] text-muted"><c:out value="${topic.description}"/></p>
									</c:if>
								</div>

								<div class="sm:w-48">
									<div class="flex items-baseline justify-between">
										<span class="text-[12px] text-faint">${tBand}</span>
										<span class="text-[13px] font-semibold ${tText}">${tm}%</span>
									</div>
									<div class="mt-1.5 h-2 w-full overflow-hidden rounded-full bg-canvas">
										<div class="h-full rounded-full ${tFill}" style="width: ${tm}%"></div>
									</div>
								</div>

								<a href="/student/practice/topic/${topic.id}"
								   class="shrink-0 rounded-lg border border-line px-4 py-2 text-center text-[13px] font-semibold text-brand hover:border-brand hover:bg-brand-tint">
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
