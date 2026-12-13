<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Learning Path | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="path"/>
<%@ include file="student-classroom-nav.jspf" %>

<c:set var="pillButton" value="inline-flex min-h-[2.75rem] cursor-pointer items-center justify-center gap-2 rounded-full px-5 font-fun text-[17px] font-bold no-underline transition active:translate-y-0.5"/>
<main class="mx-auto w-[min(100%-1.5rem,56rem)] py-7">
    <header class="flex flex-wrap items-end justify-between gap-4">
        <div>
            <h1 class="font-fun text-[2rem] font-extrabold leading-tight">Your learning path</h1>
            <p class="mt-1 text-[17px] text-muted"><c:choose>
                <c:when test="${not empty path.aiSummary}"><c:out value="${path.aiSummary}"/></c:when>
                <c:otherwise>Choose a subject to see what to study next.</c:otherwise>
            </c:choose></p>
        </div>
        <c:if test="${not empty steps}">
            <span class="inline-flex items-center gap-2 rounded-full border-2 border-line bg-card px-4 py-2 font-fun text-lg font-bold"><span class="h-2.5 w-2.5 rounded-full bg-good" aria-hidden="true"></span><c:out value="${completedSteps}"/> of <c:out value="${steps.size()}"/> pages done</span>
        </c:if>
    </header>
    <c:if test="${not empty status}"><p class="mt-4 rounded-2xl border-2 border-good-border bg-good-tint px-4 py-3 font-semibold text-good-text" role="status"><c:out value="${status}"/></p></c:if>
    <%-- Pops up once after Mark complete, then fades (CSS only, no JS). --%>
    <c:if test="${stepCompleted}"><p class="step-pop" aria-hidden="true">&#x2714; Page complete!</p></c:if>

    <c:if test="${not empty subjects}">
        <nav class="mt-5 flex flex-wrap gap-2" aria-label="Learning path subjects">
            <c:forEach var="subject" items="${subjects}">
                <c:url value="/student/learning-path" var="subjectPath"><c:param name="subjectId" value="${subject.id}"/></c:url>
                <a class="${pillButton} border-2 border-line bg-card text-ink hover:border-brand hover:text-brand aria-[current=page]:border-brand aria-[current=page]:bg-brand aria-[current=page]:text-white" href="<c:out value='${subjectPath}'/>"<c:if test="${selectedSubject.id eq subject.id}"> aria-current="page"</c:if>><c:out value="${subject.name}"/></a>
            </c:forEach>
        </nav>
    </c:if>

    <c:choose>
        <c:when test="${empty steps}">
            <div class="mt-6 rounded-3xl border-2 border-line bg-card p-10 text-center">
                <p class="text-5xl" aria-hidden="true">&#x1F5FA;&#xFE0F;</p>
                <h2 class="mt-3 font-fun text-2xl font-bold">No learning path yet</h2>
                <p class="mt-1 text-[17px] text-muted">Your teacher can assign a learning path for your subject.</p>
            </div>
        </c:when>
        <c:otherwise>
            <%-- The winding map, like a game level map: green checks for done
                 steps, the current step big with "You're here", padlocks on
                 locked ones and a boss quiz chest at the end. Each stop jumps
                 to its card below. js/path-map.js draws the curvy trail
                 between the circles; without it the stops still work. --%>
            <%-- Each stop shifts sideways by --x, making a winding column.
                 With 3 steps or fewer on a tablet or computer, the map runs
                 as a row instead and each stop shifts down by --y, like the
                 mockup, so a short path fills the card. Phones keep the column. --%>
            <c:set var="fewSteps" value="${steps.size() le 3}"/>
            <c:set var="wavy" value="[transform:translateX(calc(var(--wave)*var(--x)))] ${fewSteps ? 'sm:[transform:translateY(calc(var(--wave)*var(--y)))]' : ''}"/>
            <c:set var="offsets" value="${['0','1','1.5','1','0','-1','-1.5','-1']}"/>
            <section class="mt-7 rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6" aria-labelledby="path-map-title">
                <div class="flex flex-wrap items-center justify-between gap-2">
                    <h2 id="path-map-title" class="font-fun text-2xl font-extrabold"><c:out value="${selectedSubject.name}"/> path</h2>
                    <span class="font-bold text-brand"><c:out value="${completedSteps}"/> of <c:out value="${steps.size()}"/> steps</span>
                </div>
                <div class="relative mx-auto mt-4 ${fewSteps ? 'max-w-3xl' : 'max-w-xl'} [--wave:2.8rem] sm:[--wave:6rem]" data-path-map>
                    <svg class="pointer-events-none absolute inset-0 h-full w-full overflow-visible" aria-hidden="true" data-path-trail></svg>
                    <ol class="relative grid gap-7 py-2 ${fewSteps ? 'sm:flex sm:items-start sm:justify-around sm:gap-2 sm:pb-24' : ''}">
                        <c:forEach var="step" items="${steps}" varStatus="order">
                            <c:set var="isNext" value="${not empty nextStep and step.id eq nextStep.id}"/>
                            <c:set var="state" value="${step.completed ? 'done' : (isNext ? 'current' : 'locked')}"/>
                            <li class="flex justify-center ${wavy}" style="--x: ${offsets[order.index % 8]}; --y: ${order.index % 2}">
                                <a class="group flex flex-col items-center gap-1.5 rounded-2xl text-center no-underline" href="#step-${step.id}" data-path-stop="${state}">
                                    <span class="relative grid place-items-center rounded-full border-4 font-fun font-extrabold transition group-hover:scale-105 ${state eq 'done' ? 'h-16 w-16 border-card bg-good text-3xl text-[#0e2c24] shadow-[0_5px_0_var(--teal-text)]' : (state eq 'current' ? 'h-20 w-20 border-brand-pale bg-brand text-4xl text-white shadow-[0_6px_0_var(--brand-hover)] outline-dashed outline-4 outline-offset-[6px] outline-brand-soft' : 'h-16 w-16 border-line bg-canvas text-2xl text-faint')}" data-path-dot>
                                        <c:choose>
                                            <c:when test="${state eq 'done'}"><span aria-hidden="true">&#x2714;</span></c:when>
                                            <c:when test="${state eq 'locked'}"><span aria-hidden="true">&#x1F512;</span></c:when>
                                            <c:otherwise><c:out value="${order.count}"/></c:otherwise>
                                        </c:choose>
                                        <c:if test="${order.count eq goldPackStep and not step.goldClaimed}"><span class="absolute -right-3 -top-3 text-2xl" title="Gold pack on this step" aria-hidden="true">&#x1F381;</span></c:if>
                                    </span>
                                    <span class="${fewSteps ? 'max-w-[7rem]' : 'max-w-[9rem]'} rounded-full bg-card px-2 text-[15px] font-extrabold leading-tight ${state eq 'done' ? 'text-good-text' : (state eq 'current' ? 'text-ink' : 'text-faint')}"><c:out value="${step.topic.name}"/></span>
                                    <c:choose>
                                        <c:when test="${state eq 'current'}"><span class="whitespace-nowrap rounded-full bg-xp px-3 py-0.5 text-sm font-extrabold text-[#2b2008]">You're here</span></c:when>
                                        <c:otherwise><span class="sr-only"><c:out value="${state eq 'done' ? 'Done' : 'Locked'}"/></span></c:otherwise>
                                    </c:choose>
                                </a>
                            </li>
                        </c:forEach>
                        <%-- The boss quiz: the subject test, open once every step is done. --%>
                        <c:set var="allDone" value="${completedSteps eq steps.size()}"/>
                        <li class="flex justify-center ${wavy}" style="--x: ${offsets[steps.size() % 8]}; --y: ${steps.size() % 2}">
                            <c:choose>
                                <c:when test="${allDone}"><c:url value="/student/assessment/start/${selectedSubject.id}" var="bossLink"/></c:when>
                                <c:otherwise><c:set var="bossLink" value="#path-finish"/></c:otherwise>
                            </c:choose>
                            <a class="group flex flex-col items-center gap-1.5 rounded-2xl text-center no-underline" href="<c:out value='${bossLink}'/>" data-path-stop="boss">
                                <span class="grid h-16 w-20 place-items-center transition group-hover:scale-105 ${allDone ? '' : 'opacity-60 grayscale'}" data-path-dot>
                                    <svg width="64" height="52" viewBox="0 0 64 52" aria-hidden="true"><rect x="2" y="16" width="60" height="34" rx="7" fill="#C98E12"/><path d="M2 20a30 18 0 0 1 60 0z" fill="#FFC43D"/><rect x="26" y="14" width="12" height="15" rx="2" fill="#2B2008"/></svg>
                                </span>
                                <span class="rounded-full bg-card px-2 text-[15px] font-extrabold text-xp-text">Boss quiz</span>
                                <span class="rounded-full bg-card px-2 text-sm font-semibold text-muted"><c:out value="${allDone ? 'Ready! Tap to start' : 'Finish every step first'}"/></span>
                            </a>
                        </li>
                    </ol>
                </div>
            </section>

            <%-- The page cards: pages as stops on a trail. The trail starts at
                 the first circle and runs down to the finish flag. Done pages
                 are green, the first unfinished one is "You are here", and the
                 ones after it stay locked until the ones before are done. --%>
            <ol class="mt-7 grid">
                <c:forEach var="step" items="${steps}" varStatus="order">
                    <c:set var="isNext" value="${not empty nextStep and step.id eq nextStep.id}"/>
                    <c:if test="${isNext}"><c:set var="currentName" value="${pageNames[order.index]}"/></c:if>
                    <c:set var="state" value="${step.completed ? 'done' : (isNext ? 'current' : 'locked')}"/>
                    <c:set var="percent" value="${step.completed ? 100 : (empty percentDone[step.topic.id] ? 0 : percentDone[step.topic.id])}"/>
                    <li id="step-${step.id}" class="relative grid scroll-mt-24 grid-cols-[3.5rem_minmax(0,1fr)] gap-4 pb-6">
                        <%-- The trail: from the middle of this circle down to the next one. --%>
                        <span class="absolute bottom-0 left-[1.625rem] top-7 w-1.5 rounded-full ${step.completed ? 'bg-good' : 'bg-line'}" aria-hidden="true"></span>
                        <span class="relative z-10 grid h-14 w-14 place-items-center rounded-full border-4 font-fun text-2xl font-extrabold ${state eq 'done' ? 'border-good bg-good text-white' : (state eq 'current' ? 'border-brand bg-brand text-white ring-8 ring-brand-tint' : 'border-line bg-card text-faint')}" aria-hidden="true"><c:choose>
                            <c:when test="${state eq 'done'}">&#x2714;</c:when>
                            <c:when test="${state eq 'locked'}">&#x1F512;</c:when>
                            <c:otherwise><c:out value="${order.count}"/></c:otherwise>
                        </c:choose></span>
                        <section class="rounded-3xl border-2 bg-card p-5 ${state eq 'current' ? 'border-brand shadow-[0_6px_0_var(--brand-lavender)]' : 'border-line shadow-[0_6px_0_var(--line)]'} ${state eq 'locked' ? 'opacity-75' : ''}">
                            <p class="flex flex-wrap items-center gap-2 text-sm font-bold uppercase tracking-wider ${state eq 'done' ? 'text-good-text' : (state eq 'current' ? 'text-brand' : 'text-faint')}">
                                <span><c:out value="${pageNames[order.index]}"/> &middot; <c:choose>
                                    <c:when test="${state eq 'done'}">Done</c:when>
                                    <c:when test="${state eq 'current'}">You are here</c:when>
                                    <c:otherwise>Locked</c:otherwise>
                                </c:choose></span>
                                <%-- How much of this page's practice set is answered. --%>
                                <span class="rounded-full bg-canvas px-2.5 py-0.5 normal-case tracking-normal text-muted"><c:out value="${percent}"/>% completed</span>
                            </p>
                            <h2 class="mt-1 font-fun text-2xl font-bold leading-tight"><c:out value="${step.topic.name}"/></h2>
                            <div class="mt-2 h-2 overflow-hidden rounded-full bg-canvas" aria-hidden="true"><div class="h-full rounded-full ${step.completed ? 'bg-good' : 'bg-brand'}" style="width: ${percent}%"></div></div>
                            <c:choose>
                                <c:when test="${state eq 'locked'}">
                                    <p class="mt-3 text-[17px] text-muted">Finish <strong class="text-ink"><c:out value="${currentName}"/></strong> to unlock this one.</p>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${state eq 'current'}">
                                        <c:if test="${not empty step.recommendation}"><p class="mt-3 text-[17px] text-muted"><c:out value="${step.recommendation}"/></p></c:if>
                                        <c:if test="${not empty step.topic.description}"><p class="mt-2 text-[17px] text-muted"><c:out value="${step.topic.description}"/></p></c:if>
                                    </c:if>
                                    <form class="mt-4 flex flex-wrap items-center gap-3" method="post" action="<c:url value='/student/learning-path/${selectedSubject.id}/steps/${step.id}'/>">
                                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                        <input type="hidden" name="completed" value="${not step.completed}">
                                        <a class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover hover:text-white active:shadow-none" href="<c:url value='/student/practice/topic/${step.topic.id}'/>">Practice <span aria-hidden="true">&rarr;</span></a>
                                        <c:choose>
                                            <c:when test="${step.completed}"><button class="${pillButton} border-2 border-line bg-card text-muted hover:border-brand hover:text-brand" type="submit">Mark not done</button></c:when>
                                            <c:otherwise><button class="${pillButton} border-2 border-good bg-good-tint text-good-text hover:bg-good hover:text-white" type="submit">Mark complete</button></c:otherwise>
                                        </c:choose>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                            <%-- The gold pack hidden on the third page. --%>
                            <c:if test="${order.count eq goldPackStep}">
                                <div class="mt-4 flex flex-wrap items-center gap-3 rounded-2xl border-2 border-dashed border-xp bg-xp-tint p-3">
                                    <span class="text-3xl" aria-hidden="true"><c:out value="${step.goldClaimed ? '&#x1F4B0;' : '&#x1F381;'}" escapeXml="false"/></span>
                                    <c:choose>
                                        <c:when test="${step.goldClaimed}"><p class="flex-1 font-semibold text-xp-text">Gold pack collected: +<c:out value="${goldPack}"/> gold</p></c:when>
                                        <c:when test="${step.completed}">
                                            <p class="flex-1 font-semibold text-xp-text">A pack of <c:out value="${goldPack}"/> gold is waiting!</p>
                                            <form method="post" action="<c:url value='/student/learning-path/${selectedSubject.id}/steps/${step.id}/gold'/>">
                                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                                <button class="${pillButton} bg-xp text-[#3b2300] shadow-[0_4px_0_var(--amber-text)] hover:brightness-105 active:shadow-none" type="submit">Open gold pack</button>
                                            </form>
                                        </c:when>
                                        <c:otherwise><p class="flex-1 font-semibold text-xp-text">Finish this page to open a pack of <c:out value="${goldPack}"/> gold.</p></c:otherwise>
                                    </c:choose>
                                </div>
                            </c:if>
                        </section>
                    </li>
                </c:forEach>
                <li id="path-finish" class="grid scroll-mt-24 grid-cols-[3.5rem_minmax(0,1fr)] items-center gap-4">
                    <span class="grid h-14 w-14 place-items-center rounded-full border-4 border-xp bg-card text-2xl" aria-hidden="true">&#x1F3C1;</span>
                    <p class="font-fun text-xl font-bold"><c:choose>
                        <c:when test="${completedSteps eq steps.size()}">Path complete. Well done!</c:when>
                        <c:otherwise>Finish line</c:otherwise>
                    </c:choose></p>
                </li>
            </ol>
        </c:otherwise>
    </c:choose>
</main>
<script src="<c:url value='/js/path-map.js'/>" defer></script>
</body>
</html>
