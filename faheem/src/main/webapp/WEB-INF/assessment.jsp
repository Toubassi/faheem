<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	Sitting an assessment: every question with its four options.

	Restyled from the dark prototype palette to the Faheem design system.
	The form action, the CSRF and submissionToken inputs, the
	answer_${question.id} field names and the A/B/C/D values are all
	exactly as they were - the controller sees an identical submission.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"   (Jakarta JSTL)

	2. The hidden _csrf input
	   Spring Security rejects any POST without this token (403).

	3. Tailwind CDN + /js/faheem-theme.js for the design-system colours.

	4. has-[:checked]:border-brand
	   A Tailwind "arbitrary variant". It styles the label when the radio
	   INSIDE it is checked, which is how the chosen option highlights
	   without a line of JavaScript.

	5. <c:set var="optionClass" ...>
	   All four options share one long class list, so it is stored once in
	   a variable instead of being repeated four times.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title><c:out value="${subjectName}"/> assessment - Faheem</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/faheem-mark.svg">
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="${pageContext.request.contextPath}/js/faheem-theme.js"></script>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<header class="border-b border-line bg-card">
		<div class="mx-auto flex max-w-4xl items-center justify-between px-6 py-3.5">
			<a href="${pageContext.request.contextPath}/student/dashboard" class="flex items-center gap-2.5">
				<img src="${pageContext.request.contextPath}/images/faheem-mark.svg" width="30" height="30" alt="">
				<span class="font-display text-[15px] font-semibold">Faheem</span>
			</a>
			<a href="${pageContext.request.contextPath}/student/dashboard"
			   class="text-[13.5px] text-muted hover:text-ink">Dashboard</a>
		</div>
	</header>

	<main class="mx-auto max-w-4xl px-6 py-9">

		<h1 class="font-display text-[26px] font-semibold">
			<c:out value="${subjectName}"/> assessment
		</h1>
		<p class="mt-1.5 text-sm text-muted">Answer every question, then submit at the bottom.</p>

		<%-- one class list for all four options, see note 5 --%>
		<c:set var="optionClass"
		       value="flex cursor-pointer items-start gap-3 rounded-lg border border-line bg-canvas p-4 text-[14.5px] hover:border-brand-soft has-[:checked]:border-brand has-[:checked]:bg-[#F8F6FF]" />

		<form method="POST"
		      action="${pageContext.request.contextPath}/student/assessment/submit/${subjectId}"
		      class="mt-7">

			<%-- OUTSIDE BASICS: the CSRF token, note 2 at the top --%>
			<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />

			<%-- stops the same attempt being submitted twice --%>
			<input type="hidden" name="submissionToken" value="${submissionToken}" />

			<c:forEach var="question" items="${questions}" varStatus="loop">

				<section class="mb-4 rounded-xl border border-line bg-card p-6">

					<div class="flex items-center justify-between">
						<span class="rounded-full bg-brand-pale px-2.5 py-1 text-[11.5px] font-semibold text-brand">
							Question ${loop.count} of ${loop.end + 1}
						</span>
						<span class="text-[12.5px] text-faint">
							<c:out value="${question.topic.name}"/>
						</span>
					</div>

					<h2 class="mt-4 font-display text-lg font-semibold leading-snug">
						<c:out value="${question.questionText}"/>
					</h2>

					<div class="mt-5 flex flex-col gap-2.5">

						<label class="${optionClass}">
							<input type="radio" name="answer_${question.id}" value="A" required
							       class="mt-0.5 accent-[#5B42C3]">
							<span><span class="font-semibold">A.</span> <c:out value="${question.optionA}"/></span>
						</label>

						<label class="${optionClass}">
							<input type="radio" name="answer_${question.id}" value="B" required
							       class="mt-0.5 accent-[#5B42C3]">
							<span><span class="font-semibold">B.</span> <c:out value="${question.optionB}"/></span>
						</label>

						<label class="${optionClass}">
							<input type="radio" name="answer_${question.id}" value="C" required
							       class="mt-0.5 accent-[#5B42C3]">
							<span><span class="font-semibold">C.</span> <c:out value="${question.optionC}"/></span>
						</label>

						<label class="${optionClass}">
							<input type="radio" name="answer_${question.id}" value="D" required
							       class="mt-0.5 accent-[#5B42C3]">
							<span><span class="font-semibold">D.</span> <c:out value="${question.optionD}"/></span>
						</label>
					</div>
				</section>
			</c:forEach>

			<button type="submit"
			        class="w-full rounded-xl bg-brand px-5 py-4 text-[15px] font-semibold text-white hover:bg-brand-hover">
				Submit assessment
			</button>

			<p class="mt-3 text-center text-xs text-faint">
				You cannot change your answers after submitting.
			</p>
		</form>

	</main>

</body>
</html>
