<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- The practice card. student-practice.js swaps it in place after each
     answer, so the page does not reload between questions. --%>
<%-- Keeps ?from=subjects on every link and form, so the set stays on the Subjects tab. --%>
<c:set var="fromQuery" value="${param.from == 'subjects' or empty topic ? 'from=subjects' : ''}"/>
<c:set var="pillButton" value="inline-flex min-h-[3rem] cursor-pointer items-center justify-center gap-2 rounded-full px-6 font-fun text-lg font-bold no-underline transition active:translate-y-1 active:shadow-none"/>
<section class="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] outline-none sm:p-7" id="practice-panel" aria-live="polite" tabindex="-1"
         data-xp="${navXp}" data-level="${navLevel}" data-streak="${navStreak}">
    <c:choose>
        <c:when test="${empty topic}">
            <h2 class="font-fun text-2xl font-bold">Choose a topic</h2>
            <ul class="mt-4 grid gap-2.5">
                <c:forEach var="item" items="${topics}">
                    <li><a class="flex min-h-[3.5rem] items-center justify-between gap-3 rounded-2xl border-2 border-line bg-canvas px-4 font-semibold text-ink no-underline transition hover:-translate-y-0.5 hover:border-brand hover:text-brand" href="<c:url value='/student/practice/topic/${item.id}'/>?from=subjects"><c:out value="${item.name}"/> <span aria-hidden="true">&rarr;</span></a></li>
                </c:forEach>
            </ul>
            <c:if test="${empty topics}"><p class="mt-2 text-[17px] text-muted">This subject has no topics yet.</p></c:if>
        </c:when>
        <c:when test="${not empty message}">
            <h2 class="font-fun text-2xl font-bold">Practice</h2>
            <p class="mt-3 rounded-2xl bg-brand-tint px-4 py-3 font-semibold text-brand" role="status"><c:out value="${message}"/></p>
            <a class="${pillButton} mt-4 bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white" data-practice-next
               href="<c:url value='/student/practice/topic/${topic.id}'/>?restart=${finished}&amp;${fromQuery}">Continue practice</a>
        </c:when>
        <c:when test="${finished and not empty results}">
            <%-- The end of the set: every answer next to the right one. The
                 student can tick any question they think is wrong and send it
                 to the teacher (Review), or just Continue. Both go back to the
                 learning path. --%>
            <p class="text-sm font-bold uppercase tracking-widest text-faint">Set complete</p>
            <h2 class="mt-1 font-fun text-3xl font-extrabold"><span aria-hidden="true">&#x1F389;</span> You got <c:out value="${rightCount}"/> of <c:out value="${questionCount}"/> right!</h2>
            <c:if test="${answered}">
                <p class="mt-2 font-semibold ${correct ? 'text-good-text' : 'text-warn-text'}"><c:out value="${correct ? 'Last one correct!' : 'Last one: not quite.'}"/><c:if test="${xpEarned gt 0}"> +<c:out value="${xpEarned}"/> XP</c:if></p>
            </c:if>
            <form class="mt-5" method="post" action="<c:url value='/student/practice/topic/${topic.id}/finish'/>?${fromQuery}" data-practice-plain>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <ol class="grid gap-3">
                    <c:forEach var="result" items="${results}" varStatus="row">
                        <li class="rounded-2xl border-2 p-4 ${result.correct() ? 'border-good-border bg-good-tint' : 'border-warn-border bg-warn-tint'}">
                            <p class="font-semibold"><span class="mr-1" aria-hidden="true"><c:out value="${result.correct() ? '&#x2705;' : '&#x274C;'}" escapeXml="false"/></span><c:out value="${row.count}"/>. <c:out value="${result.question()}"/></p>
                            <p class="mt-1 text-[15px]">Your answer: <strong><c:out value="${result.answer()}"/></strong><c:if test="${not result.correct()}"> &middot; Right answer: <strong><c:out value="${result.correctAnswer()}"/></strong></c:if></p>
                            <label class="mt-2 inline-flex cursor-pointer items-center gap-2 text-[15px] font-semibold text-muted">
                                <input class="h-5 w-5 cursor-pointer accent-[var(--brand)]" type="checkbox" name="report" value="${row.index}">
                                I think this question has a mistake
                            </label>
                        </li>
                    </c:forEach>
                </ol>
                <div class="mt-5 flex flex-wrap gap-3">
                    <button class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit" name="action" value="continue">Continue <span aria-hidden="true">&rarr;</span></button>
                    <button class="${pillButton} border-2 border-brand bg-card text-brand hover:bg-brand-tint" type="submit" name="action" value="review"><span aria-hidden="true">&#x1F6A9;</span> Send for review</button>
                </div>
            </form>
        </c:when>
        <c:otherwise>
            <c:if test="${not empty practice}">
                <div class="flex items-center justify-between gap-3">
                    <p class="text-sm font-bold uppercase tracking-widest text-faint">Question <c:out value="${questionNumber}"/> of <c:out value="${questionCount}"/></p>
                    <div class="h-2.5 w-32 overflow-hidden rounded-full bg-canvas" aria-hidden="true"><div class="h-full rounded-full bg-brand" style="width: ${questionNumber * 100 / questionCount}%"></div></div>
                </div>
                <h2 class="mt-3 font-fun text-2xl font-bold leading-snug"><c:out value="${practice.text()}"/></h2>
            </c:if>
            <c:choose>
                <c:when test="${answered}">
                    <div class="mt-4 rounded-2xl border-2 px-4 py-3 ${correct ? 'border-good-border bg-good-tint text-good-text' : 'border-warn-border bg-warn-tint text-warn-text'}" role="status">
                        <strong class="font-fun text-xl"><c:out value="${correct ? 'Correct!' : 'Keep practicing.'}"/></strong>
                        Right answer: <strong><c:out value="${practice.choices()[practice.correctIndex()]}"/></strong>
                        <c:if test="${xpEarned gt 0}"> &middot; +<c:out value="${xpEarned}"/> XP</c:if>
                    </div>
                    <c:if test="${not empty practice.explanation()}"><p class="mt-3 text-[17px] text-muted"><c:out value="${practice.explanation()}"/></p></c:if>
                    <a class="${pillButton} mt-5 bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white" data-practice-next href="<c:url value='/student/practice/topic/${topic.id}'/>?${fromQuery}">Next question <span aria-hidden="true">&rarr;</span></a>
                </c:when>
                <c:otherwise>
                    <form class="mt-5" method="post" action="<c:url value='/student/practice/topic/${topic.id}'/>?${fromQuery}">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <input type="hidden" name="token" value="${practiceToken}">
                        <fieldset class="m-0 min-w-0 border-0 p-0">
                            <legend class="sr-only">Choose an answer</legend>
                            <%-- Four coloured answer tiles, like a quiz game. Tap one, then Check answer. --%>
                            <div class="grid gap-3 sm:grid-cols-2">
                                <c:forEach var="choice" items="${practice.choices()}" varStatus="option">
                                    <label class="block cursor-pointer">
                                        <input class="peer sr-only" type="radio" name="choice" value="${option.index}" required>
                                        <span class="answer-tile answer-${option.index % 4} flex min-h-[5rem] items-center gap-3 rounded-2xl px-5 py-4 text-lg font-bold shadow-[0_5px_0_rgba(0,0,0,.25)] transition hover:brightness-110 peer-checked:ring-4 peer-checked:ring-ink peer-checked:ring-offset-2 peer-checked:ring-offset-card peer-focus-visible:ring-4 peer-focus-visible:ring-brand"><c:out value="${choice}"/></span>
                                    </label>
                                </c:forEach>
                            </div>
                        </fieldset>
                        <button class="${pillButton} mt-5 bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit">Check answer</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </c:otherwise>
    </c:choose>
</section>
