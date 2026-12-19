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
    <script src="<c:url value='/js/splash-boot.js'/>"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:choose><c:when test="${currentPage eq 'register'}">Teacher accounts</c:when><c:otherwise>Sign in</c:otherwise></c:choose> | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Baloo+2:wght@600;700;800&amp;family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/auth-book.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/splash.css'/>">
    <script src="<c:url value='/js/auth-book.js'/>" defer></script>
    <script src="<c:url value='/js/splash.js'/>" defer></script>
</head>
<body class="auth-body">
<%-- The opening book: once per browser session (splash-boot.js, splash.js, splash.css). --%>
<div class="splash" aria-hidden="true" data-splash>
    <div class="splash-glow"></div>
    <div class="splash-book">
        <div class="splash-back"></div>
        <div class="splash-block"></div>
        <div class="splash-page p3"></div>
        <div class="splash-page p2"></div>
        <div class="splash-page p1"></div>
        <div class="splash-cover">
            <div class="splash-face splash-front">
                <img src="<c:url value='/images/faheem-mark.svg'/>" alt="">
                <span class="splash-ar" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
                <span class="splash-en">Faheem</span>
            </div>
            <div class="splash-face splash-inside"></div>
        </div>
    </div>
</div>
<%-- School doodles on the desk around the book; only on wide screens (auth-book.css). --%>
<div class="desk-doodles" aria-hidden="true">
    <svg class="doodle-pencil" viewBox="0 0 64 64"><path d="M10 54l4-14L44 10l10 10-30 30-14 4Z"/><path d="M38 16l10 10M14 40l10 10"/></svg>
    <svg class="doodle-atom" viewBox="0 0 64 64"><circle cx="32" cy="32" r="4"/><ellipse cx="32" cy="32" rx="26" ry="10" transform="rotate(30 32 32)"/><ellipse cx="32" cy="32" rx="26" ry="10" transform="rotate(-30 32 32)"/><ellipse cx="32" cy="32" rx="10" ry="26"/></svg>
    <svg class="doodle-ruler" viewBox="0 0 64 64"><path d="M8 56V10l46 46H8Z"/><path d="M18 46V34l12 12H18Z"/></svg>
    <svg class="doodle-star" viewBox="0 0 64 64"><path d="M32 8l7 16 17 2-13 12 4 18-15-9-15 9 4-18L8 26l17-2 7-16Z"/></svg>
</div>
<main class="book-scene">
    <div id="auth-book" class="book-spread" data-current-page="<c:out value='${currentPage}'/>">
        <div class="book-leaf leaf-left" aria-hidden="true">
            <div>
                <p class="eyebrow">Learn smarter. Grow faster.</p>
                <p class="leaf-title">A place to learn at your own pace.</p>
                <ul class="leaf-list">
                    <li><span class="leaf-icon">&#x1F3AF;</span><span><strong>Practise step by step</strong>Follow the path your teacher made for you.</span></li>
                    <li><span class="leaf-icon">&#x1F4C8;</span><span><strong>See yourself improve</strong>Watch your progress grow in every subject.</span></li>
                    <li><span class="leaf-icon">&#x1F525;</span><span><strong>Keep your streak</strong>Earn XP, badges and gold as you learn.</span></li>
                </ul>
            </div>
        </div>
        <div class="book-leaf leaf-right" aria-hidden="true">
            <div>
                <p class="eyebrow">For teachers</p>
                <p class="leaf-title">Make room for every student to grow.</p>
                <ul class="leaf-list">
                    <li><span class="leaf-icon">&#x1F4DD;</span><span><strong>Set assessments</strong>Write your own, then review every answer.</span></li>
                    <li><span class="leaf-icon">&#x1F5FA;&#xFE0F;</span><span><strong>Plan learning paths</strong>Choose the right order for each student.</span></li>
                    <li><span class="leaf-icon">&#x1F440;</span><span><strong>Know who needs help</strong>See progress for each student and subject.</span></li>
                </ul>
            </div>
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
                <h1 id="login-title" tabindex="-1" class="auth-title">Welcome back!</h1>
                <p class="auth-description"><strong>Students:</strong> sign in with your username.<br><strong>Teachers and admins:</strong> use your email.</p>

                <c:if test="${param.error != null}">
                    <div role="alert" class="notice notice-error">
                        That username or password is not right. Check both and try again.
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
                        <div class="password-field">
                            <input id="login-password" name="password" type="password" required autocomplete="current-password">
                            <%-- auth-book.js shows this button and switches the field. --%>
                            <button type="button" class="password-toggle" aria-controls="login-password" aria-pressed="false" aria-label="Show password" data-password-toggle hidden>Show</button>
                        </div>
                    </div>
                    <button type="submit" class="button">
                        Sign in
                    </button>
                </form>
                <p class="auth-switch">
                    Teacher without an account?
                    <a data-auth-page="register" href="${pageContext.request.contextPath}/register">How to get one</a>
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
                <h1 id="register-title" tabindex="-1" class="auth-title">Need a teacher account?</h1>
                <p class="auth-description">Your admin sets it up, then you add student accounts for your class.</p>

                <%-- Registration is closed: only the admin creates teacher accounts. --%>
                <div role="status" class="notice">
                    Teacher accounts are created by your school's Faheem admin.
                    Ask them for an account, then sign in with the email and password they give you.
                </div>
                <%-- A plain mailto: link opens the visitor's own email app, addressed to
                     the contact inbox with the three Faheem admins copied in. Nothing is
                     sent by the server. --%>
                <p class="auth-switch">
                    No admin at your school yet?
                    <a href="mailto:contact@faheem.com?cc=emil@faheem.com,bashar@faheem.com,yousef@faheem.com&amp;subject=Faheem%20teacher%20account" data-contact-us>Contact us</a>
                </p>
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
