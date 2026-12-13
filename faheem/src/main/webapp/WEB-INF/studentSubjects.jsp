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
    <title>My subjects - Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">

	<c:set var="studentSection" value="subjects"/>
<%@ include file="student-classroom-nav.jspf" %>
	

	<main class="mx-auto max-w-6xl px-6 py-9">

		<h1 class="font-fun text-[2rem] font-extrabold leading-tight">My subjects</h1>
		<p class="mt-1.5 text-sm text-muted">Open a subject to see your topics and where you stand.</p>

		<c:choose>
			<c:when test="${empty subjects}">
				<div class="mt-7 rounded-xl border border-line bg-card p-10 text-center">
					<div class="font-display text-lg font-semibold">No subjects yet</div>
					<p class="mx-auto mt-2 max-w-sm text-[16px] text-muted">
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

						<div class="flex flex-col rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">

							<div class="flex items-start justify-between">
								<%-- The same gold ring as the profile circle: it fills up with mastery. --%>
								<div class="xp-ring grid h-16 w-16 shrink-0 place-items-center rounded-full" style="--xp: ${empty mastery ? 0 : mastery}" title="${empty mastery ? 0 : mastery}% mastery">
								<div class="flex h-[3.25rem] w-[3.25rem] items-center justify-center rounded-full bg-card text-2xl">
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
								</div>
								<c:if test="${weakNum > 0}">
									<span class="rounded-full bg-warn-tint px-2.5 py-1 text-[14px] font-semibold text-warn-text">
										${weakNum} weak
									</span>
								</c:if>
							</div>

							<h2 class="mt-3.5 font-display text-lg font-semibold"><c:out value="${subject.name}"/></h2>
							<p class="mt-1 line-clamp-2 text-[15px] text-muted"><c:out value="${subject.description}"/></p>

							<div class="mt-4">
								<div class="flex items-baseline justify-between">
									<span class="text-[14px] font-semibold uppercase tracking-wide text-faint">Mastery</span>
									<span class="text-[15px] font-semibold ${barText}">${mastery}%</span>
								</div>
								<div class="mt-1.5 h-2 w-full overflow-hidden rounded-full bg-canvas">
									<div class="h-full rounded-full ${barFill}" style="width: ${mastery}%"></div>
								</div>
								<p class="mt-1.5 text-[14px] text-faint">${bandLabel} &middot; ${topicNum} topics</p>
							</div>

							<a href="<c:url value='/student/subjects/${subject.id}'/>"
							   class="mt-5 inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full bg-brand px-6 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none">
								Explore <span aria-hidden="true">&rarr;</span>
							</a>
						</div>
					</c:forEach>
				</div>
			</c:otherwise>
		</c:choose>

	</main>

</body>
</html>
