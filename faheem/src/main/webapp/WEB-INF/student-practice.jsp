<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Practice | Faheem</title>
    <%@ include file="student-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink lg:pl-[var(--sidebar-w)]">
<%-- Opened from the learning path (?from=path): stay on that tab and go back there. --%>
<c:set var="fromPath" value="${from eq 'path'}"/>
<c:set var="studentSection" value="${fromPath ? 'path' : 'subjects'}"/>
<%@ include file="student-classroom-nav.jspf" %>
<main class="mx-auto w-[min(100%-1.5rem,48rem)] py-7">
    <header class="mb-5">
        <c:url var="backUrl" value="${fromPath ? '/student/learning-path' : '/student/subjects/' += subject.id}"/>
        <a class="inline-flex min-h-[2.75rem] items-center gap-1 rounded-full px-3 font-semibold text-brand no-underline hover:bg-brand-tint hover:text-brand-hover" href="${backUrl}"><span aria-hidden="true">&larr;</span> Back to <c:out value="${fromPath ? 'learning path' : subject.name}"/></a>
        <h1 class="mt-2 font-fun text-[2rem] font-extrabold leading-tight">Practice</h1>
        <p class="text-[17px] text-muted"><c:out value="${subject.name}"/></p>
    </header>
    <p id="practice-notice" class="mb-4 rounded-2xl border-2 border-warn-border bg-warn-tint px-4 py-3 font-semibold text-warn-text" role="alert" hidden></p>
    <div id="practice"><jsp:include page="student-practice-panel.jsp"/></div>
</main>
<script src="<c:url value='/js/student-practice.js'/>" defer></script>
</body>
</html>
