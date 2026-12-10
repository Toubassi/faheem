<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<%-- The book keeps its own light paper look. Its stylesheet paints real
     materials - paper grain, page edges, the spine - which do not follow a
     colour variable, and nobody has chosen a theme before signing in. --%>
<html lang="en" data-theme="light">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:choose><c:when test="${currentPage eq 'register'}">Teacher registration</c:when><c:otherwise>Sign in</c:otherwise></c:choose> | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/auth-book.css'/>">
    <script src="<c:url value='/js/auth-book.js'/>" defer></script>
</head>
<body class="auth-body">
<main class="book-scene">
    <div id="auth-book" class="book-spread" data-current-page="<c:out value='${currentPage}'/>">
        <div class="book-leaf leaf-left" aria-hidden="true">
            <div>
                <p class="eyebrow">Faheem</p>
                <p class="leaf-title">A place to learn<br>at your own pace.</p>
                <p class="leaf-text">Sign in to see the subjects your teacher has assigned and track your progress.</p>
            </div>
            <div class="notebook-art" aria-hidden="true"><span></span></div>
        </div>
        <div class="book-leaf leaf-right" aria-hidden="true">
            <div>
                <p class="eyebrow">For teachers</p>
                <p class="leaf-title">Make room for every student to grow.</p>
                <p class="leaf-text">Create your account and give your students a place to learn at their own pace.</p>
            </div>
            <div class="notebook-art" aria-hidden="true"><span></span></div>
        </div>
        <section class="auth-page auth-front" data-page="login" aria-labelledby="login-title"<c:if test="${currentPage ne 'login'}"> inert aria-hidden="true"</c:if>>
            <div class="page-content">
                <a href="<c:url value='/login'/>" class="brand" data-auth-page="login">
                    <%-- was layout/brand.jspf --%>
                    <img class="brand-mark" src="<c:url value='/images/faheem-mark.svg'/>" width="32" height="32" alt="">
                    <span class="brand-wordmark">
                        <span class="brand-arabic" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
                        <span class="brand-latin">Faheem</span>
                    </span>
                </a>
                <p class="eyebrow auth-kicker">Welcome back</p>
                <h1 id="login-title" tabindex="-1" class="auth-title">Sign in to your account</h1>
                <p class="auth-description">Use your teacher email or student username.</p>

                <c:if test="${param.error != null}">
                    <div role="alert" class="notice notice-error">
                        The username or password you entered is incorrect.
                    </div>
                </c:if>
                <c:if test="${param.registered != null}">
                    <div role="status" class="notice">
                        Teacher account created. Sign in to continue.
                    </div>
                </c:if>
                <c:if test="${param.logout != null}">
                    <div role="status" class="notice">
                        You have been signed out.
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/login" class="stack-form">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="field">
                        <label for="identifier">Email or username</label>
                        <input id="identifier" name="identifier" type="text" required autocomplete="username"
                               placeholder="you@example.com or student123">
                    </div>
                    <div class="field">
                        <label for="login-password">Password</label>
                        <input id="login-password" name="password" type="password" required autocomplete="current-password">
                    </div>
                    <button type="submit" class="button">
                        Sign in
                    </button>
                </form>
                <p class="auth-switch">
                    Are you a teacher?
                    <a data-auth-page="register" href="${pageContext.request.contextPath}/register">Create an account</a>
                </p>
            </div>
        </section>
        <section class="auth-page auth-back" data-page="register" aria-labelledby="register-title"<c:if test="${currentPage ne 'register'}"> inert aria-hidden="true"</c:if>>
            <div class="page-content">
                <a href="<c:url value='/login'/>" class="brand" data-auth-page="login">
                    <%-- was layout/brand.jspf --%>
                    <img class="brand-mark" src="<c:url value='/images/faheem-mark.svg'/>" width="32" height="32" alt="">
                    <span class="brand-wordmark">
                        <span class="brand-arabic" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
                        <span class="brand-latin">Faheem</span>
                    </span>
                </a>
                <p class="eyebrow auth-kicker">Teacher account</p>
                <h1 id="register-title" tabindex="-1" class="auth-title">Create your account</h1>
                <p class="auth-description">Set up your account, then add student accounts for your class.</p>

                <c:if test="${not empty errors}">
                    <div role="alert" class="notice notice-error">
                        <ul>
                            <c:forEach var="error" items="${errors}">
                                <li><c:out value="${error}"/></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/register" class="stack-form">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="name-fields">
                        <div class="field">
                            <label for="firstName">First name</label>
                            <input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" autocomplete="given-name"
                                   value="<c:out value='${form.firstName}'/>">
                        </div>
                        <div class="field">
                            <label for="lastName">Last name</label>
                            <input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" autocomplete="family-name"
                                   value="<c:out value='${form.lastName}'/>">
                        </div>
                    </div>
                    <div class="field">
                        <label for="email">Teacher email</label>
                        <input id="email" name="email" type="email" required maxlength="120" autocomplete="email"
                               value="<c:out value='${form.email}'/>">
                    </div>
                    <div class="field">
                        <label for="register-password">Password</label>
                        <input id="register-password" name="password" type="password" required minlength="8" maxlength="100" autocomplete="new-password">
                    </div>
                    <div class="field">
                        <label for="confirmPassword">Confirm password</label>
                        <input id="confirmPassword" name="confirmPassword" type="password" required minlength="8" maxlength="100" autocomplete="new-password">
                    </div>
                    <button type="submit" class="button">
                        Create teacher account
                    </button>
                </form>
                <p class="auth-switch">
                    Already have an account?
                    <a data-auth-page="login" href="${pageContext.request.contextPath}/login">Sign in</a>
                </p>
            </div>
        </section>
        <div class="spine" aria-hidden="true"></div>
        <div class="turn-shadow" aria-hidden="true"></div>
        <div class="turn-layer" inert aria-hidden="true" hidden></div>
    </div>
</main>
</body>
</html>
