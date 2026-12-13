<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>AI Tutor | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-64">
<c:set var="studentSection" value="tutor"/>
<%@ include file="student-classroom-nav.jspf" %>
<c:set var="card" value="rounded-3xl border-2 border-line bg-card p-5 shadow-[0_6px_0_var(--line)] sm:p-6"/>
<c:set var="pillButton" value="inline-flex min-h-[2.75rem] cursor-pointer items-center justify-center gap-2 rounded-full px-5 font-fun text-[17px] font-bold no-underline transition active:translate-y-0.5"/>
<c:set var="field" value="mt-1 block min-h-[3rem] w-full rounded-2xl border-2 border-line bg-card px-4 text-[17px] text-ink focus:border-brand focus:outline-none"/>
<main class="mx-auto w-[min(100%-1.5rem,80rem)] py-7">
    <header class="mb-5 flex flex-wrap items-center gap-4">
        <%-- The tutor's look: the skin the student bought and chose, or the classic Faheem. --%>
        <span class="grid h-20 w-20 shrink-0 place-items-center rounded-full bg-gradient-to-br from-brand to-brand-soft text-5xl shadow-[0_5px_0_var(--brand-hover)]" aria-hidden="true">
            <c:choose><c:when test="${not empty skin}"><c:out value="${skin.emoji}"/></c:when><c:otherwise>&#x1F916;</c:otherwise></c:choose>
        </span>
        <div>
            <h1 class="font-fun text-[2rem] font-extrabold leading-tight">AI Tutor<c:if test="${not empty skin}"> <span class="text-brand">&middot; <c:out value="${skin.title}"/></span></c:if></h1>
            <p class="text-[17px] text-muted">Ask for an explanation, work through an example, or check your understanding.</p>
        </div>
    </header>
    <c:if test="${not empty status}"><p class="mb-4 rounded-2xl border-2 border-good-border bg-good-tint px-4 py-3 font-semibold text-good-text" role="status"><c:out value="${status}"/></p></c:if>
    <c:if test="${not empty error}"><p class="mb-4 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="alert"><c:out value="${error}"/></p></c:if>
    <c:choose>
        <c:when test="${empty subjects}">
            <section class="${card} text-center"><h2 class="font-fun text-2xl font-bold">No subjects yet</h2><p class="text-muted">Ask your teacher to add you to a subject so you can start a chat.</p></section>
        </c:when>
        <c:otherwise>
            <div class="grid items-start gap-5 lg:grid-cols-[20rem_minmax(0,1fr)]">
                <aside class="grid gap-5">
                    <section class="${card}">
                        <h2 class="font-fun text-xl font-bold">Choose what to study</h2>
                        <form class="mt-3 grid gap-3" method="get" action="<c:url value='/student/tutor'/>">
                            <label class="font-semibold" for="subject">Subject
                                <select class="${field}" id="subject" name="subjectId" required>
                                    <option value="">Select a subject</option>
                                    <c:forEach var="item" items="${subjects}"><option value="${item.id}"<c:if test="${item.id eq subject.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                                </select>
                            </label>
                            <button class="${pillButton} border-2 border-brand bg-card text-brand hover:bg-brand-tint" type="submit">Choose subject</button>
                        </form>
                        <c:if test="${not empty subject}">
                            <c:choose>
                                <c:when test="${empty topics}"><p class="mt-3 text-muted">This subject has no topics yet.</p></c:when>
                                <c:otherwise>
                                    <form class="mt-4 grid gap-3 border-t border-line pt-4" method="get" action="<c:url value='/student/tutor'/>">
                                        <input type="hidden" name="subjectId" value="${subject.id}">
                                        <label class="font-semibold" for="topic">Topic
                                            <select class="${field}" id="topic" name="topicId" required>
                                                <option value="">Select a topic</option>
                                                <c:forEach var="item" items="${topics}"><option value="${item.id}"<c:if test="${item.id eq topic.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                                            </select>
                                        </label>
                                        <button class="${pillButton} bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit">Open chat</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </section>

                    <%-- Skins bought in the gold shop. --%>
                    <section class="${card}">
                        <h2 class="font-fun text-xl font-bold">Tutor skin</h2>
                        <form class="mt-3" method="post" action="<c:url value='/student/tutor/skin'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <fieldset class="m-0 min-w-0 border-0 p-0">
                                <legend class="sr-only">Choose your tutor's skin</legend>
                                <div class="flex flex-wrap gap-2">
                                    <label class="cursor-pointer" title="Classic Faheem">
                                        <input class="peer sr-only" type="radio" name="skin" value=""<c:if test="${empty skin}"> checked</c:if>>
                                        <span class="grid h-14 w-14 place-items-center rounded-2xl border-2 border-line bg-canvas text-3xl transition peer-checked:border-brand peer-checked:bg-brand-tint peer-focus-visible:ring-4 peer-focus-visible:ring-brand" aria-hidden="true">&#x1F916;</span>
                                        <span class="sr-only">Classic Faheem</span>
                                    </label>
                                    <c:forEach var="owned" items="${ownedSkins}">
                                        <label class="cursor-pointer" title="${owned.title}">
                                            <input class="peer sr-only" type="radio" name="skin" value="${owned.code}"<c:if test="${skin eq owned}"> checked</c:if>>
                                            <span class="grid h-14 w-14 place-items-center rounded-2xl border-2 border-line bg-canvas text-3xl transition peer-checked:border-brand peer-checked:bg-brand-tint peer-focus-visible:ring-4 peer-focus-visible:ring-brand" aria-hidden="true"><c:out value="${owned.emoji}"/></span>
                                            <span class="sr-only"><c:out value="${owned.title}"/></span>
                                        </label>
                                    </c:forEach>
                                </div>
                            </fieldset>
                            <div class="mt-3 flex flex-wrap items-center gap-3">
                                <button class="${pillButton} border-2 border-brand bg-card text-brand hover:bg-brand-tint" type="submit">Wear skin</button>
                                <a class="font-semibold text-brand no-underline hover:text-brand-hover hover:underline" href="<c:url value='/student/shop'/>">Get more skins</a>
                            </div>
                        </form>
                    </section>
                </aside>

                <section class="${card}">
                    <h2 class="font-fun text-2xl font-bold"><c:out value="${empty topic ? 'Chat' : topic.name}"/></h2>
                    <p class="text-[15px] text-muted">Faheem keeps your chat for up to 3 days.</p>
                    <c:if test="${not geminiConfigured}"><p class="mt-3 rounded-2xl bg-brand-tint px-4 py-3 font-semibold text-brand">Chat is unavailable until the server has a Gemini API key.</p></c:if>
                    <c:choose>
                        <c:when test="${empty topic}"><p class="mt-4 text-[17px] text-muted">Choose a subject and topic to start.</p></c:when>
                        <c:otherwise>
                            <ol class="tutor-messages" aria-label="Chat history" aria-live="polite">
                                <c:forEach var="turn" items="${history}">
                                    <li class="chat-message chat-user"><strong>You</strong><p><c:out value="${turn.prompt()}"/></p></li>
                                    <li class="chat-message"><strong>AI Tutor</strong><p><c:out value="${turn.reply()}"/></p></li>
                                </c:forEach>
                            </ol>
                            <c:if test="${geminiConfigured}">
                                <div class="flex flex-wrap gap-2" aria-label="Suggested prompts">
                                    <button class="${pillButton} border-2 border-line bg-canvas text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Explain this topic step by step.">Explain step by step</button>
                                    <button class="${pillButton} border-2 border-line bg-canvas text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Give me a worked example for this topic.">Show an example</button>
                                    <button class="${pillButton} border-2 border-line bg-canvas text-ink hover:border-brand hover:text-brand" type="button" data-prompt="Quiz me with one question on this topic. Give me a chance to answer first.">Quiz me</button>
                                </div>
                                <p id="tutor-notice" class="mt-3 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="alert" hidden></p>
                                <form id="tutor-composer" class="mt-4 grid gap-3" method="post" action="<c:url value='/student/tutor'/>"
                                      data-message-url="<c:url value='/student/tutor/message'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <input type="hidden" name="topicId" value="${topic.id}">
                                    <label class="font-semibold" for="message">Your message</label>
                                    <textarea class="block w-full resize-y rounded-2xl border-2 border-line bg-card px-4 py-3 text-[17px] text-ink focus:border-brand focus:outline-none" id="message" name="message" maxlength="2000" rows="3" required><c:out value="${draft}"/></textarea>
                                    <button class="${pillButton} justify-self-start bg-brand text-white shadow-[0_4px_0_var(--brand-hover)] hover:bg-brand-hover" type="submit">Send message</button>
                                </form>
                            </c:if>
                        </c:otherwise>
                    </c:choose>
                </section>
            </div>
        </c:otherwise>
    </c:choose>
</main>
<script src="<c:url value='/js/student-tutor.js'/>" defer></script>
</body>
</html>
