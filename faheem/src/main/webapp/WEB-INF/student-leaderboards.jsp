<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Leaderboards | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="leaderboards"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6"/>
<main class="mx-auto grid max-w-4xl gap-6 px-4 py-6 sm:px-6">
    <header class="page-hero">
        <span class="page-hero-icon" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-trophy"></use></svg></span>
        <div class="page-hero-copy">
            <h1>Leaderboards</h1>
            <p>Earn XP to climb the board. It starts again every <c:out value="${monthly ? 'month' : 'week'}"/>, so everyone gets a fresh chance.</p>
        </div>
    </header>

    <%-- The reward the teacher chose for the top of the board. --%>
    <section class="flex flex-wrap items-center gap-4 rounded-3xl bg-brand p-6 text-white shadow-[0_6px_0_var(--brand-hover)]" aria-label="This ${monthly ? 'month' : 'week'}'s reward">
        <span class="grid h-20 w-20 shrink-0 place-items-center rounded-full bg-white/15 text-5xl" aria-hidden="true"><c:choose><c:when test="${empty reward}"><svg class="game-icon" aria-hidden="true"><use href="#game-trophy"></use></svg></c:when><c:otherwise><c:out value="${reward.rewardEmoji}"/></c:otherwise></c:choose></span>
        <div class="min-w-[12rem] flex-1">
            <p class="text-sm font-bold uppercase tracking-widest text-white/80"><c:out value="${monthly ? 'Monthly' : 'Weekly'}"/> reward</p>
            <c:choose>
                <c:when test="${not empty reward}">
                    <p class="font-fun text-2xl font-bold leading-tight"><c:out value="${reward.rewardName}"/></p>
                    <p class="text-white/85">For the student at the top of the board at the end of the <c:out value="${monthly ? 'month' : 'week'}"/>.</p>
                </c:when>
                <c:otherwise>
                    <p class="font-fun text-2xl font-bold leading-tight">Bragging rights!</p>
                    <p class="text-white/85">Your teacher has not picked a reward yet.</p>
                </c:otherwise>
            </c:choose>
        </div>
    </section>

    <section class="${card}" aria-labelledby="board-title">
        <h2 id="board-title" class="font-fun text-2xl font-bold">Classroom top 5 &middot; this <c:out value="${monthly ? 'month' : 'week'}"/></h2>
        <ol class="mt-4 grid gap-2.5">
            <c:forEach var="row" items="${leaderboard}" varStatus="loop">
                <c:if test="${row.rank() gt 5 and loop.index eq 5}">
                    <li class="text-center text-2xl font-bold leading-none text-faint" aria-hidden="true">&middot;&middot;&middot;</li>
                </c:if>
                <li class="flex items-center gap-3 rounded-2xl border-2 px-4 py-3 ${row.me() ? 'border-brand bg-brand-tint' : 'border-line bg-canvas'}">
                    <span class="grid h-11 w-11 shrink-0 place-items-center rounded-full font-fun text-xl font-extrabold ${row.rank() eq 1 ? 'bg-xp text-[#3b2300]' : (row.rank() eq 2 ? 'bg-slate-300 text-slate-800' : (row.rank() eq 3 ? 'bg-orange-300 text-orange-900' : 'bg-card text-muted'))}">
                        <c:choose>
                            <c:when test="${row.rank() eq 1}"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-crown"></use></svg></span><span class="sr-only">1</span></c:when>
                            <c:otherwise><c:out value="${row.rank()}"/></c:otherwise>
                        </c:choose>
                    </span>
                    <span class="flex-1 font-fun text-xl font-bold"><c:out value="${row.name()}"/><c:if test="${row.me()}"> <span class="text-brand">(you)</span></c:if></span>
                    <span class="hidden text-sm font-semibold text-muted sm:inline">Level <c:out value="${row.level()}"/></span>
                    <span class="font-mono text-lg font-bold text-xp-text"><c:out value="${row.xp()}"/> XP</span>
                </li>
            </c:forEach>
        </ol>
    </section>

    <%-- Every badge, earned or not, with how close the student is. --%>
    <section id="badges" class="${card} scroll-mt-28" aria-labelledby="badges-title">
        <div class="flex flex-wrap items-center justify-between gap-2">
            <h2 id="badges-title" class="font-fun text-2xl font-bold">Badges</h2>
            <span class="rounded-full bg-brand-tint px-3 py-1 text-sm font-bold text-brand"><c:out value="${earnedBadgeCount}"/> of <c:out value="${badges.size()}"/> earned</span>
        </div>
        <ul class="mt-4 grid gap-3 sm:grid-cols-2">
            <c:forEach var="badge" items="${badges}">
                <li class="flex items-center gap-3 rounded-2xl border-2 p-3 ${badge.earned() ? 'border-brand-pale bg-brand-tint' : 'border-dashed border-line'}">
                    <span class="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-card text-2xl ${badge.earned() ? '' : 'opacity-40 grayscale'}" aria-hidden="true"><c:set var="iconEmoji" value="${badge.icon()}"/><%@ include file="emoji-icon.jspf" %></span>
                    <span class="flex-1">
                        <strong class="block text-[17px]"><c:out value="${badge.name()}"/></strong>
                        <span class="block text-[15px] text-muted"><c:out value="${badge.description()}"/></span>
                        <span class="block text-[15px] font-bold ${badge.earned() ? 'text-brand' : 'text-faint'}"><c:out value="${badge.earned() ? 'Earned!' : badge.progressText()}"/></span>
                    </span>
                </li>
            </c:forEach>
        </ul>
    </section>
</main>
</body>
</html>
