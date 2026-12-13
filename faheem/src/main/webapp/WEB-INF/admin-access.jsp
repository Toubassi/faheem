<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Admin sign-in | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body>
<main class="workspace compact-workspace">
    <div class="panel">
        <c:if test="${not empty error}"><p class="notice notice-error" role="alert"><c:out value="${error}"/></p></c:if>
        <c:choose>
            <c:when test="${verifying}">
                <h1 class="font-display text-2xl font-semibold">Verify admin sign-in</h1>
                <p class="mt-2 text-muted">Enter the six-digit code sent to the admin email. It expires after 10 minutes.</p>
                <form class="stack-form" method="post" action="<c:url value='/admin/verify'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="field">
                        <label for="verification-code">Verification code</label>
                        <input id="verification-code" name="code" inputmode="numeric" autocomplete="one-time-code" pattern="[0-9]{6}" maxlength="6" required>
                    </div>
                    <div class="actions"><button class="button" type="submit">Verify and sign in</button>
                        <a href="<c:url value='/admin/login'/>">Request another code</a></div>
                </form>
            </c:when>
            <c:otherwise>
                <h1 class="font-display text-2xl font-semibold">Admin sign-in</h1>
                <c:if test="${not passwordOnly}">
                    <p class="mt-2 text-muted">Sign in with your password and an email verification code.</p>
                </c:if>
                <form class="stack-form" method="post" action="<c:url value='/admin/login'/>">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="field"><label for="admin-username">Username</label>
                        <input id="admin-username" name="username" autocomplete="username" required></div>
                    <div class="field"><label for="admin-password">Password</label>
                        <input id="admin-password" name="password" type="password" autocomplete="current-password" required></div>
                    <div class="actions"><button class="button" type="submit">${passwordOnly ? 'Sign in' : 'Email me a code'}</button>
                        <a href="<c:url value='/login'/>">Classroom sign-in</a></div>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</main>
</body>
</html>
