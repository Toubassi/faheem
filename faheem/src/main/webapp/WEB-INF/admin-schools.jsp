<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Schools | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Schools</h1>
        <p>Each school has a subscription plan. Teachers belong to a school; students belong to their teachers' school.</p>
    </div>

    <%@ include file="classroom-messages.jspf" %>

    <div class="grid gap-5">
        <details class="group panel"${not empty error ? ' open' : ''}>
            <summary class="flex min-h-[2.75rem] cursor-pointer list-none items-center justify-between gap-3 [&::-webkit-details-marker]:hidden">
                <span>
                    <span class="block font-display text-lg font-semibold">Add a school</span>
                    <span class="panel-note">The first payment is due on the start date.</span>
                </span>
                <span class="button">
                    <span class="group-open:hidden">+ New school</span><span class="hidden group-open:inline">Close</span>
                </span>
            </summary>
            <form method="post" action="<c:url value='/admin/schools'/>" class="stack-form mt-4 grid gap-4 md:grid-cols-2">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field md:col-span-2">
                    <label for="name">School name</label>
                    <input id="name" name="name" type="text" required minlength="2" maxlength="100" value="<c:out value='${schoolName}'/>">
                </div>
                <div class="field">
                    <label for="plan">Plan</label>
                    <select id="plan" name="plan" required>
                        <c:forEach var="plan" items="${plans}">
                            <option value="${plan.id}"${plan.id eq schoolPlan ? ' selected' : ''}><c:out value="${plan.label}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="price">Price per payment (USD)</label>
                    <input id="price" name="price" type="number" required min="0.01" step="0.01" value="<c:out value='${schoolPrice}'/>">
                </div>
                <div class="field">
                    <label for="startDate">Start date</label>
                    <input id="startDate" name="startDate" type="date" required value="<c:out value='${empty schoolStart ? today : schoolStart}'/>">
                </div>
                <div class="actions md:col-span-2"><button type="submit" class="button">Create school</button></div>
            </form>
        </details>

        <section class="panel">
            <div class="section-heading">
                <div><h2>All schools</h2><p class="panel-note">Open a school to edit it, manage its teachers or record a payment.</p></div>
                <span class="count"><c:out value="${accounts.size()}"/> total</span>
            </div>
            <c:choose>
                <c:when test="${empty accounts}">
                    <div class="empty-state"><p>No schools yet</p><p class="panel-note">Add the first one above.</p></div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table">
                            <thead>
                            <tr>
                                <th scope="col">School</th>
                                <th scope="col">Plan</th>
                                <th scope="col">Price</th>
                                <th scope="col">Teachers</th>
                                <th scope="col">Students</th>
                                <th scope="col">Paid</th>
                                <th scope="col">Next due</th>
                                <th scope="col">Status</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="account" items="${accounts}">
                                <tr>
                                    <td><a class="user-link" href="<c:url value='/admin/schools/${account.id}'/>"><c:out value="${account.name}"/></a></td>
                                    <td><c:out value="${account.plan.label}"/></td>
                                    <td><fmt:formatNumber value="${account.price}" pattern="$#,##0.00"/></td>
                                    <td><c:out value="${account.teacherCount}"/></td>
                                    <td><c:out value="${account.studentCount}"/></td>
                                    <td><fmt:formatNumber value="${account.totalPaid}" pattern="$#,##0.00"/></td>
                                    <td><c:out value="${account.nextDue}"/></td>
                                    <td><%@ include file="admin-status-badge.jspf" %></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</body>
</html>
