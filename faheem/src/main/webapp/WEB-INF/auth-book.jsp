<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<%-- Nobody has chosen a theme before signing in, so the page follows the
     device: theme-boot.js turns "auto" into light or dark. --%>
<html lang="en" data-theme="auto">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:choose><c:when test="${currentPage eq 'register'}">Teacher accounts</c:when><c:otherwise>Sign in</c:otherwise></c:choose> | Faheem</title>
    <%-- was layout/head.jspf --%>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Fredoka:wght@500;600;700&amp;family=Nunito:wght@500;700;800&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/auth-book.css'/>">
    <script src="<c:url value='/js/auth-book.js'/>" defer></script>
</head>
<body class="auth-body">
<%@ include file="student-game-icons.jspf" %>
<%-- Shapes used only by the map below: the island, a palm tree and the compass. --%>
<svg width="0" height="0" style="position: absolute" aria-hidden="true" focusable="false">
    <symbol id="map-island" viewBox="0 0 120 60"><g stroke="var(--game-line)" stroke-width="2.6" stroke-linejoin="round">
        <path fill="#fff" fill-opacity=".45" stroke="none" d="M60 8c36 0 60 10 60 26S94 60 60 60 0 50 0 34 24 8 60 8Z"/>
        <path fill="#f2c879" d="M60 10c30 0 50 8 50 21S88 53 60 53 10 44 10 31s20-21 50-21Z"/>
        <path fill="var(--island, #5fd08a)" d="M58 6c26-2 45 6 45 17 0 12-14 13-24 17-9 4-18 3-28 0-12-3-34-3-34-16C17 12 35 7 58 6Z"/>
        <path fill="none" stroke="#fff" stroke-opacity=".5" d="M30 18c5-4 12-6 20-6.5"/></g>
    </symbol>
    <symbol id="map-palm" viewBox="0 0 32 40"><g stroke="var(--game-line)" stroke-width="2.2" stroke-linejoin="round" stroke-linecap="round">
        <path fill="#a85a2c" d="M14 38c1-9 1-15-.5-23l3.5-.5c2 8 2.5 14 2 23.5Z"/>
        <path fill="#22a865" d="M15 14C11 8 5 8 2 13c5-1 8 0 13 1ZM15 14c0-7 6-11 12-8-5 2-8 4-12 8ZM15 14c6-3 13-1 14 5-5-3-9-4-14-5ZM15 14c-6 1-10 5-9 11 2-5 5-8 9-11Z"/></g>
    </symbol>
    <symbol id="map-compass" viewBox="0 0 40 40"><g stroke="var(--game-line)" stroke-width="1.8" stroke-linejoin="round">
        <circle cx="20" cy="20" r="16" fill="#fff6dd"/><path fill="#fbbf24" d="m4 20 16-4 16 4-16 4Z"/>
        <path fill="#ff6b5e" d="m20 4 4 16h-8Z"/><path fill="#fff" d="m20 36 4-16h-8Z"/></g>
    </symbol>
</svg>
<%-- Game icons floating in the corners; hidden on small screens (auth-book.css). --%>
<div class="floaters" aria-hidden="true">
    <svg class="floater floater-castle"><use href="#game-home"></use></svg>
    <svg class="floater floater-trophy"><use href="#game-trophy"></use></svg>
    <svg class="floater floater-chest"><use href="#game-chest"></use></svg>
    <svg class="floater floater-robot"><use href="#game-robot"></use></svg>
</div>
<main class="book-scene">
    <%-- The cover opens on the sign-in page only, and not again after a wrong password. --%>
    <div id="auth-book" class="book-spread<c:if test="${param.error != null or currentPage ne 'login'}"> no-cover</c:if>" data-current-page="<c:out value='${currentPage}'/>">
        <%-- Page 1: the map of the school world. The islands are placed in % so the
             same map fits a tall book page and a short phone strip. --%>
        <div class="book-leaf leaf-left" aria-hidden="true">
            <div class="school-map">
                <svg class="map-sea">
                    <defs><pattern id="map-waves" width="64" height="44" patternUnits="userSpaceOnUse">
                        <path d="M6 12q5-5 10 0t10 0M38 34q5-5 10 0t10 0"/>
                    </pattern></defs>
                    <rect width="100%" height="100%" fill="url(#map-waves)"/>
                </svg>
                <%-- The dots are always there; the mask uncovers them along the same path. --%>
                <svg class="map-trail" viewBox="0 0 100 100" preserveAspectRatio="none">
                    <defs><mask id="trail-mask" maskUnits="userSpaceOnUse" x="0" y="0" width="100" height="100">
                        <path class="trail-reveal" pathLength="1" d="M22 24C40 8 60 8 78 24C86 40 66 42 50 52C34 60 12 62 22 82C40 98 60 96 78 82"/>
                    </mask></defs>
                    <g mask="url(#trail-mask)"><path class="trail-dots" d="M22 24C40 8 60 8 78 24C86 40 66 42 50 52C34 60 12 62 22 82C40 98 60 96 78 82"/></g>
                </svg>
                <svg class="map-compass"><use href="#map-compass"></use></svg>
                <div class="island island-subjects">
                    <svg viewBox="0 0 120 86"><use href="#map-island" x="0" y="26" width="120" height="60"></use><use href="#map-palm" x="84" y="16" width="26" height="32"></use><use href="#game-book" x="35" y="4" width="50" height="50"></use></svg>
                    <span>Subjects</span>
                </div>
                <div class="island island-leaderboard">
                    <svg viewBox="0 0 120 86"><use href="#map-island" x="0" y="26" width="120" height="60"></use><use href="#game-trophy" x="35" y="4" width="50" height="50"></use></svg>
                    <span>Leaderboard</span>
                </div>
                <div class="island island-castle">
                    <svg viewBox="0 0 120 86"><use href="#map-island" x="0" y="26" width="120" height="60"></use><use href="#game-home" x="35" y="4" width="50" height="50"></use></svg>
                    <span>Faheem Castle</span>
                </div>
                <div class="island island-tutor">
                    <svg viewBox="0 0 120 86"><use href="#map-island" x="0" y="26" width="120" height="60"></use><use href="#game-robot" x="35" y="4" width="50" height="50"></use></svg>
                    <span>AI Tutor</span>
                </div>
                <div class="island island-shop">
                    <svg viewBox="0 0 120 86"><use href="#map-island" x="0" y="26" width="120" height="60"></use><use href="#map-palm" x="12" y="18" width="24" height="30"></use><use href="#game-chest" x="35" y="4" width="50" height="50"></use></svg>
                    <span>Shop</span>
                </div>
            </div>
            <span class="page-number">1</span>
        </div>
        <div class="book-leaf leaf-right" aria-hidden="true">
            <div>
                <p class="eyebrow">For teachers</p>
                <p class="leaf-title">Make room for every student to grow.</p>
                <ul class="leaf-list">
                    <li><span class="leaf-icon"><svg><use href="#game-hundred"></use></svg></span><span><strong>Set assessments</strong>Write your own, then review every answer.</span></li>
                    <li><span class="leaf-icon"><svg><use href="#game-map"></use></svg></span><span><strong>Plan learning paths</strong>Choose the right order for each student.</span></li>
                    <li><span class="leaf-icon"><svg><use href="#game-search"></use></svg></span><span><strong>Know who needs help</strong>See progress for each student and subject.</span></li>
                </ul>
            </div>
            <span class="page-number">4</span>
        </div>
        <section class="auth-page auth-front" data-page="login" aria-labelledby="login-title"<c:if test="${currentPage ne 'login'}"> inert aria-hidden="true"</c:if>>
            <div class="page-content">
                <h1 id="login-title" tabindex="-1" class="game-title">Faheem</h1>
                <p class="game-tagline">Your learning adventure starts here</p>

                <c:if test="${param.error != null}">
                    <div role="alert" class="notice notice-error">
                        That username or password is not right. Check both and try again.
                    </div>
                </c:if>

                <%-- One form signs everybody in. These buttons only change the label and the
                     hint of the first field (auth-book.js), so they need JavaScript to show. --%>
                <div class="role-picker" role="group" aria-label="I am a" data-role-picker hidden>
                    <button type="button" class="role-button" aria-pressed="true" data-role="student"><svg aria-hidden="true"><use href="#game-student"></use></svg>Student</button>
                    <button type="button" class="role-button" aria-pressed="false" data-role="teacher"><svg aria-hidden="true"><use href="#game-teacher"></use></svg>Teacher</button>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/login" class="stack-form">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="field">
                        <label for="identifier" data-identifier-label>Email or username</label>
                        <input id="identifier" name="identifier" type="text" required autocomplete="username"
                               placeholder="you@example.com or student123" aria-describedby="identifier-hint">
                        <p id="identifier-hint" class="field-hint" data-identifier-hint>Students use their username. Teachers and admins use their email.</p>
                    </div>
                    <div class="field">
                        <label for="login-password">Password</label>
                        <div class="password-field">
                            <input id="login-password" name="password" type="password" required autocomplete="current-password">
                            <%-- auth-book.js shows this button and switches the field. --%>
                            <button type="button" class="password-toggle" aria-controls="login-password" aria-pressed="false" aria-label="Show password" data-password-toggle hidden>Show</button>
                        </div>
                    </div>
                    <button type="submit" class="start-button" aria-label="Start: sign in">
                        <svg viewBox="0 0 20 20" aria-hidden="true"><path d="M4 2.5v15L17.5 10Z"/></svg>START
                    </button>
                </form>
                <p class="auth-switch">
                    Teacher without an account?
                    <a data-auth-page="register" href="${pageContext.request.contextPath}/register">How to get one</a>
                </p>
            </div>
            <span class="page-number" aria-hidden="true">2</span>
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
            <span class="page-number" aria-hidden="true">3</span>
        </section>
        <div class="spine" aria-hidden="true"></div>
        <div class="turn-shadow" aria-hidden="true"></div>
        <div class="turn-layer" inert aria-hidden="true" hidden></div>
        <%-- The cover lies on the right page and swings open. CSS only, and clicks go through it. --%>
        <div class="book-cover" aria-hidden="true">
            <div class="cover-face cover-front">
                <img src="<c:url value='/images/faheem-mark.svg'/>" width="96" height="96" alt="">
                <span class="cover-ar" lang="ar" dir="rtl">&#x641;&#x64E;&#x647;&#x650;&#x64A;&#x645;</span>
                <span class="cover-en">Faheem</span>
            </div>
            <div class="cover-face cover-inside"></div>
        </div>
    </div>
</main>
</body>
</html>
