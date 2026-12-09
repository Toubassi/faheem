<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Assessment Results - Faheem</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>

<body class="min-h-screen bg-slate-900 text-slate-100">
    <!-- Navigation -->
    <nav class="border-b border-slate-700 bg-slate-800">
        <div class="max-w-5xl mx-auto px-6 py-4
                    flex justify-between items-center">
            <h1 class="text-2xl font-bold text-sky-400">
                Faheem.
            </h1>
            <a href="${pageContext.request.contextPath}/student/dashboard"
               class="text-sm text-slate-300 hover:text-white">
                Dashboard
            </a>
        </div>
    </nav>

    <main class="max-w-5xl mx-auto px-4 py-10">
        <!-- Page heading -->
        <div class="mb-8">
            <p class="text-sm text-sky-400 mb-2">
                <c:out value="${attempt.subject.name}"/>
                / Assessment Results
            </p>
            <h1 class="text-3xl font-bold mb-2">
                Assessment Completed!
            </h1>
            <p class="text-slate-400">
                Discover your strengths and what to improve.
            </p>
        </div>


        <!-- Overall score -->
        <section class="bg-slate-800 rounded-2xl p-8 mb-6">
            <div class="flex flex-col md:flex-row
                        items-center gap-8">
                <div class="w-36 h-36 rounded-full
                            flex items-center justify-center
                            shrink-0"

                     style="background: conic-gradient(
                         #38bdf8 ${attempt.score}%,
                         #334155 0);">

                    <div class="w-32 h-32 rounded-full
                                bg-slate-800 flex flex-col
                                justify-center items-center">

                        <span class="text-4xl font-bold">
                            ${attempt.score}%
                        </span>
                        <span class="text-sm text-slate-400">
                            Overall Score
                        </span>
                    </div>
                </div>

                <div class="text-center md:text-left">

                    <h2 class="text-2xl font-semibold mb-2">

                        <c:choose>
                            <c:when test="${attempt.score >= 80}">
                                Excellent work,
                            </c:when>
                            <c:when test="${attempt.score >= 60}">
                                Good work,
                            </c:when>
                            <c:otherwise>
                                Keep learning,
                            </c:otherwise>
                        </c:choose>
                        <c:out value="${attempt.student.firstName}"/>!
                    </h2>

                    <p class="text-slate-400">
                        You answered ${attempt.correctAnswers}
                        out of ${attempt.totalQuestions}
                        questions correctly.
                    </p>
                </div>
            </div>
        </section>

        <!-- Statistics -->
        <section class="grid grid-cols-1 sm:grid-cols-3
                        gap-4 mb-6">
            <!-- XP -->
            <div class="bg-slate-800 rounded-xl p-6">
                <p class="text-slate-400 mb-2">
                    XP Earned
                </p>
                <p class="text-3xl font-bold text-amber-400">
                    +${attempt.xpEarned} XP
                </p>
            </div>

            <!-- Correct answers -->
            <div class="bg-slate-800 rounded-xl p-6">
                <p class="text-slate-400 mb-2">
                    Correct Answers
                </p>
                <p class="text-3xl font-bold text-emerald-400">
                    ${attempt.correctAnswers}/${attempt.totalQuestions}
                </p>
            </div>

            <!-- Incorrect answers -->
            <div class="bg-slate-800 rounded-xl p-6">

                <p class="text-slate-400 mb-2">
                    Incorrect Answers
                </p>
                <p class="text-3xl font-bold text-rose-400">
                    ${attempt.totalQuestions - attempt.correctAnswers}
                </p>
            </div>
        </section>

        <!-- Performance by topic -->
        <section class="bg-slate-800 rounded-2xl p-6 mb-6">
            <h2 class="text-xl font-semibold mb-2">
                Performance by Topic
            </h2>
            <p class="text-slate-400 text-sm mb-6">
                See how you performed in each topic.
            </p>
            <c:if test="${empty performances}">
                <p class="text-slate-400">
                    No topic results available.
                </p>
            </c:if>
            <c:forEach var="topic" items="${performances}">
                <!-- Determine progress bar color -->
                <c:choose>
                    <c:when test="${topic.percentage >= 80}">
                        <c:set var="barColor" value="bg-emerald-400"/>
                        <c:set var="textColor" value="text-emerald-400"/>
                    </c:when>

                    <c:when test="${topic.percentage >= 60}">
                        <c:set var="barColor" value="bg-amber-400"/>
                        <c:set var="textColor" value="text-amber-400"/>
                    </c:when>

                    <c:otherwise>
                        <c:set var="barColor" value="bg-rose-400"/>
                        <c:set var="textColor" value="text-rose-400"/>
                    </c:otherwise>
                </c:choose>

                <div class="mb-6">
                    <div class="flex justify-between mb-2">
                        <span class="font-medium">
                            <c:out value="${topic.topicName}"/>
                        </span>
                        <span class="${textColor} font-semibold">
                            ${topic.percentage}%
                        </span>
                    </div>

                    <div class="w-full bg-slate-700 rounded-full h-2.5">

                        <div class="${barColor} h-2.5 rounded-full"
                             role="progressbar"
                             aria-label="Topic performance"
                             aria-valuenow="${topic.percentage}"
                             aria-valuemin="0"
                             aria-valuemax="100"
                             style="width: ${topic.percentage}%">
                        </div>
                    </div>

                    <div class="flex justify-between text-sm mt-2">
                        <span class="text-slate-400">
                            ${topic.correctAnswers} of
                            ${topic.totalQuestions} correct
                        </span>
                        <span class="${textColor}">
                            ${topic.status}
                        </span>
                    </div>
                </div>
            </c:forEach>
        </section>

        <!-- AI Assessment -->
        <section class="bg-slate-800 rounded-2xl p-6 mb-6 border-l-4 border-sky-400">
            <h2 class="text-xl font-semibold text-sky-400 mb-2">
                Your Assessment Feedback
            </h2>
            <c:choose>
                <c:when test="${attempt.analysisSource == 'GEMINI'}">
                    <p class="text-slate-400 text-sm mb-4">
                        Personalized feedback powered by Gemini
                    </p>
                </c:when>
                <c:otherwise>
                    <p class="text-slate-400 text-sm mb-4">
                        Feedback based on your topic scores
                    </p>
                </c:otherwise>
            </c:choose>
            <p id="aiAssessment"
               class="text-slate-300 leading-relaxed whitespace-pre-line">
                <c:out value="${aiAssessment}"/>
            </p>
            <c:if test="${attempt.analysisSource != 'GEMINI'}">

    <button id="generateAiBtn"

            data-url="${pageContext.request.contextPath}/student/assessment/${attempt.id}/ai"

            class="mt-5 bg-sky-400 hover:bg-sky-300
                   text-slate-900 font-semibold
                   px-4 py-2 rounded-lg">

        Generate AI Assessment

    </button>

</c:if>

<input type="hidden"
       id="csrfToken"
       value="${_csrf.token}"/>

<input type="hidden"
       id="csrfHeader"
       value="${_csrf.headerName}"/>

<p id="aiStatus" class="text-sm text-slate-400 mt-3"></p>
        </section>

        <!-- Review answers -->
        <section class="bg-slate-800 rounded-2xl p-6 mb-6">
            <details>
                <summary class="text-xl font-semibold cursor-pointer">
                    Review My Answers
                </summary>
                <c:forEach var="answer" items="${answers}" varStatus="loop">
                    <div class="border-b border-slate-700 py-5">
                        <p class="font-medium mb-3">
                            ${loop.count}.
                            <c:out value="${answer.question.questionText}"/>
                        </p>
                        <p class="text-slate-400 mb-2">
                            Your answer:
                            <c:out value="${answer.selectedAnswer}"/>
                        </p>
                        <c:choose>
                            <c:when test="${answer.correct}">
                                <p class="text-emerald-400">
                                    Correct
                                </p>
                            </c:when>
                            <c:otherwise>
                                <p class="text-rose-400 mb-2">
                                    Incorrect
                                </p>
                                <p class="text-slate-300 mb-2">
                                    Correct answer:
                                    <c:out value="${answer.question.correctAnswer}"/>
                                </p>
                                <p class="text-slate-400 text-sm">
                                    <c:out value="${answer.question.explanation}"/>
                                </p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </details>
        </section>

        <!-- Navigation button -->
        <a href="${pageContext.request.contextPath}/student/dashboard"
           class="inline-block bg-sky-400 hover:bg-sky-300
                  text-slate-900 font-semibold px-6 py-3
                  rounded-lg">
            Back to Dashboard
        </a>
    </main>
</body>
</html>
