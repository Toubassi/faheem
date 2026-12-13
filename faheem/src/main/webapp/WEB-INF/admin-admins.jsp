<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Admins | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Admins</h1>
        <p>Admins sign in on the normal sign-in page with their email. Any admin can add another one here.</p>
    </div>

    <%@ include file="classroom-messages.jspf" %>
    <c:if test="${not empty errors}">
        <div role="alert" class="notice notice-error">
            <ul><c:forEach var="error" items="${errors}"><li><c:out value="${error}"/></li></c:forEach></ul>
        </div>
    </c:if>

    <div class="grid gap-5">
        <details class="group panel"${not empty errors ? ' open' : ''}>
            <summary class="flex min-h-[2.75rem] cursor-pointer list-none items-center justify-between gap-3 [&::-webkit-details-marker]:hidden">
                <span>
                    <span class="block font-display text-lg font-semibold">Add an admin</span>
                    <span class="panel-note">Give them full access to this dashboard. Use an email no teacher uses.</span>
                </span>
                <span class="button">
                    <span class="group-open:hidden">+ New admin</span><span class="hidden group-open:inline">Close</span>
                </span>
            </summary>
            <form method="post" action="<c:url value='/admin/admins'/>" class="stack-form mt-4 grid gap-4 md:grid-cols-2">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field md:col-span-2">
                    <label for="email">Admin email</label>
                    <input id="email" name="email" type="email" required maxlength="120" autocomplete="off" value="<c:out value='${form.email}'/>">
                </div>
                <div class="field">
                    <label for="password">Temporary password</label>
                    <input id="password" name="password" type="password" required minlength="8" maxlength="72" autocomplete="new-password">
                </div>
                <div class="field">
                    <label for="confirmPassword">Confirm password</label>
                    <input id="confirmPassword" name="confirmPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password">
                </div>
                <div class="actions md:col-span-2"><button type="submit" class="button">Create admin account</button></div>
            </form>
        </details>

        <section class="panel">
            <div class="section-heading">
                <h2>All admins</h2>
                <span class="count"><c:out value="${admins.size()}"/> total</span>
            </div>
            <div class="table-wrap">
                <table class="student-table">
                    <thead><tr><th scope="col">Email</th><th scope="col">Created</th></tr></thead>
                    <tbody>
                    <c:forEach var="admin" items="${admins}">
                        <tr>
                            <td><c:out value="${admin.email}"/><c:if test="${admin.email eq pageContext.request.userPrincipal.name}"> <span class="panel-note">(you)</span></c:if></td>
                            <td><c:out value="${admin.createdAt.toLocalDate()}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>
    </div>
</main>
</body>
</html>
