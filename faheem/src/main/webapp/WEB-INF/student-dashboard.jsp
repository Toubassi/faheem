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
<main class="mx-auto grid max-w-6xl gap-6 px-4 py-6 sm:px-6">

    <%-- The page title: always here, so the page starts with a hello. --%>
    <header class="page-hero">
        <span class="page-hero-icon" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-hand"></use></svg></span>
        <div class="page-hero-copy">
            <h1><span data-greeting>Hello</span>, <c:out value="${firstName}"/>!</h1>
            <p>Here is your plan for today. Start with one small step.</p>
        </div>
    </header>

    <%-- Greeting and the bar to the next level. It shows once per sign-in
         and fades away after 30 seconds (js/level-card.js); the XP stays on
         the gold ring around the profile picture. --%>
    <section class="${card} flex flex-wrap items-center gap-5 transition-opacity duration-1000" aria-label="Your level" data-level-card<c:if test="${not showLevelCard}"> hidden</c:if>>
        <span class="grid h-20 w-20 shrink-0 place-items-center rounded-full bg-xp font-fun text-3xl font-extrabold leading-none text-[#3b2300] shadow-[inset_0_-5px_0_rgba(0,0,0,.15)]" aria-hidden="true">
            <span class="grid text-center"><span class="text-xs tracking-widest">LV</span><span data-strip-level><c:out value="${level}"/></span></span>
        </span>
        <div class="min-w-[14rem] flex-1">
            <h2 class="font-fun text-2xl font-extrabold leading-tight">Keep going, <c:out value="${firstName}"/>!</h2>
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
                <span class="absolute -right-4 -top-4 grid h-28 w-28 place-items-center rounded-full bg-white/15 pr-2 pt-2 text-4xl" aria-hidden="true"><c:choose>
                    <c:when test="${not empty upNext}"><c:set var="iconSubject" value="${upNext.subjectName()}"/><%@ include file="subject-icon.jspf" %></c:when>
                    <c:when test="${not empty focusSubject}"><c:set var="iconSubject" value="${focusSubject.subjectName}"/><%@ include file="subject-icon.jspf" %></c:when>
                    <c:otherwise><svg class="game-icon" aria-hidden="true"><use href="#game-book"></use></svg></c:otherwise>
                </c:choose></span>
                <p class="text-sm font-bold uppercase tracking-widest text-white/80">Right now</p>
                <c:choose>
                    <c:when test="${not empty upNext}">
                        <h3 class="mt-1 max-w-[80%] font-fun text-2xl font-bold leading-tight"><c:out value="${upNext.subjectName()}"/></h3>
                        <p class="mt-1 text-white/85">Page <c:out value="${upNext.stepNumber()}"/> of <c:out value="${upNext.stepCount()}"/> on your learning path</p>
                        <c:url var="upNextUrl" value="/student/learning-path"><c:param name="pathId" value="${upNext.pathId()}"/></c:url>
                        <a class="mt-4 inline-flex min-h-[3rem] self-start items-center gap-2 rounded-full bg-white px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_rgba(0,0,0,.2)] transition hover:-translate-y-0.5 hover:text-brand-hover active:translate-y-0.5 active:shadow-none" href="<c:out value='${upNextUrl}'/>">Continue <span aria-hidden="true">&rarr;</span></a>
                    </c:when>
                    <c:when test="${not empty focusSubject}">
                        <h3 class="mt-1 max-w-[80%] font-fun text-2xl font-bold leading-tight">Review <c:out value="${focusSubject.subjectName}"/></h3>
                        <p class="mt-1 text-white/85"><c:out value="${focusSubject.mastery}"/>% so far &middot; a little more practice will help here</p>
                        <a class="mt-4 inline-flex min-h-[3rem] self-start items-center gap-2 rounded-full bg-white px-6 font-fun text-lg font-bold text-brand no-underline shadow-[0_4px_0_rgba(0,0,0,.2)] transition hover:-translate-y-0.5 hover:text-brand-hover" href="<c:url value='/student/subjects/${focusSubject.subjectId}'/>">Let's go <span aria-hidden="true">&rarr;</span></a>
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
                                <span class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-brand-tint text-xl" aria-hidden="true"><c:set var="iconSubject" value="${subject.name}"/><%@ include file="subject-icon.jspf" %></span>
                                <span class="flex-1"><c:out value="${subject.name}"/></span>
                                <span class="text-sm font-bold text-brand">Start <span aria-hidden="true">&rarr;</span></span>
                            </a></li>
                        </c:if>
                    </c:forEach>
                </ul>
                <c:if test="${newCount eq 0}">
                    <p class="mt-2 text-[17px] text-muted"><c:choose>
                        <c:when test="${empty subjects}">Your subjects will appear here once your teacher adds you to one.</c:when>
                        <c:otherwise><svg class="game-icon" aria-hidden="true"><use href="#game-party"></use></svg> You've started every subject. Keep it up!</c:otherwise>
                    </c:choose></p>
                    <a class="mt-4 inline-flex min-h-[2.75rem] self-start items-center rounded-full border-2 border-brand px-5 font-semibold text-brand no-underline hover:bg-brand-tint" href="<c:url value='/student/subjects'/>">See all subjects</a>
                </c:if>
            </article>
        </div>
    </section>

    <%-- Streak + weekly goal, and one bar per subject (js/student-widgets.js).
         Inspired by 21st.dev's Learning Streak Tracker and Skills Progress,
         rebuilt here in plain HTML, Tailwind and JavaScript. --%>
    <c:set var="activeDays" value="0"/>
    <c:forEach var="day" items="${week}"><c:if test="${day.active()}"><c:set var="activeDays" value="${activeDays + 1}"/></c:if></c:forEach>
    <%-- The next streak to aim for; 3 and 7 are the On fire and Week warrior badges. --%>
    <c:set var="nextStreak" value="${streak lt 3 ? 3 : (streak lt 7 ? 7 : (streak lt 14 ? 14 : (streak lt 30 ? 30 : 0)))}"/>
    <div class="grid gap-6 lg:grid-cols-2">
        <section class="overflow-hidden rounded-3xl border-2 border-line bg-card shadow-[0_6px_0_var(--line)]" aria-labelledby="streak-title">
            <div class="bg-xp-tint p-5">
                <h2 id="streak-title" class="font-fun text-2xl font-bold">Learning streak</h2>
                <div class="mt-1 flex items-center gap-4">
                    <span class="text-5xl" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-flame"></use></svg></span>
                    <p class="flex items-baseline gap-2 text-xp-text">
                        <strong class="font-fun text-6xl font-extrabold leading-none" data-player-streak><c:out value="${streak}"/></strong>
                        <span class="text-lg font-bold"><c:out value="${streak eq 1 ? 'day' : 'days'}"/> in a row</span>
                    </p>
                </div>
                <p class="mt-2 text-[17px] text-ink"><c:choose>
                    <c:when test="${nextStreak gt 0}">Only <strong><c:out value="${nextStreak - streak}"/> more <c:out value="${nextStreak - streak eq 1 ? 'day' : 'days'}"/></strong> to a <c:out value="${nextStreak}"/>-day streak.</c:when>
                    <c:otherwise>What a streak! Come back tomorrow to keep it going.</c:otherwise>
                </c:choose></p>
                <ol class="mt-4 grid grid-cols-7 gap-2" aria-label="This week">
                    <c:forEach var="day" items="${week}">
                        <li class="week-day" data-week-day data-active="${day.active()}" data-today="${day.today()}">
                            <i aria-hidden="true">&#x2713;</i>
                            <span aria-hidden="true"><c:out value="${day.name().substring(0, 3)}"/></span>
                            <span class="sr-only"><c:out value="${day.name()}"/><c:if test="${day.today()}"> (today)</c:if>: <span data-week-day-state><c:out value="${day.active() ? 'studied' : 'not yet'}"/></span></span>
                        </li>
                    </c:forEach>
                </ol>
            </div>
            <div class="flex flex-wrap items-center gap-5 p-5" data-weekly-goal data-student-id="${navStudentId}">
                <div class="goal-ring" style="--goal: ${activeDays ge 5 ? 100 : activeDays * 20}" data-goal-ring>
                    <span>
                        <strong class="font-fun text-3xl font-extrabold leading-none"><span data-goal-done><c:out value="${activeDays}"/></span><span class="text-xl text-faint">/<span data-goal-total>5</span></span></strong>
                        <span class="text-sm font-semibold text-muted">days</span>
                    </span>
                </div>
                <div class="min-w-[12rem] flex-1">
                    <h3 class="font-fun text-xl font-bold">Weekly goal</h3>
                    <p class="text-[17px] text-muted" aria-live="polite" data-goal-message>Learn on 5 days this week.</p>
                    <fieldset class="m-0 mt-3 flex min-w-0 flex-wrap items-center gap-2 border-0 p-0">
                        <legend class="sr-only">How many days a week do you want to learn?</legend>
                        <c:forTokens var="choice" items="3,5,7" delims=",">
                            <label class="goal-option relative"><input class="sr-only" type="radio" name="weekly-goal" value="${choice}"${choice eq '5' ? ' checked' : ''}><span>${choice}<span class="sr-only"> days</span></span></label>
                        </c:forTokens>
                        <span class="text-[15px] font-semibold text-muted" aria-hidden="true">days a week</span>
                    </fieldset>
                </div>
            </div>
        </section>

        <section class="${card} flex flex-col" aria-labelledby="progress-title">
            <div class="flex flex-wrap items-center justify-between gap-2">
                <h2 id="progress-title" class="font-fun text-2xl font-bold">My progress</h2>
                <a class="inline-flex min-h-[2.75rem] items-center font-semibold text-brand no-underline hover:underline" href="<c:url value='/student/subjects'/>">All subjects&nbsp;<span aria-hidden="true">&rarr;</span></a>
            </div>
            <c:choose>
                <c:when test="${empty subjects}"><p class="mt-2 text-[17px] text-muted">Your subjects will appear here once your teacher adds you to one.</p></c:when>
                <c:otherwise>
                    <ul class="mt-2 grid gap-2" aria-busy="true" data-subject-progress data-source="<c:url value='/student/subjects'/>">
                        <c:forEach var="subject" items="${subjects}" end="4">
                            <li class="band-new" data-subject-row="${subject.id}" data-started="${subjectDone[subject.id] eq 1}">
                                <a class="flex items-center gap-3 rounded-2xl p-2 text-ink no-underline transition-colors hover:bg-brand-tint" href="<c:url value='/student/subjects/${subject.id}'/>">
                                    <span class="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-brand-tint text-2xl" aria-hidden="true"><c:set var="iconSubject" value="${subject.name}"/><%@ include file="subject-icon.jspf" %></span>
                                    <span class="min-w-0 flex-1">
                                        <span class="flex items-baseline justify-between gap-3">
                                            <strong class="text-[17px]"><c:out value="${subject.name}"/></strong>
                                            <span class="band-label font-fun text-lg font-bold" data-percent></span>
                                        </span>
                                        <span class="subject-bar mt-1 block"><i data-bar></i></span>
                                        <span class="band-label mt-1 block text-[15px] font-semibold" data-band>Loading&hellip;</span>
                                    </span>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                    <p class="mt-2 text-[15px] text-muted" role="status" data-subject-progress-note hidden>We could not load your numbers just now.</p>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

    <%-- Daily challenge: shown until today's question is answered, then it
         goes away until the next one (student-dashboard.js). --%>
    <c:url var="challengeUrl" value="/student/dashboard/daily-challenge"/>
    <section id="daily-challenge" class="${card}" aria-labelledby="challenge-title"${challengeAnswered ? ' hidden' : ''}>
        <div class="flex flex-wrap items-center justify-between gap-2">
            <h2 id="challenge-title" class="font-fun text-2xl font-bold"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-bolt"></use></svg></span> Daily challenge</h2>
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

    <div class="grid gap-6 lg:grid-cols-2">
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
                        <span class="grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-card text-2xl" aria-hidden="true"><c:set var="iconEmoji" value="${quest.icon()}"/><%@ include file="emoji-icon.jspf" %></span>
                        <span class="flex-1">
                            <strong class="block text-[17px]"><c:out value="${quest.title()}"/></strong>
                            <span class="text-sm font-semibold text-xp-text"><c:out value="${quest.reward()}"/></span>
                        </span>
                        <span class="grid h-8 w-8 shrink-0 place-items-center rounded-full border-2 font-bold ${quest.done() ? 'border-good bg-good text-white' : 'border-line text-transparent'}" aria-hidden="true" data-quest-check>&#x2713;</span>
                        <span class="sr-only" data-quest-state><c:out value="${quest.done() ? 'Done' : 'Not done yet'}"/></span>
                    </li>
                </c:forEach>
            </ul>
            <div class="mt-4 flex flex-wrap items-center gap-4 rounded-2xl border-2 border-dashed border-brand-pale p-4">
                <c:choose>
                    <c:when test="${chestOpened}">
                        <span class="text-4xl" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-bag"></use></svg></span>
                        <p class="min-w-[12rem] flex-1 font-semibold">You opened today's chest: <strong class="text-xp-text">+<c:out value="${chestGold}"/> gold</strong>. A new one waits tomorrow.</p>
                    </c:when>
                    <c:otherwise>
                        <span class="text-4xl" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-gift"></use></svg></span>
                        <p class="min-w-[12rem] flex-1 font-semibold">Finish all <c:out value="${quests.size()}"/> quests to open today's chest: <strong class="text-xp-text"><c:out value="${chestGold}"/> gold</strong> inside!</p>
                        <form method="post" action="<c:url value='/student/dashboard/chest'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <button class="min-h-[3rem] cursor-pointer rounded-full bg-xp px-6 font-fun text-lg font-bold text-[#3b2300] shadow-[0_4px_0_var(--amber-text)] transition hover:brightness-105 active:translate-y-1 active:shadow-none disabled:cursor-not-allowed disabled:opacity-50 disabled:shadow-none" type="submit" data-chest-button${questsDone eq quests.size() ? '' : ' disabled'}>Open chest</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>

        <%-- The badges the student is closest to. --%>
        <section class="${card} flex flex-col" aria-labelledby="badges-title">
            <div class="flex flex-wrap items-center justify-between gap-2">
                <h2 id="badges-title" class="font-fun text-2xl font-bold">Next badges</h2>
                <span class="rounded-full bg-brand-tint px-3 py-1 text-sm font-bold text-brand"><c:out value="${earnedBadgeCount}"/> of <c:out value="${badges.size()}"/> earned</span>
            </div>
                <c:choose>
                    <c:when test="${not empty nextBadges}">
                        <ul class="mt-4 grid flex-1 content-around gap-4">
                            <c:forEach var="goal" items="${nextBadges}" varStatus="row">
                                <li class="flex items-center gap-3">
                                    <span class="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-brand-tint text-xl" aria-hidden="true"><c:set var="iconEmoji" value="${goal.icon()}"/><%@ include file="emoji-icon.jspf" %></span>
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
        </section>
    </div>
</main>
<script src="<c:url value='/js/student-widgets.js'/>" defer></script>
<script src="<c:url value='/js/student-dashboard.js'/>" defer></script>
<script src="<c:url value='/js/level-card.js'/>" defer></script>
</body>
</html>
