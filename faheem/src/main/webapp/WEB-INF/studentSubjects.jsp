<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	Subject explorer - a card for each subject this student is assigned.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"
	   Spring Boot 3+ uses the Jakarta JSTL. The old
	   uri="http://java.sun.com/jsp/jstl/core" fails silently.

	2. ${masteryBySubject[subject.id]}
	   Reading a Map by key in EL. The controller worked the averages
	   out and put them in a Map of subjectId -> percentage, because a
	   JSP cannot do arithmetic.

	3. The logout form POSTs with a hidden _csrf input
	   Spring Security only accepts POST /logout while CSRF is on.

	4. Tailwind CDN + /js/faheem-theme.js
	   The design-system colours: bg-canvas, text-ink, bg-brand.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>My subjects - Faheem</title>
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

		<h1 class="font-display text-[26px] font-semibold">My subjects</h1>
		<p class="mt-1.5 text-sm text-muted">Open a subject to see your topics and where you stand.</p>

		<c:choose>
			<c:when test="${empty subjects}">
				<div class="mt-7 rounded-xl border border-line bg-card p-10 text-center">
					<div class="font-display text-lg font-semibold">No subjects yet</div>
					<p class="mx-auto mt-2 max-w-sm text-[13.5px] text-muted">
						Your teacher assigns subjects to you. Once they do, they appear here.
					</p>
				</div>
			</c:when>

			<c:otherwise>
				<div class="mt-7 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">

					<c:forEach var="subject" items="${subjects}">

						<%-- pull this subject's numbers out of the Maps once --%>
						<c:set var="mastery"   value="${masteryBySubject[subject.id]}" />
						<c:set var="topicNum"  value="${topicCountBySubject[subject.id]}" />
						<c:set var="weakNum"   value="${weakCountBySubject[subject.id]}" />

						<%-- band the bar: weak / growing / mastered --%>
						<c:choose>
							<c:when test="${mastery >= masteredFrom}">
								<c:set var="barFill" value="bg-good" />
								<c:set var="barText" value="text-good-text" />
								<c:set var="bandLabel" value="Mastered" />
							</c:when>
							<c:when test="${mastery >= weakBelow}">
								<c:set var="barFill" value="bg-xp" />
								<c:set var="barText" value="text-xp-text" />
								<c:set var="bandLabel" value="Getting there" />
							</c:when>
							<c:otherwise>
								<c:set var="barFill" value="bg-warn" />
								<c:set var="barText" value="text-warn-text" />
								<c:set var="bandLabel" value="Needs work" />
							</c:otherwise>
						</c:choose>

						<div class="flex flex-col rounded-xl border border-line bg-card p-5">

							<div class="flex items-start justify-between">
								<div class="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-pale text-xl">
									<c:choose>
										<c:when test="${not empty subject.icon}">${subject.icon}</c:when>
										<c:otherwise>
											<%-- no icon saved for this subject: a plain book mark instead --%>
											<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="var(--brand)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
												<path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"></path>
												<path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"></path>
											</svg>
										</c:otherwise>
									</c:choose>
								</div>
								<c:if test="${weakNum > 0}">
									<span class="rounded-full bg-warn-tint px-2.5 py-1 text-[11.5px] font-semibold text-warn-text">
										${weakNum} weak
									</span>
								</c:if>
							</div>

							<h2 class="mt-3.5 font-display text-lg font-semibold"><c:out value="${subject.name}"/></h2>
							<p class="mt-1 line-clamp-2 text-[13px] text-muted"><c:out value="${subject.description}"/></p>

							<div class="mt-4">
								<div class="flex items-baseline justify-between">
									<span class="text-[12px] font-semibold uppercase tracking-wide text-faint">Mastery</span>
									<span class="text-[13px] font-semibold ${barText}">${mastery}%</span>
								</div>
								<div class="mt-1.5 h-2 w-full overflow-hidden rounded-full bg-canvas">
									<div class="h-full rounded-full ${barFill}" style="width: ${mastery}%"></div>
								</div>
								<p class="mt-1.5 text-[12px] text-faint">${bandLabel} &middot; ${topicNum} topics</p>
							</div>

							<a href="/student/subjects/${subject.id}"
							   class="mt-5 block rounded-lg bg-brand px-4 py-2.5 text-center text-[13.5px] font-semibold text-white hover:bg-brand-hover">
								Explore
							</a>
						</div>
					</c:forEach>
				</div>
			</c:otherwise>
		</c:choose>

	</main>

</body>
</html>
