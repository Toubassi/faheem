<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	One page for every error: 404, 403, 401 and 500.

	Renamed from 404.jsp, because it is no longer only the 404 page - a
	file called 404.jsp showing "Forbidden" would be confusing later.
	CustomErrorViewResolver is the only thing that names this view.

	The status number, the heading, the message and where the button goes
	all come from that resolver, so the wording changes with the error and
	the button takes the person somewhere that actually helps.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"
	   Spring Boot 3+ uses the Jakarta JSTL. The older
	   uri="http://java.sun.com/jsp/jstl/core" fails silently.

	2. Tailwind CDN + /js/faheem-theme.js
	   The theme file supplies the colour names (bg-canvas, text-ink,
	   bg-brand) so this page matches the rest of Faheem.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title><c:out value="${heading}"/> - Faheem</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/faheem-mark.svg">
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Baloo+2:wght@700;800&family=Cairo:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="${pageContext.request.contextPath}/js/faheem-theme.js"></script>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/css/student-polish.css">
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<div class="flex min-h-screen items-center justify-center px-6 py-12">
		<div class="w-full max-w-md text-center">

			<a href="${pageContext.request.contextPath}${homeUrl}" class="inline-block">
				<img src="${pageContext.request.contextPath}/images/faheem-mark.svg"
				     width="56" height="56" alt="Faheem">
			</a>

			<div class="mt-5 rounded-3xl border-2 border-line bg-card p-8 shadow-[0_6px_0_var(--line)] sm:p-10">

				<p class="font-fun text-[80px] font-extrabold leading-none text-brand">
					<c:out value="${statusCode}"/>
				</p>

				<h1 class="mt-2 font-fun text-2xl font-bold">
					<c:out value="${heading}"/>
				</h1>

				<p class="mx-auto mt-2.5 max-w-sm text-[17px] leading-relaxed text-muted">
					<c:out value="${message}"/>
				</p>

				<%-- homeUrl is worked out per person in CustomErrorViewResolver:
				     a student goes to their dashboard, a teacher to their
				     students, and anyone not signed in to the sign-in page. --%>
				<a href="${pageContext.request.contextPath}${homeUrl}"
				   class="mt-7 inline-flex min-h-[3rem] items-center rounded-full bg-brand px-7 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover active:translate-y-1 active:shadow-none">
					<c:out value="${homeLabel}"/>
				</a>
			</div>

			<p class="mt-6 text-[15px] text-faint">
				If this keeps happening, tell your teacher what you were doing.
			</p>
		</div>
	</div>

</body>
</html>
