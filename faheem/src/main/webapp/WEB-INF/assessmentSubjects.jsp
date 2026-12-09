<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	Pick a subject to be assessed on.

	Restyled from the dark prototype palette to the Faheem design system.
	Every route, EL expression and <c:out> is unchanged - only the look.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"
	   Spring Boot 3+ uses the Jakarta JSTL. The old
	   uri="http://java.sun.com/jsp/jstl/core" fails silently.

	2. Tailwind CDN + /js/faheem-theme.js
	   The theme file supplies the colour names (bg-canvas, text-ink,
	   bg-brand) so they match the rest of the app.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Assessments - Faheem</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/faheem-mark.svg">
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="${pageContext.request.contextPath}/js/faheem-theme.js"></script>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<header class="border-b border-line bg-card">
		<div class="mx-auto flex max-w-5xl items-center justify-between px-6 py-3.5">
			<a href="${pageContext.request.contextPath}/student/dashboard" class="flex items-center gap-2.5">
				<img src="${pageContext.request.contextPath}/images/faheem-mark.svg" width="30" height="30" alt="">
				<span class="font-display text-[15px] font-semibold">Faheem</span>
			</a>
			<nav class="flex items-center gap-6">
				<a href="${pageContext.request.contextPath}/student/dashboard"
				   class="text-[13.5px] text-muted hover:text-ink">Dashboard</a>
				<a href="${pageContext.request.contextPath}/student/assessments"
				   class="text-[13.5px] font-semibold text-brand">Assessments</a>
			</nav>
		</div>
	</header>

	<main class="mx-auto max-w-5xl px-6 py-9">

		<h1 class="font-display text-[26px] font-semibold">Choose an assessment</h1>
		<p class="mt-1.5 text-sm text-muted">Pick a subject to find out where you stand.</p>

		<c:if test="${empty subjects}">
			<div class="mt-7 rounded-xl border border-line bg-card p-10 text-center">
				<div class="font-display text-lg font-semibold">Nothing to assess yet</div>
				<p class="mx-auto mt-2 max-w-sm text-[13.5px] text-muted">
					Your teacher has not assigned any subjects to you.
				</p>
			</div>
		</c:if>

		<div class="mt-7 grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">

			<c:forEach var="subject" items="${subjects}">

				<div class="flex flex-col rounded-xl border border-line bg-card p-5">

					<div class="flex h-11 w-11 items-center justify-center rounded-xl bg-brand-pale">
						<c:choose>
							<c:when test="${not empty subject.icon}">
								<span class="text-xl"><c:out value="${subject.icon}"/></span>
							</c:when>
							<c:otherwise>
								<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#5B42C3"
								     stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
									<path d="M9 11l3 3L22 4"></path>
									<path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"></path>
								</svg>
							</c:otherwise>
						</c:choose>
					</div>

					<h2 class="mt-3.5 font-display text-lg font-semibold">
						<c:out value="${subject.name}"/>
					</h2>
					<p class="mt-1 flex-1 text-[13px] text-muted">
						<c:out value="${subject.description}"/>
					</p>

					<a href="${pageContext.request.contextPath}/student/assessment/start/${subject.id}"
					   class="mt-5 block rounded-lg bg-brand px-4 py-2.5 text-center text-[13.5px] font-semibold text-white hover:bg-brand-hover">
						Start assessment
					</a>
				</div>
			</c:forEach>
		</div>

	</main>

</body>
</html>
