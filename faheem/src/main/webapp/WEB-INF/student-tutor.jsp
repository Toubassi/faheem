<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>AI Tutor | Faheem</title>
    <link rel="icon" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
</head>
<body>
<c:set var="studentSection" value="tutor"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="workspace tutor-workspace">
    <header class="workspace-title">
        <h1>AI Tutor</h1>
        <p>Ask for an explanation, work through an example, or check your understanding.</p>
    </header>
    <%@ include file="classroom-messages.jspf" %>
    <c:choose>
        <c:when test="${empty subjects}"><section class="panel empty-state"><h2>No subjects assigned yet</h2><p>Ask your teacher to assign you a subject so you can start a chat.</p></section></c:when>
        <c:otherwise>
            <div class="tutor-layout">
                <aside class="panel tutor-options">
                    <h2>Choose what to study</h2>
                    <form class="stack-form" method="get" action="<c:url value='/student/tutor'/>">
                        <div class="field"><label for="subject">Subject</label><select id="subject" name="subjectId" required>
                            <option value="">Select a subject</option>
                            <c:forEach var="item" items="${subjects}"><option value="${item.id}"<c:if test="${item.id eq subject.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                        </select></div>
                        <div class="actions"><button class="button button-outline" type="submit">Choose subject</button></div>
                    </form>
                    <c:if test="${not empty subject}">
                        <c:choose>
                            <c:when test="${empty topics}"><p class="panel-note">This subject has no topics yet.</p></c:when>
                            <c:otherwise>
                                <form class="stack-form" method="get" action="<c:url value='/student/tutor'/>">
                                    <input type="hidden" name="subjectId" value="${subject.id}">
                                    <div class="field"><label for="topic">Topic</label><select id="topic" name="topicId" required>
                                        <option value="">Select a topic</option>
                                        <c:forEach var="item" items="${topics}"><option value="${item.id}"<c:if test="${item.id eq topic.id}"> selected</c:if>><c:out value="${item.name}"/></option></c:forEach>
                                    </select></div>
                                    <div class="actions"><button class="button button-outline" type="submit">Open chat</button></div>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                </aside>
                <section class="panel tutor-chat">
                    <h2><c:out value="${empty topic ? 'Chat' : topic.name}"/></h2>
                    <p class="panel-note">Faheem keeps your chat history for up to 3 days.</p>
                    <c:if test="${not geminiConfigured}"><p class="notice">Chat is unavailable until the server has a Gemini API key.</p></c:if>
                    <c:choose>
                        <c:when test="${empty topic}"><p class="panel-note">Choose a subject and topic to start.</p></c:when>
                        <c:otherwise>
                            <ol class="tutor-messages" aria-label="Chat history" aria-live="polite">
                                <c:forEach var="turn" items="${history}">
                                    <li class="chat-message chat-user"><strong>You</strong><p><c:out value="${turn.prompt()}"/></p></li>
                                    <li class="chat-message"><strong>AI Tutor</strong><p><c:out value="${turn.reply()}"/></p></li>
                                </c:forEach>
                            </ol>
                            <c:if test="${geminiConfigured}">
                                <div class="actions tutor-prompts" aria-label="Suggested prompts">
                                    <button class="button button-outline" type="button" data-prompt="Explain this topic step by step.">Explain step by step</button>
                                    <button class="button button-outline" type="button" data-prompt="Give me a worked example for this topic.">Show an example</button>
                                    <button class="button button-outline" type="button" data-prompt="Quiz me with one question on this topic. Give me a chance to answer first.">Quiz me</button>
                                </div>
                                <p id="tutor-notice" class="notice notice-error" role="alert" hidden></p>
                                <form id="tutor-composer" class="stack-form" method="post" action="<c:url value='/student/tutor'/>"
                                      data-message-url="<c:url value='/student/tutor/message'/>">
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                    <input type="hidden" name="topicId" value="${topic.id}">
                                    <div class="field"><label for="message">Your message</label><textarea id="message" name="message" maxlength="2000" rows="3" required><c:out value="${draft}"/></textarea></div>
                                    <div class="actions"><button class="button" type="submit">Send message</button></div>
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
