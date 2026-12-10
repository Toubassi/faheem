<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	Assessment results: overall score, per-topic breakdown, AI feedback
	and an answer review.

	Restyled from the dark prototype palette to the Faheem design system.
	Every EL expression, element id and route is unchanged.

	FIXED while restyling: the page never loaded /js/assessmentResult.js,
	so the "Generate AI assessment" button did nothing at all. The script
	tag is now at the bottom of the page.

	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"   (Jakarta JSTL)

	2. conic-gradient on the score ring
	   Paints a circle like a pie chart: brand colour up to the score
	   percentage, track colour for the rest. A smaller circle sits on
	   top to leave only a ring visible.

	3. The two hidden csrf inputs
	   assessmentResult.js reads them and sends the token as a request
	   HEADER, because its POST is a fetch() call, not a form submit.
	   Without it Spring Security answers 403.

	4. <details> / <summary>
	   Plain HTML for the collapsible "Review my answers" section, no
	   JavaScript needed.
--%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Assessment results - Faheem</title>
	<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/images/faheem-mark.svg">
	<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700&family=Inter:wght@400;500;600;700&family=Poppins:wght@500;600;700&display=swap">
	<script src="https://cdn.tailwindcss.com"></script>
	<script src="${pageContext.request.contextPath}/js/faheem-theme.js"></script>
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
	<link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">

	<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>

	<main class="mx-auto max-w-5xl px-6 py-9">

		<p class="text-[13px] font-semibold text-brand">
			<c:out value="${attempt.subject.name}"/> / Assessment results
		</p>
		<h1 class="mt-1.5 font-display text-[26px] font-semibold">Assessment complete</h1>
		<p class="mt-1.5 text-sm text-muted">Where you are strong, and what to work on next.</p>

		<%-- ---------- overall score ---------- --%>
		<section class="mt-7 rounded-xl border border-line bg-card p-7">
			<div class="flex flex-col items-center gap-7 md:flex-row">

				<%-- OUTSIDE BASICS: conic-gradient, note 2 at the top --%>
				<div class="flex h-36 w-36 shrink-0 items-center justify-center rounded-full"
				     style="background: conic-gradient(var(--brand) ${attempt.score}%, var(--brand-tint) 0);">
					<div class="flex h-[7.5rem] w-[7.5rem] flex-col items-center justify-center rounded-full bg-card">
						<span class="font-display text-[34px] font-semibold leading-none">${attempt.score}%</span>
						<span class="mt-1 text-[11px] font-semibold uppercase tracking-wide text-faint">overall</span>
					</div>
				</div>

				<div class="text-center md:text-left">
					<h2 class="font-display text-2xl font-semibold">
						<c:choose>
							<c:when test="${attempt.score >= 80}">Excellent work,</c:when>
							<c:when test="${attempt.score >= 60}">Good work,</c:when>
							<c:otherwise>Keep learning,</c:otherwise>
						</c:choose>
						<c:out value="${attempt.student.firstName}"/>
					</h2>
					<p class="mt-2 text-[14px] text-muted">
						You answered ${attempt.correctAnswers} of ${attempt.totalQuestions} questions correctly.
					</p>
				</div>
			</div>
		</section>

		<%-- ---------- three figures ---------- --%>
		<section class="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3">

			<div class="rounded-xl border border-line bg-card p-5">
				<p class="text-[12px] font-semibold uppercase tracking-wide text-faint">XP earned</p>
				<p class="mt-2 font-display text-[30px] font-semibold leading-none text-xp-text">
					+${attempt.xpEarned}
				</p>
			</div>

			<div class="rounded-xl border border-line bg-card p-5">
				<p class="text-[12px] font-semibold uppercase tracking-wide text-faint">Correct</p>
				<p class="mt-2 font-display text-[30px] font-semibold leading-none text-good-text">
					${attempt.correctAnswers}/${attempt.totalQuestions}
				</p>
			</div>

			<div class="rounded-xl border border-line bg-card p-5">
				<p class="text-[12px] font-semibold uppercase tracking-wide text-faint">Incorrect</p>
				<p class="mt-2 font-display text-[30px] font-semibold leading-none text-warn-text">
					${attempt.totalQuestions - attempt.correctAnswers}
				</p>
			</div>
		</section>

		<%-- ---------- per topic ---------- --%>
		<section class="mt-4 rounded-xl border border-line bg-card p-6">
			<h2 class="font-display text-base font-semibold">Performance by topic</h2>
			<p class="mt-1.5 text-[13px] text-muted">How you did on each topic in this subject.</p>

			<c:if test="${empty performances}">
				<p class="mt-5 rounded-lg border border-line bg-canvas px-4 py-6 text-center text-[13.5px] text-muted">
					No topic results available.
				</p>
			</c:if>

			<div class="mt-5 flex flex-col gap-5">
				<c:forEach var="topic" items="${performances}">

					<c:choose>
						<c:when test="${topic.percentage >= 80}">
							<c:set var="barColor" value="bg-good"/>
							<c:set var="textColor" value="text-good-text"/>
						</c:when>
						<c:when test="${topic.percentage >= 60}">
							<c:set var="barColor" value="bg-xp"/>
							<c:set var="textColor" value="text-xp-text"/>
						</c:when>
						<c:otherwise>
							<c:set var="barColor" value="bg-warn"/>
							<c:set var="textColor" value="text-warn-text"/>
						</c:otherwise>
					</c:choose>

					<div>
						<div class="flex items-baseline justify-between">
							<span class="text-[14.5px] font-semibold">
								<c:out value="${topic.topicName}"/>
							</span>
							<span class="text-[13px] font-semibold ${textColor}">
								${topic.percentage}%
							</span>
						</div>

						<div class="mt-1.5 h-2.5 w-full overflow-hidden rounded-full bg-canvas">
							<div class="h-2.5 rounded-full ${barColor}"
							     role="progressbar"
							     aria-label="Topic performance"
							     aria-valuenow="${topic.percentage}"
							     aria-valuemin="0"
							     aria-valuemax="100"
							     style="width: ${topic.percentage}%">
							</div>
						</div>

						<div class="mt-1.5 flex justify-between text-[12.5px]">
							<span class="text-faint">
								${topic.correctAnswers} of ${topic.totalQuestions} correct
							</span>
							<span class="${textColor}">
								${topic.status}
							</span>
						</div>
					</div>
				</c:forEach>
			</div>
		</section>

		<%-- ---------- AI feedback ---------- --%>
		<section class="mt-4 rounded-xl border border-line border-l-4 border-l-brand bg-card p-6">
			<h2 class="font-display text-base font-semibold text-brand">Your feedback</h2>

			<c:choose>
				<c:when test="${attempt.analysisSource == 'GEMINI'}">
					<p class="mt-1.5 text-[13px] text-muted">Generated with Faheem AI.</p>
				</c:when>
				<c:when test="${attempt.generatedFeedback}">
					<p class="mt-1.5 text-[13px] text-muted">Previously saved feedback.</p>
				</c:when>
				<c:otherwise>
					<p class="mt-1.5 text-[13px] text-muted">Based on your topic scores.</p>
				</c:otherwise>
			</c:choose>

			<p id="aiAssessment" class="mt-4 whitespace-pre-line text-[14px] leading-relaxed text-muted">
				<c:out value="${aiAssessment}"/>
			</p>

			<c:if test="${not attempt.generatedFeedback}">
				<button id="generateAiBtn"
				        data-url="${pageContext.request.contextPath}/student/assessment/${attempt.id}/ai"
				        class="mt-5 rounded-lg bg-brand px-4 py-2.5 text-[13.5px] font-semibold text-white hover:bg-brand-hover disabled:opacity-60">
					Generate AI assessment
				</button>
			</c:if>

			<%-- OUTSIDE BASICS: the csrf header pair, note 3 at the top --%>
			<input type="hidden" id="csrfToken" value="${_csrf.token}"/>
			<input type="hidden" id="csrfHeader" value="${_csrf.headerName}"/>

			<p id="aiStatus" class="mt-3 text-[12.5px] text-faint"></p>
		</section>

		<%-- ---------- answer review ---------- --%>
		<section class="mt-4 rounded-xl border border-line bg-card p-6">
			<%-- OUTSIDE BASICS: <details>, note 4 at the top --%>
			<details>
				<summary class="cursor-pointer font-display text-base font-semibold">
					Review my answers
				</summary>

				<c:forEach var="answer" items="${answers}" varStatus="loop">
					<div class="border-b border-line py-5 last:border-b-0">

						<p class="text-[14.5px] font-semibold">
							${loop.count}. <c:out value="${answer.question.questionText}"/>
						</p>

						<p class="mt-2 text-[13.5px] text-muted">
							Your answer: <span class="font-semibold"><c:out value="${answer.selectedAnswer eq '-' ? 'Time expired' : answer.selectedAnswer}"/></span>
						</p>

						<c:choose>
							<c:when test="${answer.correct}">
								<p class="mt-2 text-[13px] font-semibold text-good-text">Correct</p>
							</c:when>
							<c:otherwise>
								<p class="mt-2 text-[13px] font-semibold text-warn-text">Incorrect</p>
								<p class="mt-1.5 text-[13.5px] text-ink">
									Correct answer:
									<span class="font-semibold"><c:out value="${answer.question.correctAnswer}"/></span>
								</p>
								<p class="mt-1.5 text-[13px] text-muted">
									<c:out value="${answer.question.explanation}"/>
								</p>
							</c:otherwise>
						</c:choose>
					</div>
				</c:forEach>
			</details>
		</section>

		<a href="${pageContext.request.contextPath}/student/dashboard"
		   class="mt-6 inline-block rounded-lg bg-brand px-6 py-3 text-[13.5px] font-semibold text-white hover:bg-brand-hover">
			Back to dashboard
		</a>

	</main>

	<%-- FIXED: this was missing, so the Generate button never did anything --%>
	<script src="${pageContext.request.contextPath}/js/assessmentResult.js"></script>
</body>
</html>
