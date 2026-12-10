<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/themes.css">
    <script src="${pageContext.request.contextPath}/js/theme-boot.js"></script>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Theme | Faheem</title>
    <link rel="icon" type="image/svg+xml" href="<c:url value='/images/faheem-mark.svg'/>">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Cairo:wght@700&amp;family=Inter:wght@400;500;600;700&amp;family=JetBrains+Mono:wght@500;700&amp;family=Poppins:wght@600;700&amp;display=swap">
    <link rel="stylesheet" href="<c:url value='/css/faheem.css'/>">
    <%-- the shared navbar is styled by these two; without them the bar on
         this page would not match the rest of the app --%>
    <link rel="stylesheet" href="<c:url value='/css/classroom.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/student-dashboard.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/themes-picker.css'/>">
</head>
<body>
<c:set var="studentSection" value="theme"/>
<%@ include file="student-classroom-nav.jspf" %>

<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Make it yours</p>
        <h1>Theme</h1>
        <p>Each theme changes the colours, the corners and the typeface. Your choice follows you to any device.</p>
    </div>

    <c:if test="${not empty status}"><div class="notice" role="status"><c:out value="${status}"/></div></c:if>
    <c:if test="${not empty error}"><div class="notice notice-error" role="alert"><c:out value="${error}"/></div></c:if>

    <section class="panel">
        <div class="section-heading">
            <div>
                <h2>Choose a theme</h2>
                <p class="panel-note">All themes are open to everyone.</p>
            </div>
        </div>

        <div class="theme-grid">
            <c:forEach var="theme" items="${themes}">
                <form method="post" action="<c:url value='${themesPath}'/>" class="theme-card-form">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <input type="hidden" name="theme" value="<c:out value='${theme.id}'/>">

                    <%-- data-theme on the card itself, so the whole card is a
                         preview: that theme's colours, corner radius, border
                         weight, shadow and heading font, scoped to this card. --%>
                    <button type="submit" data-theme="<c:out value='${theme.id}'/>"
                            class="theme-card<c:if test='${theme.id eq chosen}'> is-chosen</c:if>">

                        <span class="theme-swatch" aria-hidden="true">
                            <span class="swatch-bar swatch-brand"></span>
                            <span class="swatch-bar swatch-good"></span>
                            <span class="swatch-bar swatch-xp"></span>
                            <span class="swatch-bar swatch-warn"></span>
                        </span>

                        <span class="theme-name"><c:out value="${theme.label}"/></span>
                        <span class="theme-blurb"><c:out value="${theme.blurb}"/></span>

                        <c:if test="${theme.id eq chosen}">
                            <span class="theme-state is-current">In use</span>
                        </c:if>
                    </button>
                </form>
            </c:forEach>
        </div>

        <p class="panel-note theme-footnote">
            "Match my device" follows your system's light or dark setting, so it changes on its own
            when your device does - at sunset, if your device is set to switch then.
        </p>
    </section>
</main>
</body>
</html>
