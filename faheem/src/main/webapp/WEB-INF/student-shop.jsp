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
<main class="mx-auto grid w-[min(100%-1.5rem,72rem)] gap-6 py-7">
    <header class="flex flex-wrap items-end justify-between gap-4">
        <div>
            <h1 class="font-fun text-[2rem] font-extrabold leading-tight">Gold shop</h1>
            <p class="text-[17px] text-muted">Earn gold from quest chests and the gold pack on page 3 of your path. Gold never runs out or disappears.</p>
        </div>
        <span class="inline-flex items-center gap-2 rounded-full bg-xp-tint px-5 py-2 font-fun text-2xl font-extrabold text-xp-text ring-2 ring-inset ring-xp"><span aria-hidden="true">&#x1FA99;</span> <c:out value="${navGold}"/> <span class="text-base">gold</span></span>
    </header>

    <section aria-labelledby="shop-class">
        <h2 id="shop-class" class="font-fun text-2xl font-bold">Ask your teacher</h2>
        <p class="text-muted">Your teacher sees what you bought and hands it out in class.</p>
        <ul class="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <c:set var="isLocked" value="${false}"/>
            <c:forEach var="item" items="${classroomItems}">
                <%@ include file="student-shop-item.jspf" %>
            </c:forEach>
        </ul>
    </section>

    <section aria-labelledby="shop-skin">
        <h2 id="shop-skin" class="font-fun text-2xl font-bold">AI tutor skins</h2>
        <p class="text-muted">Switch looks any time on the AI Tutor page.</p>
        <div class="mt-4 grid gap-6 lg:grid-cols-2">
            <c:forEach var="tutorSkinsEntry" items="${tutorSkins}">
                <c:set var="tutor" value="${tutorSkinsEntry.key}"/>
                <c:set var="isLocked" value="${not unlockedTutors.contains(tutor)}"/>
                <section aria-labelledby="shop-tutor-${tutor.code}">
                    <h3 id="shop-tutor-${tutor.code}" class="font-fun text-xl font-bold"><c:out value="${tutor.title}"/></h3>
                    <c:if test="${isLocked}"><p class="text-muted">Earn the <c:out value="${tutor.unlockBadge}"/> badge to unlock this tutor.</p></c:if>
                    <ul class="mt-2 grid gap-4 sm:grid-cols-2">
                        <c:forEach var="item" items="${tutorSkinsEntry.value}">
                            <%@ include file="student-shop-item.jspf" %>
                        </c:forEach>
                    </ul>
                </section>
            </c:forEach>
        </div>
    </section>

    <c:if test="${not empty purchases}">
        <section class="${card}" aria-labelledby="bought-title">
            <h2 id="bought-title" class="font-fun text-2xl font-bold">What you bought</h2>
            <ul class="mt-3 grid gap-2">
                <c:forEach var="purchase" items="${purchases}">
                    <c:if test="${not empty purchase.shopItem}">
                        <li class="flex items-center gap-3 rounded-2xl bg-canvas px-4 py-2.5">
                            <c:choose>
                                <c:when test="${purchase.shopItem.skin}"><img class="h-9 w-9 rounded-full object-cover" src="<c:url value='${purchase.shopItem.image}'/>" alt="" width="36" height="36" loading="lazy"></c:when>
                                <c:otherwise><span class="text-2xl" aria-hidden="true"><c:out value="${purchase.shopItem.emoji}"/></span></c:otherwise>
                            </c:choose>
                            <span class="flex-1 font-semibold"><c:out value="${purchase.shopItem.lookName}"/></span>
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
