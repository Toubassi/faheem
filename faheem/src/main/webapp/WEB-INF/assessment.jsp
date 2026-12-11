<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${assessmentTitle}"/> | Faheem</title>
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
</head>
<body>
<c:set var="studentSection" value="assessments"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <header class="workspace-title"><h1><c:out value="${assessmentTitle}"/></h1></header>

            <section class="panel" id="assessment-ended" tabindex="-1" ${ended ? '' : 'hidden'}>
                <h2>Assessment ended</h2>
                <p>The 10-second warning expired. This sitting did not earn XP.</p>
                <div class="form-actions">
                    <a class="button" href="<c:url value='${retryPath}'/>">Retry with new questions</a>
                    <a class="button button-outline" href="<c:url value='/student/assessments'/>">All assessments</a>
                </div>
            </section>
    <c:if test="${not ended}">
        <section class="panel" id="assessment-complete" tabindex="-1" hidden>
            <h2>Assessment complete</h2>
            <p id="assessment-score"></p>
            <div class="form-actions">
                <a class="button" id="assessment-results">View detailed results</a>
                <a class="button button-outline" href="<c:url value='/student/assessments'/>">All assessments</a>
            </div>
        </section>
        <div id="active-assessment">
            <p class="panel-note">You have one minute per question. Leaving the assessment or staying inactive for 30 seconds starts a 10-second warning.</p>
            <div class="exam-clock">
                <strong id="assessment-position" aria-live="polite">Question <c:out value="${index + 1}"/> of <c:out value="${questionCount}"/></strong>
                <span id="question-clock" aria-label="Time left"><c:out value="${(questionMillis + 999) div 1000}"/></span>
            </div>
            <p class="notice notice-error" id="assessment-warning" role="alert" hidden>
                Return to the page or resume activity within <strong id="warning-clock">10</strong> seconds.
            </p>
            <p class="notice notice-error" id="assessment-connection" role="alert" hidden>Connection interrupted. Keep this page open and try again.</p>
            <section class="panel">
                <h2 id="assessment-question" tabindex="-1"><c:out value="${question.questionText}"/></h2>
                <form id="timed-assessment" class="stack-form" method="post"
                      action="<c:url value='/student/assessment/session/${submissionToken}/answer'/>"
                      data-presence="<c:url value='/student/assessment/session/${submissionToken}/presence'/>"
                      data-state="<c:url value='/student/assessment/session/${submissionToken}/state'/>"
                      data-results="<c:url value='/student/assessment'/>"
                      data-csrf-header="${_csrf.headerName}"
                      data-question-ms="${questionMillis}" data-warning-ms="${warningMillis}">
                    <input id="exam-csrf" type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <input type="hidden" name="index" value="${index}">
                    <fieldset class="assignment-list">
                        <legend>Choose an answer</legend>
                        <label><input type="radio" name="answer" value="A" required><span><c:out value="${question.optionA}"/></span></label>
                        <label><input type="radio" name="answer" value="B"><span><c:out value="${question.optionB}"/></span></label>
                        <label><input type="radio" name="answer" value="C"><span><c:out value="${question.optionC}"/></span></label>
                        <label><input type="radio" name="answer" value="D"><span><c:out value="${question.optionD}"/></span></label>
                    </fieldset>
                    <button type="submit" class="button"><c:out value="${index + 1 eq questionCount ? 'Finish assessment' : 'Next question'}"/></button>
                </form>
            </section>
        </div>
    </c:if>
</main>
<script src="<c:url value='/js/timed-assessment.js'/>" defer></script>
</body>
</html>
