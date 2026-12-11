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
        <p class="panel-note">Review the questions, choices, and answer key before publishing.</p>
        <form method="post" action="<c:url value='/teacher/assessments/${assessment.id}/publish'/>">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
    </c:if>
    <ol class="review-questions">
        <c:forEach var="item" items="${assessment.questions}" varStatus="step">
            <li class="panel">
                <c:choose>
                <c:when test="${assessment.published}">
                <h2><c:out value="${item.questionText}"/></h2>
                <ol type="A"><li><c:out value="${item.optionA}"/></li><li><c:out value="${item.optionB}"/></li>
                    <li><c:out value="${item.optionC}"/></li><li><c:out value="${item.optionD}"/></li></ol>
                <p><strong>Correct answer: <c:out value="${item.correctAnswer}"/></strong></p>
                <p class="panel-note"><c:out value="${item.explanation}"/></p>
                </c:when>
                <c:otherwise>
                    <c:set var="row" value="${submittedRows[step.index]}"/>
                    <c:set var="correct" value="${row == null ? item.correctAnswer : row.correct()}"/>
                    <h2>Question <c:out value="${step.count}"/></h2>
                    <div class="stack-form">
                        <div class="field"><label>Prompt<textarea name="question" rows="2" required maxlength="500"><c:out value="${row == null ? item.questionText : row.question()}"/></textarea></label></div>
                        <div class="option-grid">
                            <div class="field"><label>Choice A<input name="a" required maxlength="200" value="<c:out value='${row == null ? item.optionA : row.a()}'/>"></label></div>
                            <div class="field"><label>Choice B<input name="b" required maxlength="200" value="<c:out value='${row == null ? item.optionB : row.b()}'/>"></label></div>
                            <div class="field"><label>Choice C<input name="c" required maxlength="200" value="<c:out value='${row == null ? item.optionC : row.c()}'/>"></label></div>
                            <div class="field"><label>Choice D<input name="d" required maxlength="200" value="<c:out value='${row == null ? item.optionD : row.d()}'/>"></label></div>
                        </div>
                        <div class="field"><label>Correct answer<select name="correct" required>
                            <option value="">Choose the correct answer</option>
                            <c:forTokens var="letter" items="A,B,C,D" delims=",">
                                <option value="${letter}" ${letter eq correct ? 'selected' : ''}><c:out value="${letter}"/></option>
                            </c:forTokens>
                        </select></label></div>
                        <div class="field"><label>Explanation (optional)<textarea name="explanation" rows="2" maxlength="1000"><c:out value="${row == null ? item.explanation : row.explanation()}"/></textarea></label></div>
                    </div>
                </c:otherwise>
                </c:choose>
            </li>
        </c:forEach>
    </ol>
    <c:if test="${not assessment.published}">
            <div class="stack-form">
                <label><input type="checkbox" name="confirmed" value="true"> I reviewed the questions and correct answers.</label>
                <div class="form-actions">
                    <button class="button button-outline" type="submit">Save draft</button>
                    <button class="button" type="submit" name="publish" value="true">Confirm and publish</button>
                </div>
            </div>
        </form>
    </c:if>
</main>
</body>
</html>
