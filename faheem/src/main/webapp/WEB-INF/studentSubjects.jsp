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
	

	<main class="mx-auto max-w-6xl px-4 py-6 sm:px-6">

		<header class="page-hero">
			<span class="page-hero-icon" aria-hidden="true">&#x1F4DA;</span>
			<div class="page-hero-copy">
				<h1>My subjects</h1>
				<p>Open a subject to practise and see how far you have come.</p>
			</div>
		</header>

		<c:choose>
			<c:when test="${empty subjects}">
				<div class="mt-6 rounded-3xl border-2 border-line bg-card p-10 text-center shadow-[0_6px_0_var(--line)]">
					<h2 class="font-fun text-2xl font-bold">No subjects yet</h2>
					<p class="mx-auto mt-2 max-w-sm text-[17px] text-muted">
						Your teacher assigns subjects to you. Once they do, they appear here.
					</p>
				</div>
			</c:when>

			<c:otherwise>
				<div class="mt-6 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">

					<c:forEach var="subject" items="${subjects}">

						<%-- pull this subject's numbers out of the Maps once --%>
						<c:set var="mastery"   value="${masteryBySubject[subject.id]}" />

						<%-- band the bar: weak / growing / mastered --%>
						<c:choose>
							<c:when test="${mastery >= masteredFrom}">
								<c:set var="band" value="band-mastered" />
								<c:set var="bandLabel" value="Mastered" />
							</c:when>
							<c:when test="${mastery >= weakBelow}">
								<c:set var="band" value="band-growing" />
								<c:set var="bandLabel" value="Getting there" />
							</c:when>
							<c:otherwise>
								<c:set var="band" value="band-weak" />
								<c:set var="bandLabel" value="Needs work" />
							</c:otherwise>
						</c:choose>

						<%-- The data-* values are also read by the dashboard's progress bars (student-widgets.js). --%>
						<article class="${band} flex flex-col rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]"
						     data-subject-card="${subject.id}" data-mastery="${empty mastery ? 0 : mastery}" data-band="${band.substring(5)}" data-band-label="${bandLabel}">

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
								<span class="band-label rounded-full bg-canvas px-3 py-1 text-[15px] font-bold">${bandLabel}</span>
							</div>

							<h2 class="mt-3.5 font-fun text-2xl font-bold"><c:out value="${subject.name}"/></h2>
							<p class="mt-1 text-[17px] leading-relaxed text-muted"><c:out value="${subject.description}"/></p>

							<div class="mt-auto pt-4">
								<div class="flex items-baseline justify-between">
									<span class="text-[16px] font-semibold text-muted">Mastery</span>
									<span class="band-label font-fun text-xl font-bold">${mastery}%</span>
								</div>
								<div class="subject-bar mt-1" style="--value: ${mastery}"><i></i></div>
							</div>

							<a href="<c:url value='/student/subjects/${subject.id}'/>"
							   class="mt-5 inline-flex min-h-[3rem] items-center justify-center gap-2 rounded-full bg-brand px-6 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none">
								Explore <span aria-hidden="true">&rarr;</span>
							</a>
						</article>
					</c:forEach>
				</div>
			</c:otherwise>
		</c:choose>

	</main>

</body>
</html>
