<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>AI Tutor | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<c:set var="studentSection" value="tutor"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6"/>
<c:set var="pillButton" value="inline-flex min-h-[2.75rem] cursor-pointer items-center justify-center gap-2 rounded-full px-5 font-fun text-[17px] font-bold no-underline transition active:translate-y-0.5"/>
<c:set var="field" value="mt-1 block min-h-[3rem] w-full rounded-2xl border-2 border-line bg-card px-4 text-[17px] text-ink focus:border-brand focus:outline-none"/>
<%-- student-tutor.js swaps only this <main> when a subject, topic, tutor
     or look is chosen, so the page does not reload. --%>
<main class="mx-auto w-[min(100%-1.5rem,80rem)] py-4">
    <c:set var="tutorName" value="${look.tutor().title}"/>
    <c:url var="tutorImage" value="${look.image()}"/>
    <c:if test="${not empty status}"><p class="mb-3 rounded-2xl border-2 border-good-border bg-good-tint px-4 py-2.5 font-semibold text-good-text" role="status"><c:out value="${status}"/></p></c:if>
    <c:if test="${not empty error}"><p class="mb-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-2.5 font-semibold text-warn-text" role="alert"><c:out value="${error}"/></p></c:if>
    <p id="tutor-notice" class="mb-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-2.5 font-semibold text-warn-text" role="alert" hidden></p>
    <div class="grid items-start gap-4 lg:grid-cols-[19rem_minmax(0,1fr)]">
        <aside class="${card} grid gap-4">
            <%-- The four tutors. Locked ones are grey until their badge is earned. --%>
            <form method="post" action="<c:url value='/student/tutor/choose'/>" data-swap>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <c:if test="${not empty subject}"><input type="hidden" name="subjectId" value="${subject.id}"></c:if>
                <c:if test="${not empty topic}"><input type="hidden" name="topicId" value="${topic.id}"></c:if>
                <h2 class="font-fun text-lg font-bold">Your tutor</h2>
                <div class="mt-2 grid grid-cols-4 gap-2">
                    <c:forEach var="item" items="${tutors}">
                        <c:set var="open" value="${look.unlocked().contains(item)}"/>
                        <c:set var="chosen" value="${item eq look.tutor()}"/>
                        <button class="group grid cursor-pointer justify-items-center gap-1 rounded-2xl p-1 text-[13px] font-bold disabled:cursor-not-allowed ${chosen ? 'bg-brand-tint text-brand' : 'text-muted hover:bg-canvas'}"
                                type="submit" name="tutor" value="${item.code}"${open ? '' : ' disabled'}${chosen ? ' aria-pressed="true"' : ''}
                                title="${open ? item.title : 'Earn the '.concat(item.unlockBadge).concat(' badge to unlock ').concat(item.title)}">
                            <span class="relative">
                                <img class="h-14 w-14 rounded-full object-cover ring-2 ${chosen ? 'ring-brand' : 'ring-line'} ${open ? '' : 'opacity-60 grayscale'}" src="<c:url value='${item.image}'/>" alt="" width="56" height="56">
                                <c:if test="${not open}"><span class="absolute -bottom-1 -right-1 grid h-6 w-6 place-items-center rounded-full bg-card text-sm shadow" aria-hidden="true">&#x1F512;</span></c:if>
                            </span>
                            <c:out value="${item.title}"/><c:if test="${not open}"><span class="sr-only"> (locked: earn the <c:out value="${item.unlockBadge}"/> badge)</span></c:if>
                        </button>
                    </c:forEach>
                </div>
            </form>

            <%-- Looks for this tutor: the everyday one and any bought in the shop. --%>
            <form class="border-t border-line pt-3" method="post" action="<c:url value='/student/tutor/skin'/>" data-swap>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <c:if test="${not empty subject}"><input type="hidden" name="subjectId" value="${subject.id}"></c:if>
                <c:if test="${not empty topic}"><input type="hidden" name="topicId" value="${topic.id}"></c:if>
                <div class="flex items-center justify-between gap-2">
                    <h2 class="font-fun text-lg font-bold"><c:out value="${tutorName}"/>'s look</h2>
                    <a class="text-sm font-semibold text-brand no-underline hover:underline" href="<c:url value='/student/shop'/>#shop-skin">Get more looks</a>
                </div>
                <div class="mt-2 flex flex-wrap gap-2">
                    <button class="cursor-pointer rounded-full p-0.5 ${empty look.skin() ? 'ring-4 ring-brand' : 'ring-2 ring-line hover:ring-brand'}" type="submit" name="skin" value="" title="Everyday ${tutorName}"${empty look.skin() ? ' aria-pressed="true"' : ''}>
                        <img class="h-11 w-11 rounded-full object-cover" src="<c:url value='${look.tutor().image}'/>" alt="Everyday ${tutorName}" width="44" height="44">
                    </button>
                    <c:forEach var="owned" items="${look.skins()}">
                        <button class="cursor-pointer rounded-full p-0.5 ${owned eq look.skin() ? 'ring-4 ring-brand' : 'ring-2 ring-line hover:ring-brand'}" type="submit" name="skin" value="${owned.code}" title="${owned.title}"${owned eq look.skin() ? ' aria-pressed="true"' : ''}>
                            <img class="h-11 w-11 rounded-full object-cover" src="<c:url value='${owned.image}'/>" alt="${owned.title}" width="44" height="44">
                        </button>
                    </c:forEach>
                </div>
            </form>

            <%-- Subject, then topic: each applies as soon as it is picked (the button is for no-JS). --%>
            <div class="grid gap-3 border-t border-line pt-3">
                <h2 class="font-fun text-lg font-bold">What to study</h2>
                <c:choose>
                    <c:when test="${empty subjects}"><p class="text-muted">Ask your teacher to add you to a subject so you can start a chat.</p></c:when>
                    <c:otherwise>
                        <form class="flex items-end gap-2" method="get" action="<c:url value='/student/tutor'/>" data-swap>
                            <label class="flex-1 font-semibold" for="subject">Subject
                                <select class="${field}" id="subject" name="subjectId" required data-autosubmit>
                                    <option value="">Select a subject</option>
                                    <c:forEach var="item" items="${subjects}"><option value="${item.id}"<c:if test="${item.id eq subject.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                                </select>
                            </label>
                            <button class="${pillButton} border-2 border-brand bg-card text-brand hover:bg-brand-tint" type="submit" data-autosubmit-button>Go</button>
                        </form>
                        <c:if test="${not empty subject}">
                            <c:choose>
                                <c:when test="${empty topics}"><p class="text-muted">This subject has no topics yet.</p></c:when>
                                <c:otherwise>
                                    <form class="flex items-end gap-2" method="get" action="<c:url value='/student/tutor'/>" data-swap>
                                        <input type="hidden" name="subjectId" value="${subject.id}">
                                        <label class="flex-1 font-semibold" for="topic">Topic
                                            <select class="${field}" id="topic" name="topicId" required data-autosubmit>
                                                <option value="">Select a topic</option>
                                                <c:forEach var="item" items="${topics}"><option value="${item.id}"<c:if test="${item.id eq topic.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                                            </select>
                                        </label>
                                        <button class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit" data-autosubmit-button>Go</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </div>
        </aside>

        <section class="${card} flex flex-col">
            <header class="flex items-center gap-3">
                <img class="h-14 w-14 shrink-0 rounded-full object-cover ring-4 ring-brand-tint" src="${tutorImage}" alt="" width="56" height="56">
                <div class="min-w-0">
                    <h1 class="font-fun text-2xl font-extrabold leading-tight"><c:out value="${tutorName}"/><c:if test="${not empty topic}"> <span class="text-brand">&middot; <c:out value="${topic.name}"/></span></c:if></h1>
                    <p class="text-[15px] text-muted">Ask for an explanation, an example, or a quick quiz. Your chat is kept for 3 days.</p>
                </div>
            </header>
            <c:if test="${not geminiConfigured}"><p class="mt-3 rounded-2xl bg-brand-tint px-4 py-2.5 font-semibold text-brand">Chat is unavailable until the server has a Gemini API key.</p></c:if>
            <c:choose>
                <c:when test="${empty topic}">
                    <p class="mt-6 rounded-2xl bg-canvas px-4 py-6 text-center text-[17px] text-muted">Hi, I'm <c:out value="${tutorName}"/>! Choose a subject and a topic, and let's learn together.</p>
                </c:when>
                <c:otherwise>
                    <%-- The list fits the screen and scrolls on its own; data-* give student-tutor.js the tutor's name and picture. --%>
                    <ol class="tutor-messages !max-h-[calc(100vh-21rem)] min-h-[10rem]" aria-label="Chat history" aria-live="polite" data-tutor="${tutorName}" data-avatar="${tutorImage}">
                        <c:forEach var="turn" items="${history}">
                            <li class="chat-message chat-user"><strong>You</strong><p><c:out value="${turn.prompt()}"/></p></li>
                            <li class="flex items-end gap-2"><img class="h-9 w-9 shrink-0 rounded-full object-cover" src="${tutorImage}" alt="" width="36" height="36"><div class="chat-message"><strong><c:out value="${tutorName}"/></strong><p><c:out value="${turn.reply()}"/></p></div></li>
                        </c:forEach>
                    </ol>
                    <c:if test="${geminiConfigured}">
                        <div class="flex flex-wrap gap-2" aria-label="Suggested prompts">
                            <button class="${pillButton} min-h-[2.5rem] border-2 border-line bg-canvas text-[15px] text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Explain this topic step by step.">Explain step by step</button>
                            <button class="${pillButton} min-h-[2.5rem] border-2 border-line bg-canvas text-[15px] text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Give me a worked example for this topic.">Show an example</button>
                            <button class="${pillButton} min-h-[2.5rem] border-2 border-line bg-canvas text-[15px] text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Quiz me with one question on this topic. Give me a chance to answer first.">Quiz me</button>
                        </div>
                        <form id="tutor-composer" class="mt-3 flex items-end gap-2" method="post" action="<c:url value='/student/tutor'/>"
                              data-message-url="<c:url value='/student/tutor/message'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <input type="hidden" name="topicId" value="${topic.id}">
                            <label class="sr-only" for="message">Your message</label>
                            <textarea class="block w-full resize-none rounded-2xl border-2 border-line bg-card px-4 py-2.5 text-[17px] text-ink focus:border-brand focus:outline-none" id="message" name="message" maxlength="2000" rows="2" required placeholder="Ask <c:out value='${tutorName}'/> anything about this topic"><c:out value="${draft}"/></textarea>
                            <button class="${pillButton} shrink-0 bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit">Send</button>
                        </form>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
<script src="<c:url value='/js/student-tutor.js'/>" defer></script>
</body>
</html>
