<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Gold shop | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="shop"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6"/>
<main class="mx-auto grid max-w-6xl gap-6 px-4 py-6 sm:px-6">
    <header class="page-hero">
        <%-- The same treasure chest as in the sidebar (student-game-icons.jspf). --%>
        <span class="page-hero-icon" aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-chest"></use></svg></span>
        <div class="page-hero-copy">
            <h1>Gold shop</h1>
            <p>Earn gold from quest chests and from page 3 of your learning path. Your gold is safe until you spend it.</p>
        </div>
        <span class="inline-flex items-center gap-2 rounded-full bg-xp-tint px-5 py-2 font-fun text-2xl font-extrabold text-xp-text ring-2 ring-inset ring-xp"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-coin"></use></svg></span> <c:out value="${navGold}"/> <span class="text-base">gold</span></span>
    </header>

    <c:forEach var="group" items="${['class', 'skin']}">
        <section aria-labelledby="shop-${group}">
            <h2 id="shop-${group}" class="font-fun text-2xl font-bold"><c:out value="${group eq 'skin' ? 'AI tutor skins' : 'Ask your teacher'}"/></h2>
            <p class="text-muted"><c:out value="${group eq 'skin' ? 'New looks for your AI tutors. Switch looks any time on the AI Tutor page.' : 'Your teacher sees what you bought and hands it out in class.'}"/></p>
            <ul class="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
                <c:forEach var="item" items="${items}">
                    <c:if test="${item.skin eq (group eq 'skin')}">
                        <c:set var="isOwned" value="${item.skin and owned.contains(item)}"/>
                        <%-- A skin of a tutor the student has not unlocked yet cannot be bought. --%>
                        <c:set var="isLocked" value="${item.skin and not unlockedTutors.contains(item.tutor)}"/>
                        <li class="${card} flex flex-col">
                            <c:choose>
                                <c:when test="${item.skin}"><img class="h-20 w-20 rounded-full object-cover ring-4 ring-brand-tint ${isLocked ? 'grayscale' : ''}" src="<c:url value='${item.image}'/>" alt="" width="80" height="80" loading="lazy"></c:when>
                                <c:otherwise><span class="grid h-20 w-20 place-items-center rounded-3xl bg-brand-tint text-5xl" aria-hidden="true"><c:set var="iconEmoji" value="${item.emoji}"/><%@ include file="emoji-icon.jspf" %></span></c:otherwise>
                            </c:choose>
                            <h3 class="mt-3 font-fun text-xl font-bold"><c:out value="${item.title}"/></h3>
                            <p class="flex-1 text-muted"><c:out value="${item.description}"/></p>
                            <form class="mt-4" method="post" action="<c:url value='/student/shop'/>">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                <input type="hidden" name="item" value="${item.code}">
                                <c:choose>
                                    <c:when test="${isOwned}"><span class="inline-flex min-h-[3rem] items-center gap-2 rounded-full bg-good-tint px-5 font-fun text-lg font-bold text-good-text">&#x2714; You own this</span></c:when>
                                    <c:when test="${isLocked}"><p class="rounded-2xl bg-canvas px-4 py-2.5 text-[15px] font-semibold text-muted"><span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-lock"></use></svg></span> Earn the <c:out value="${item.tutor.unlockBadge}"/> badge to unlock <c:out value="${item.tutor.title}"/></p></c:when>
                                    <c:otherwise>
                                        <button class="inline-flex min-h-[3rem] cursor-pointer items-center gap-2 rounded-full px-6 font-fun text-lg font-bold transition active:translate-y-1 active:shadow-none ${navGold ge item.cost ? 'bg-xp text-[#3b2300] shadow-[0_4px_0_var(--amber-text)] hover:brightness-105' : 'cursor-not-allowed bg-canvas text-faint'}" type="submit"${navGold ge item.cost ? '' : ' disabled'}>
                                            <span aria-hidden="true"><svg class="game-icon" aria-hidden="true"><use href="#game-coin"></use></svg></span> <c:out value="${item.cost}"/> <span class="sr-only">gold</span> &middot; Buy
                                        </button>
                                        <c:if test="${navGold lt item.cost}"><p class="mt-1.5 text-[15px] font-semibold text-muted"><c:out value="${item.cost - navGold}"/> more gold to go</p></c:if>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </li>
                    </c:if>
                </c:forEach>
            </ul>
        </section>
    </c:forEach>

    <c:if test="${not empty purchases}">
        <section class="${card}" aria-labelledby="bought-title">
            <h2 id="bought-title" class="font-fun text-2xl font-bold">What you bought</h2>
            <ul class="mt-3 grid gap-2">
                <c:forEach var="purchase" items="${purchases}">
                    <c:if test="${not empty purchase.shopItem}">
                        <li class="flex items-center gap-3 rounded-2xl bg-canvas px-4 py-2.5">
                            <c:choose>
                                <c:when test="${purchase.shopItem.skin}"><img class="h-9 w-9 rounded-full object-cover" src="<c:url value='${purchase.shopItem.image}'/>" alt="" width="36" height="36" loading="lazy"></c:when>
                                <c:otherwise><span class="text-2xl" aria-hidden="true"><c:set var="iconEmoji" value="${purchase.shopItem.emoji}"/><%@ include file="emoji-icon.jspf" %></span></c:otherwise>
                            </c:choose>
                            <span class="flex-1 font-semibold"><c:out value="${purchase.shopItem.title}"/></span>
                            <span class="rounded-full px-3 py-1 text-sm font-bold ${purchase.done ? 'bg-good-tint text-good-text' : 'bg-xp-tint text-xp-text'}"><c:out value="${purchase.done ? (purchase.shopItem.skin ? 'Yours' : 'Handed out') : 'Waiting for teacher'}"/></span>
                        </li>
                    </c:if>
                </c:forEach>
            </ul>
        </section>
    </c:if>
</main>
</body>
</html>
