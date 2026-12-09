<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	TEMPORARY page. The quiz and practice buttons point here until the
	real pages exist. Delete this file and the three placeholder
	handlers at the bottom of StudentSubjectController when they land.

	NOTE - outside the bootcamp basics:
	Tailwind CDN + /js/faheem-theme.js for the design-system colours.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>${heading} - Faheem</title>
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="/js/faheem-theme.js"></script>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<div class="flex min-h-screen items-center justify-center px-6">
		<div class="w-full max-w-md rounded-xl border border-line bg-card p-10 text-center">

			<div class="mx-auto flex h-12 w-12 items-center justify-center rounded-xl bg-brand-pale">
				<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#5B42C3" stroke-width="2" stroke-linecap="round" aria-hidden="true">
					<circle cx="12" cy="12" r="9"></circle>
					<path d="M12 7v5l3 2"></path>
				</svg>
			</div>

			<h1 class="mt-4 font-display text-xl font-semibold">${heading}</h1>
			<c:if test="${not empty detail}">
				<p class="mt-1.5 text-sm text-muted">${detail}</p>
			</c:if>
			<p class="mt-4 text-[13.5px] text-muted">
				This page is next on the build list. The button works and the route is wired up.
			</p>

			<a href="${backUrl}"
			   class="mt-6 inline-block rounded-lg bg-brand px-5 py-2.5 text-[13.5px] font-semibold text-white hover:bg-brand-hover">
				Go back
			</a>
		</div>
	</div>

</body>
</html>
