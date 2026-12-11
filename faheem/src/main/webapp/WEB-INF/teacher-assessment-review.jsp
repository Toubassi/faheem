<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Review assessment | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace compact-workspace">
    <header class="workspace-title">
        <a href="<c:url value='/teacher/assessments/subject/${assessment.subject.id}'/>">Back to assessments</a>
        <h1><c:out value="${assessment.title}"/></h1>
        <p><c:out value="${assessment.published ? 'Published' : 'AI draft'}"/></p>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${not empty assessment.curriculumSummary}">
        <section class="panel"><h2>Curriculum analysis</h2><p><c:out value="${assessment.curriculumSummary}"/></p></section>
    </c:if>
    <c:if test="${not assessment.published}">
        <p class="panel-note">Check each question’s choices, correct answer, and explanation before publishing.</p>
        <form method="post" action="<c:url value='/teacher/assessments/${assessment.id}/publish'/>">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    </c:if>
    <ol class="review-questions">
        <c:forEach var="item" items="${assessment.questions}" varStatus="step">
            <li class="panel">
                <h2><c:out value="${item.questionText}"/></h2>
                <c:choose>
                    <c:when test="${assessment.published}">
                        <ol type="A"><li><c:out value="${item.optionA}"/></li><li><c:out value="${item.optionB}"/></li>
                            <li><c:out value="${item.optionC}"/></li><li><c:out value="${item.optionD}"/></li></ol>
                        <p><strong>Correct answer: <c:out value="${item.correctAnswer}"/></strong></p>
                        <p class="panel-note"><c:out value="${item.explanation}"/></p>
                    </c:when>
                    <c:otherwise>
                        <c:set var="answers" value="${submittedAnswers[step.index]}"/>
                        <c:set var="correct" value="${answers == null ? item.correctAnswer : answers.correct()}"/>
                        <div class="stack-form">
                            <div class="option-grid">
                                <div class="field"><label>Choice A<input name="a" required maxlength="200" value="<c:out value='${answers == null ? item.optionA : answers.a()}'/>"></label></div>
                                <div class="field"><label>Choice B<input name="b" required maxlength="200" value="<c:out value='${answers == null ? item.optionB : answers.b()}'/>"></label></div>
                                <div class="field"><label>Choice C<input name="c" required maxlength="200" value="<c:out value='${answers == null ? item.optionC : answers.c()}'/>"></label></div>
                                <div class="field"><label>Choice D<input name="d" required maxlength="200" value="<c:out value='${answers == null ? item.optionD : answers.d()}'/>"></label></div>
                            </div>
                            <div class="field"><label>Correct answer<select name="correct" required>
                                <option value="">Choose the correct answer</option>
                                <c:forTokens var="letter" items="A,B,C,D" delims=",">
                                    <option value="${letter}" ${letter eq correct ? 'selected' : ''}><c:out value="${letter}"/></option>
                                </c:forTokens>
                            </select></label></div>
                            <div class="field"><label>Explanation (optional)<textarea name="explanation" rows="2" maxlength="1000"><c:out value="${answers == null ? item.explanation : answers.explanation()}"/></textarea></label></div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </li>
        </c:forEach>
    </ol>
    <c:if test="${not assessment.published}">
            <div class="stack-form">
                <label><input type="checkbox" name="confirmed" value="true" required> I reviewed the choices and correct answers.</label>
                <div><button class="button" type="submit">Confirm and publish</button></div>
            </div>
        </form>
    </c:if>
</main>
</body>
</html>
