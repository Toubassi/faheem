<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<section class="panel" id="practice-panel" aria-live="polite" tabindex="-1"
         data-xp="${navXp}" data-level="${navLevel}" data-streak="${navStreak}">
    <c:choose>
        <c:when test="${empty topic}">
            <h2>Choose a topic</h2>
            <ul class="classroom-list"><c:forEach var="item" items="${topics}"><li>
                <a href="<c:url value='/student/practice/topic/${item.id}'/>"><c:out value="${item.name}"/></a>
            </li></c:forEach></ul>
            <c:if test="${empty topics}"><p class="panel-note">This subject has no topics yet.</p></c:if>
        </c:when>
        <c:when test="${not empty message}">
            <h2>Practice</h2>
            <p class="notice" role="status"><c:out value="${message}"/></p>
            <a class="button button-outline" data-practice-next
               href="<c:url value='/student/practice/topic/${topic.id}'/>${finished ? '?restart=true' : ''}">Continue practice</a>
        </c:when>
        <c:otherwise>
            <c:if test="${not empty practice}">
                <p class="panel-note">Question <c:out value="${questionNumber}"/> of <c:out value="${questionCount}"/></p>
                <h2 class="practice-question"><c:out value="${practice.text()}"/></h2>
            </c:if>
            <c:if test="${answered}">
                <div class="notice ${correct ? '' : 'notice-error'}" role="status">
                    <strong><c:out value="${correct ? 'Correct!' : 'Keep practicing.'}"/></strong>
                    Correct answer: <c:out value="${practice.choices()[practice.correctIndex()]}"/>
                    <c:if test="${xpEarned gt 0}"> &middot; +<c:out value="${xpEarned}"/> XP</c:if>
                </div>
                <c:if test="${not empty practice.explanation()}"><p><c:out value="${practice.explanation()}"/></p></c:if>
            </c:if>
            <c:choose>
                <c:when test="${finished}">
                    <h2>Practice complete</h2>
                    <p>You answered all <c:out value="${questionCount}"/> questions in this set.</p>
                    <a class="button button-outline" data-practice-next href="<c:url value='/student/practice/topic/${topic.id}'/>?restart=true">Start a new set</a>
                </c:when>
                <c:when test="${answered}">
                    <a class="button" data-practice-next href="<c:url value='/student/practice/topic/${topic.id}'/>">Next question</a>
                </c:when>
                <c:otherwise>
                    <form class="stack-form" method="post" action="<c:url value='/student/practice/topic/${topic.id}'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <input type="hidden" name="token" value="${practiceToken}">
                        <fieldset class="assignment-list">
                            <legend>Choose an answer</legend>
                            <c:forEach var="choice" items="${practice.choices()}" varStatus="option">
                                <label><input type="radio" name="choice" value="${option.index}" required><span><c:out value="${choice}"/></span></label>
                            </c:forEach>
                        </fieldset>
                        <div class="actions"><button class="button" type="submit">Check answer</button></div>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</section>
