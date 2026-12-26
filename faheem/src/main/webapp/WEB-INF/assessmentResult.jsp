<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	One try's result: the teacher's review state, the score, the XP,
	AI feedback and every answer next to the right one.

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
    <title>Assessment results - Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">

	<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>

	<main class="mx-auto max-w-5xl px-4 py-6 sm:px-6">

		<a href="<c:url value='/student/assessments'/>" class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover"><span aria-hidden="true">&larr;</span> Assessments</a>
		<p class="mt-3 text-[14px] font-bold uppercase tracking-[.12em] text-brand">
			<c:out value="${attempt.subject.name}"/><c:if test="${not empty attempt.attemptNumber}"> &middot; try ${attempt.attemptNumber}</c:if>
		</p>
		<h1 class="mt-1 font-fun text-[2rem] font-extrabold leading-tight"><c:out value="${attempt.title}"/></h1>
		<p class="mt-1 text-[15px] text-faint">Sent on <c:out value="${attempt.completedDay}"/></p>

		<%-- The teacher's review: orange while waiting, then green or red. --%>
		<c:choose>
			<c:when test="${attempt.waitingForReview}">
				<p class="mt-4 rounded-2xl border-2 border-xp bg-xp-tint px-4 py-3 font-semibold text-xp-text" role="status"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-hourglass"></use></svg></span> Waiting for review. Your teacher will mark it Passed or ask for a retake.</p>
			</c:when>
			<c:when test="${attempt.passed}">
				<p class="mt-4 rounded-2xl border-2 border-good-border bg-good-tint px-4 py-3 font-semibold text-good-text" role="status"><span aria-hidden="true">&#x2714;</span> Passed! Your teacher checked it and the XP is yours.</p>
			</c:when>
			<c:when test="${attempt.retake}">
				<div class="mt-4 flex flex-wrap items-center gap-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="status">
					<span class="flex-1"><span aria-hidden="true">&#x21BB;</span> Retake. Your teacher wants you to try once more. Look at your answers below first.</span>
					<c:if test="${not empty attempt.assessment}">
						<a class="inline-flex min-h-[2.75rem] items-center rounded-full bg-brand px-5 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white" href="<c:url value='/student/assessments/${attempt.assessment.id}'/>">Start retake</a>
					</c:if>
				</div>
			</c:when>
		</c:choose>

		<%-- ---------- overall score ---------- --%>
		<section class="mt-6 rounded-3xl border-2 border-line bg-card p-7 shadow-[0_6px_0_var(--line)]">
			<div class="flex flex-col items-center gap-7 md:flex-row">
				<%-- OUTSIDE BASICS: conic-gradient, note 2 at the top --%>
				<div class="flex h-36 w-36 shrink-0 items-center justify-center rounded-full"
				     style="background: conic-gradient(var(${attempt.score >= 80 ? '--teal' : attempt.score >= 60 ? '--amber' : '--danger'}) ${attempt.score}%, var(--line) 0);">
					<div class="flex h-[7.5rem] w-[7.5rem] flex-col items-center justify-center rounded-full bg-card">
						<span class="font-fun text-[36px] font-extrabold leading-none">${attempt.score}%</span>
						<span class="mt-1 text-[14px] font-semibold uppercase tracking-wide text-faint">score</span>
					</div>
				</div>
				<div class="text-center md:text-left">
					<h2 class="font-fun text-2xl font-bold">
						<c:choose>
							<c:when test="${attempt.waitingForReview}">Thanks for finishing,</c:when>
							<c:when test="${attempt.score >= 80}">Excellent work,</c:when>
							<c:when test="${attempt.score >= 60}">Good work,</c:when>
							<c:otherwise>Keep learning,</c:otherwise>
						</c:choose>
						<c:out value="${attempt.student.firstName}"/>
					</h2>
					<p class="mt-2 text-lg text-muted">You answered ${attempt.correctAnswers} of ${attempt.totalQuestions} questions correctly.</p>
				</div>
			</div>
		</section>

		<%-- ---------- three figures ---------- --%>
		<section class="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-3">
			<div class="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
				<p class="text-[14px] font-semibold uppercase tracking-wide text-faint">XP</p>
				<p class="mt-2 font-fun text-[32px] font-extrabold leading-none text-xp-text">
					<c:choose>
						<c:when test="${attempt.passed}">+${attempt.xpEarned}</c:when>
						<c:when test="${attempt.waitingForReview}">${attempt.xpEarned}</c:when>
						<c:otherwise>0</c:otherwise>
					</c:choose>
				</p>
				<p class="mt-1 text-[14px] text-faint">
					<c:choose>
						<c:when test="${attempt.passed}">Added when your teacher passed it</c:when>
						<c:when test="${attempt.waitingForReview}">Yours when your teacher passes it</c:when>
						<c:otherwise>No XP for this try</c:otherwise>
					</c:choose>
				</p>
			</div>
			<div class="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
				<p class="text-[14px] font-semibold uppercase tracking-wide text-faint">Correct</p>
				<p class="mt-2 font-fun text-[32px] font-extrabold leading-none text-good-text">${attempt.correctAnswers}/${attempt.totalQuestions}</p>
			</div>
			<div class="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)]">
				<p class="text-[14px] font-semibold uppercase tracking-wide text-faint">Incorrect</p>
				<p class="mt-2 font-fun text-[32px] font-extrabold leading-none text-warn-text">${attempt.totalQuestions - attempt.correctAnswers}</p>
			</div>
		</section>

		<%-- ---------- AI feedback ---------- --%>
		<section class="mt-4 rounded-3xl border-2 border-line bg-card p-6 shadow-[0_6px_0_var(--line)]">
			<h2 class="font-fun text-2xl font-bold"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-chat"></use></svg></span> Your feedback</h2>

			<c:choose>
				<c:when test="${attempt.analysisSource == 'GEMINI'}">
					<p class="mt-1.5 text-[15px] text-muted">Generated with Faheem AI.</p>
				</c:when>
				<c:when test="${attempt.generatedFeedback}">
					<p class="mt-1.5 text-[15px] text-muted">Previously saved feedback.</p>
				</c:when>
				<c:otherwise>
					<p class="mt-1.5 text-[15px] text-muted">Based on your score.</p>
				</c:otherwise>
			</c:choose>

			<p id="aiAssessment" class="mt-3 max-w-prose whitespace-pre-line text-[17px] leading-relaxed text-ink"><c:out value="${aiAssessment}"/></p>

			<c:if test="${not attempt.generatedFeedback}">
				<button id="generateAiBtn"
				        data-url="${pageContext.request.contextPath}/student/assessment/${attempt.id}/ai"
				        class="mt-5 inline-flex min-h-[3rem] cursor-pointer items-center gap-2 rounded-full border-0 bg-brand px-6 font-fun text-lg font-bold text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover active:translate-y-1 active:shadow-none disabled:opacity-60">
					<span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-sparkles"></use></svg></span> Get AI feedback
				</button>
			</c:if>

			<%-- OUTSIDE BASICS: the csrf header pair, note 3 at the top --%>
			<input type="hidden" id="csrfToken" value="${_csrf.token}"/>
			<input type="hidden" id="csrfHeader" value="${_csrf.headerName}"/>

			<p id="aiStatus" class="mt-3 text-[14px] text-faint"></p>
		</section>

		<%-- ---------- answer review ---------- --%>
		<section class="mt-4 rounded-3xl border-2 border-line bg-card p-6 shadow-[0_6px_0_var(--line)]">
			<%-- OUTSIDE BASICS: <details>, note 4 at the top --%>
			<%-- The summary is styled as a button; the arrow turns when it opens (group-open:). --%>
			<details class="group">
				<summary class="flex min-h-[3rem] cursor-pointer list-none items-center justify-between gap-3 rounded-2xl border-2 border-brand bg-brand-tint px-5 font-fun text-lg font-bold text-brand shadow-[0_4px_0_var(--brand)] transition hover:bg-card active:translate-y-1 active:shadow-none group-open:mb-2 [&::-webkit-details-marker]:hidden">
					<span><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-search"></use></svg></span> Review my answers</span>
					<span class="grid h-8 w-8 place-items-center rounded-full bg-brand text-white transition-transform group-open:rotate-180" aria-hidden="true">&#x25BE;</span>
				</summary>

				<c:forEach var="answer" items="${answers}" varStatus="loop">
					<div class="border-b border-line py-5 last:border-b-0">

						<p class="text-[17px] font-semibold">
							${loop.count}. <c:out value="${answer.question.questionText}"/>
						</p>

						<c:set var="q" value="${answer.question}"/>
						<c:set var="picked" value="${answer.selectedAnswer eq 'A' ? q.optionA : answer.selectedAnswer eq 'B' ? q.optionB : answer.selectedAnswer eq 'C' ? q.optionC : answer.selectedAnswer eq 'D' ? q.optionD : ''}"/>
						<c:set var="right" value="${q.correctAnswer eq 'A' ? q.optionA : q.correctAnswer eq 'B' ? q.optionB : q.correctAnswer eq 'C' ? q.optionC : q.optionD}"/>
						<p class="mt-2 text-[16px] text-muted">
							Your answer:
							<span class="font-semibold text-ink"><c:choose><c:when test="${empty picked}">No answer</c:when><c:otherwise><c:out value="${answer.selectedAnswer}"/>. <c:out value="${picked}"/></c:otherwise></c:choose></span>
						</p>
						<c:choose>
							<c:when test="${answer.correct}">
								<p class="mt-2 text-[15px] font-bold text-good-text">&#x2714; Correct</p>
							</c:when>
							<c:otherwise>
								<p class="mt-2 text-[15px] font-bold text-warn-text">&#x2716; Incorrect</p>
								<p class="mt-1.5 text-[16px] text-ink">
									Right answer: <span class="font-semibold"><c:out value="${q.correctAnswer}"/>. <c:out value="${right}"/></span>
								</p>
								<c:if test="${not empty q.explanation}">
									<p class="mt-1.5 text-[15px] text-muted"><c:out value="${q.explanation}"/></p>
								</c:if>
							</c:otherwise>
						</c:choose>
					</div>
				</c:forEach>
			</details>
		</section>

		<a href="<c:url value='/student/assessments'/>"
		   class="mt-6 inline-flex min-h-[3rem] items-center gap-2 rounded-full bg-brand px-6 font-fun text-lg font-bold text-white no-underline shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white active:translate-y-1 active:shadow-none">
			<span aria-hidden="true">&larr;</span> Back to Assessments
		</a>

	</main>

	<script src="${pageContext.request.contextPath}/js/assessmentResult.js"></script>
</body>
</html>
