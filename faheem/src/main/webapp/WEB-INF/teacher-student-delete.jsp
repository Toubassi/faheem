<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Delete student | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
</head>
<body>
<header class="site-header">
    <div class="site-bar">
        <a href="<c:url value='/teacher/students'/>" class="brand"><img class="brand-mark" src="<c:url value='/images/faheem-mark.svg'/>" width="32" height="32" alt="">
<span class="brand-wordmark">
    <span class="brand-arabic" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
    <span class="brand-latin">Faheem</span>
</span></a>
    </div>
</header>
<main class="workspace compact-workspace">
    <section class="panel" aria-labelledby="delete-title">
        <header class="workspace-title">
            <h1 id="delete-title">Delete <c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/>?</h1>
            <p>This permanently removes the account, quiz results, learning paths and progress for <strong><c:out value="${student.username}"/></strong>.</p>
        </header>
        <form class="form-actions" method="post" action="<c:url value='/teacher/students/${student.id}/delete'/>">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <a class="button button-outline" href="<c:url value='/teacher/students/${student.id}'/>">Cancel</a>
            <button class="button button-danger" type="submit">Permanently delete student</button>
        </form>
    </section>
</main>
</body>
</html>
