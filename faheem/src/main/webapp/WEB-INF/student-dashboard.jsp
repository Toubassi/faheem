<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Student dashboard | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="dashboard"/>
<%@ include file="student-classroom-nav.jspf" %>

<%-- The student's home page: "what do I do now?" first. The teacher's
     read-only view of a student is teacher-student-progress.jsp. --%>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-4 shadow-[0_6px_0_var(--line)] sm:p-5"/>
<main class="mx-auto grid w-[min(100%-1.5rem,80rem)] gap-5 py-5">

    <%-- Greeting and the bar to the next level. It shows once per sign-in
         and fades away after 30 seconds (js/level-card.js); the XP stays on
         the gold ring around the profile picture. --%>
    <section class="${card} flex flex-wrap items-center gap-5 transition-opacity duration-1000" aria-label="Your level" data-level-card<c:if test="${not showLevelCard}"> hidden</c:if>>
        <span class="grid h-20 w-20 shrink-0 place-items-center rounded-full bg-xp font-fun text-3xl font-extrabold leading-none text-[#3b2300] shadow-[inset_0_-5px_0_rgba(0,0,0,.15)]" aria-hidden="true">
            <span class="grid text-center"><span class="text-xs tracking-widest">LV</span><span data-strip-level><c:out value="${level}"/></span></span>
        </span>
        <div class="min-w-[14rem] flex-1">
            <h1 class="font-fun text-[2rem] font-extrabold leading-tight">Keep going, <c:out value="${firstName}"/>!</h1>
            <p class="text-[17px] text-muted">Level <span data-strip-level-text><c:out value="${level}"/></span> &middot; <strong class="text-brand"><c:out value="${levelTitle}"/></strong> &middot; <span data-xp-to-next><c:out value="${xpToNextLevel}"/></span> XP to the next level</p>
            <div class="mt-3">
                <div class="flex justify-between text-[15px] font-semibold text-muted">
                    <label for="level-progress">Progress to level <c:out value="${level + 1}"/></label>
                    <span id="xp-this-level" class="font-mono"><c:out value="${xpThisLevel}"/> / 100 XP</span>
                </div>
                <progress id="level-progress" class="mt-1.5 w-full" value="${xpThisLevel}" max="100"></progress>
            </div>
        </div>
    </section>

    <%-- Continue learning, in two halves: the step to do now, and subjects
         the student has not started yet. --%>
    <section aria-labelledby="continue-title">
        <h2 id="continue-title" class="mb-3 font-fun text-2xl font-bold">Continue learning</h2>
        <div class="grid gap-5 md:grid-cols-2">
            <%-- Both halves the same size, content centred top to bottom. --%>
            <article class="relative flex flex-col justify-center overflow-hidden rounded-3xl bg-brand p-5 text-white shadow-[0_6px_0_var(--brand-hover)]">
                <span class="absolute -right-4 -top-4 grid h-28 w-28 place-items-center rounded-full bg-white/15 text-5xl" aria-hidden="true">&#x1F4D6;</span>
                <p class="text-sm font-bold uppercase tracking-widest text-white/80">Right now</p>
                <c:choose>
                    <c:when test="${not empty upNext}">
                        <h3 class="mt-1 max-w-[80%] font-fun text-2xl font-bold leading-tight"><c:out value="${upNext.subjectName()}"/>: <c:out value="${upNext.topicName()}"/></h3>
                        <p class="mt-1 text-white/85">Page <c:out value="${upNext.stepNumber()}"/> of <c:out value="${upNext.stepCount()}"/> on your learning path</p>
                        <c:url var="upNextUrl" value="/student/learning-path"><c:param name="subjectId" value="${upNext.subjectId()}"/></c:url>
                        <a class="mt-4 inline-flex min-h-[3rem] self-start items-center gap-2 rounded-full bg-white px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_rgba(0,0,0,.2)] transition hover:-translate-y-0.5 hover:text-brand-hover active:translate-y-0.5 active:shadow-none" href="<c:out value='${upNextUrl}'/>">Continue <span aria-hidden="true">&rarr;</span></a>
                    </c:when>
                    <c:when test="${not empty focusTopic}">
                        <h3 class="mt-1 max-w-[80%] font-fun text-2xl font-bold leading-tight">Review <c:out value="${focusTopic.name}"/></h3>
                        <p class="mt-1 text-white/85"><c:out value="${focusTopic.subjectName}"/> &middot; a little more practice will help here</p>
                        <a class="mt-4 inline-flex min-h-[3rem] self-start items-center gap-2 rounded-full bg-white px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_rgba(0,0,0,.2)] transition hover:-translate-y-0.5 hover:text-brand-hover" href="<c:url value='/student/subjects/${focusTopic.subjectId}'/>">Let's go <span aria-hidden="true">&rarr;</span></a>
                    </c:when>
                    <c:otherwise>
                        <h3 class="mt-1 font-fun text-2xl font-bold leading-tight">You're all caught up!</h3>
                        <p class="mt-1 text-white/85">Start a new subject or try today's challenge.</p>
                    </c:otherwise>
                </c:choose>
            </article>

            <article class="${card} flex flex-col justify-center">
                <p class="text-sm font-bold uppercase tracking-widest text-faint">Study new subjects</p>
                <c:set var="newCount" value="0"/>
                <ul class="mt-3 grid gap-2.5">
                    <c:forEach var="subject" items="${subjects}">
                        <c:if test="${empty subjectDone[subject.id] or subjectDone[subject.id] eq 0}">
                            <c:set var="newCount" value="${newCount + 1}"/>
                            <li><a class="flex min-h-[3.5rem] items-center gap-3 rounded-2xl border-2 border-line bg-canvas px-4 py-2 font-semibold text-ink no-underline transition hover:-translate-y-0.5 hover:border-brand hover:text-brand" href="<c:url value='/student/subjects/${subject.id}'/>">
                                <span class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-brand-tint text-xl" aria-hidden="true">&#x2728;</span>
                                <span class="flex-1"><c:out value="${subject.name}"/></span>
                                <span class="text-sm font-bold text-brand">Start <span aria-hidden="true">&rarr;</span></span>
                            </a></li>
                        </c:if>
                    </c:forEach>
                </ul>
                <c:if test="${newCount eq 0}">
                    <p class="mt-2 text-[17px] text-muted"><c:choose>
                        <c:when test="${empty subjects}">Your subjects will appear here once your teacher adds you to one.</c:when>
                        <c:otherwise>&#x1F389; You've started every subject. Keep it up!</c:otherwise>
                    </c:choose></p>
                    <a class="mt-4 inline-flex min-h-[2.75rem] self-start items-center rounded-full border-2 border-brand px-5 font-semibold text-brand no-underline hover:bg-brand-tint" href="<c:url value='/student/subjects'/>">See all subjects</a>
                </c:if>
            </article>
        </div>
    </section>

    <%-- Daily challenge: shown until today's question is answered, then it
         goes away until the next one (student-dashboard.js). --%>
    <c:url var="challengeUrl" value="/student/dashboard/daily-challenge"/>
    <section id="daily-challenge" class="${card}" aria-labelledby="challenge-title"${challengeAnswered ? ' hidden' : ''}>
        <div class="flex flex-wrap items-center justify-between gap-2">
            <h2 id="challenge-title" class="font-fun text-2xl font-bold"><span aria-hidden="true">&#x26A1;</span> Daily challenge</h2>
            <span class="rounded-full bg-xp-tint px-3 py-1 font-fun text-lg font-bold text-xp-text" data-challenge-reward hidden></span>
        </div>
        <form action="<c:out value='${challengeUrl}'/>" method="post" hidden>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
            <fieldset class="m-0 min-w-0 border-0 p-0">
                <legend class="mt-2 text-xl font-semibold"></legend>
                <%-- student-dashboard.js fills this with one coloured tile per answer. --%>
                <div class="mt-4 grid gap-3 sm:grid-cols-2" data-challenge-choices></div>
                <button class="mt-4 min-h-[3rem] cursor-pointer rounded-full bg-brand px-7 font-fun text-lg font-bold text-white shadow-[0_4px_0_var(--brand-hover)] transition hover:bg-brand-hover active:translate-y-1 active:shadow-none" type="submit">Check answer</button>
            </fieldset>
        </form>
        <p class="mt-3 text-[17px] font-semibold" role="status" data-challenge-status>Loading today's challenge…</p>
        <noscript><p>Turn on JavaScript to answer the daily challenge.</p></noscript>
    </section>

    <div class="grid gap-5 lg:grid-cols-2">
        <%-- Daily quests: three goals that reset every day, checked against
             today's saved activity. Finishing all three opens a gold chest. --%>
        <section id="quests" class="${card} scroll-mt-28" aria-labelledby="quests-title">
            <div class="flex flex-wrap items-center justify-between gap-2">
                <h2 id="quests-title" class="font-fun text-2xl font-bold">Daily quests</h2>
                <span class="rounded-full bg-brand-tint px-3 py-1 text-sm font-bold text-brand"><span data-quests-done><c:out value="${questsDone}"/></span> of <c:out value="${quests.size()}"/> done</span>
            </div>
            <ul class="mt-4 grid gap-2.5">
                <c:forEach var="quest" items="${quests}" varStatus="row">
                    <li class="flex items-center gap-3 rounded-2xl border-2 p-3 ${quest.done() ? 'border-good bg-good-tint' : 'border-line bg-canvas'}" data-quest${row.first ? ' data-quest-challenge' : ''}${quest.done() ? ' data-quest-done' : ''}>
                        <span class="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-card text-2xl" aria-hidden="true"><c:out value="${quest.icon()}"/></span>
                        <span class="flex-1">
                            <strong class="block text-[17px]"><c:out value="${quest.title()}"/></strong>
                            <span class="text-sm font-semibold text-xp-text"><c:out value="${quest.reward()}"/></span>
                        </span>
                        <span class="grid h-8 w-8 shrink-0 place-items-center rounded-full border-2 font-bold ${quest.done() ? 'border-good bg-good text-white' : 'border-line text-transparent'}" aria-hidden="true" data-quest-check>&#x2713;</span>
                        <span class="sr-only" data-quest-state><c:out value="${quest.done() ? 'Done' : 'Not done yet'}"/></span>
                    </li>
                </c:forEach>
            </ul>
            <c:if test="${not empty chestStatus}"><p class="mt-3 rounded-xl bg-good-tint px-4 py-2 font-semibold text-good-text" role="status"><c:out value="${chestStatus}"/></p></c:if>
            <div class="mt-4 flex flex-wrap items-center gap-4 rounded-2xl border-2 border-dashed border-brand-pale p-4">
                <c:choose>
                    <c:when test="${chestOpened}">
                        <span class="text-4xl" aria-hidden="true">&#x1F4B0;</span>
                        <p class="min-w-[12rem] flex-1 font-semibold">You opened today's chest: <strong class="text-xp-text">+<c:out value="${chestGold}"/> gold</strong>. A new one waits tomorrow.</p>
                    </c:when>
                    <c:otherwise>
                        <span class="text-4xl" aria-hidden="true">&#x1F381;</span>
                        <p class="min-w-[12rem] flex-1 font-semibold">Finish all <c:out value="${quests.size()}"/> quests to open today's chest: <strong class="text-xp-text"><c:out value="${chestGold}"/> gold</strong> inside!</p>
                        <form method="post" action="<c:url value='/student/dashboard/chest'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <button class="min-h-[3rem] cursor-pointer rounded-full bg-xp px-6 font-fun text-lg font-bold text-[#3b2300] shadow-[0_4px_0_var(--amber-text)] transition hover:brightness-105 active:translate-y-1 active:shadow-none disabled:cursor-not-allowed disabled:opacity-50 disabled:shadow-none" type="submit" data-chest-button${questsDone eq quests.size() ? '' : ' disabled'}>Open chest</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <%-- Player card: streak, this week and the next badge. --%>
        <section class="${card}" aria-labelledby="player-title">
            <h2 id="player-title" class="font-fun text-2xl font-bold">Your week</h2>
            <p class="mt-1 text-[17px] text-muted"><span aria-hidden="true">&#x1F525;</span> <strong class="text-ink" data-player-streak><c:out value="${streak}"/></strong> <c:out value="${streak eq 1 ? 'day' : 'days'}"/> in a row. Come back tomorrow to keep it going!</p>
            <%-- Monday to Sunday: days with practice, an assessment or a daily challenge are lit up. --%>
            <ol class="mt-4 grid grid-cols-7 gap-1.5" aria-label="This week">
                <c:forEach var="day" items="${week}">
                    <li class="grid h-11 place-items-center rounded-xl font-fun text-lg font-bold ${day.active() ? 'bg-good text-white' : 'bg-canvas text-faint'} ${day.today() ? 'ring-2 ring-brand ring-offset-2 ring-offset-card' : ''}"${day.today() ? ' data-week-today' : ''}>
                        <span aria-hidden="true"><c:out value="${day.letter()}"/></span>
                        <span class="sr-only"><c:out value="${day.name()}"/>: <c:out value="${day.active() ? 'studied' : 'not yet'}"/></span>
                    </li>
                </c:forEach>
            </ol>
            <div class="mt-5 border-t border-line pt-4">
                <h3 class="flex items-center justify-between font-semibold">Next badges <span class="text-sm text-faint"><c:out value="${earnedBadgeCount}"/> of <c:out value="${badges.size()}"/> earned</span></h3>
                <c:choose>
                    <c:when test="${not empty nextBadges}">
                        <ul class="mt-2 grid gap-2.5">
                            <c:forEach var="goal" items="${nextBadges}" varStatus="row">
                                <li class="flex items-center gap-3">
                                    <span class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-brand-tint text-xl" aria-hidden="true"><c:out value="${goal.icon()}"/></span>
                                    <div class="flex-1">
                                        <div class="flex justify-between gap-2 text-[15px]">
                                            <label class="font-semibold" for="badge-goal-${row.index}"><c:out value="${goal.name()}"/></label>
                                            <span class="text-muted"><c:out value="${goal.progressText()}"/></span>
                                        </div>
                                        <progress id="badge-goal-${row.index}" class="mt-1 w-full" value="${goal.percent()}" max="100"></progress>
                                    </div>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:when>
                    <c:otherwise><p class="mt-2 text-muted">You've earned every badge. Amazing!</p></c:otherwise>
                </c:choose>
                <a class="mt-3 inline-flex font-semibold text-brand no-underline hover:text-brand-hover hover:underline" href="<c:url value='/student/leaderboards'/>#badges">See all badges&nbsp;<span aria-hidden="true">&rarr;</span></a>
            </div>
        </section>
    </div>
</main>
<script src="<c:url value='/js/student-dashboard.js'/>" defer></script>
<script src="<c:url value='/js/level-card.js'/>" defer></script>
</body>
</html>
