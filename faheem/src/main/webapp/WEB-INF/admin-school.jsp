<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>School | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <a href="<c:url value='/admin/schools'/>">&larr; All schools</a>
        <h1><c:out value="${school.name}"/></h1>
        <p><c:out value="${account.plan.label}"/> plan &middot; <fmt:formatNumber value="${school.price}" pattern="$#,##0.00"/> per payment
            &middot; <c:out value="${account.teacherCount}"/> teachers &middot; <c:out value="${account.studentCount}"/> students</p>
    </header>

    <%@ include file="classroom-messages.jspf" %>

    <div class="grid gap-4 sm:grid-cols-3">
        <div class="panel"><p class="panel-note">Total paid</p>
            <p class="font-display text-3xl font-semibold"><fmt:formatNumber value="${account.totalPaid}" pattern="$#,##0.00"/></p></div>
        <div class="panel"><p class="panel-note">Paid through</p>
            <p class="font-display text-3xl font-semibold"><c:out value="${empty account.paidThrough ? '-' : account.paidThrough}"/></p></div>
        <div class="panel"><p class="panel-note">Next payment due</p>
            <p class="font-display text-3xl font-semibold"><c:out value="${account.nextDue}"/></p>
            <p class="mt-1"><%@ include file="admin-status-badge.jspf" %></p></div>
    </div>

    <div class="mt-5 grid gap-5 lg:grid-cols-2">
        <section class="panel" id="payments" aria-labelledby="payments-title">
            <h2 id="payments-title">Payments</h2>
            <h3 class="mt-3 font-semibold">Record a payment</h3>
            <p class="panel-note">Filled in with the next period of the plan. Change anything that is different.</p>
            <form method="post" action="<c:url value='/admin/schools/${school.id}/payments'/>" class="stack-form mt-2 grid gap-3 sm:grid-cols-2">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field"><label for="amount">Amount (USD)</label>
                    <input id="amount" name="amount" type="number" required min="0.01" step="0.01" value="${suggested.amount}"></div>
                <div class="field"><label for="paidDate">Paid on</label>
                    <input id="paidDate" name="paidDate" type="date" required value="${suggested.paidDate}"></div>
                <div class="field"><label for="periodStart">Covers from</label>
                    <input id="periodStart" name="periodStart" type="date" required value="${suggested.periodStart}"></div>
                <div class="field"><label for="periodEnd">Covers until</label>
                    <input id="periodEnd" name="periodEnd" type="date" required value="${suggested.periodEnd}"></div>
                <div class="actions sm:col-span-2"><button class="button" type="submit">Record payment</button></div>
            </form>

            <h3 class="mt-5 font-semibold">History</h3>
            <c:choose>
                <c:when test="${empty payments}"><p class="panel-note mt-1">No payments yet.</p></c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table">
                            <thead><tr><th scope="col">Paid on</th><th scope="col">Amount</th><th scope="col">Covers</th></tr></thead>
                            <tbody>
                            <c:forEach var="payment" items="${payments}">
                                <tr>
                                    <td><c:out value="${payment.paidDate}"/></td>
                                    <td><fmt:formatNumber value="${payment.amount}" pattern="$#,##0.00"/></td>
                                    <td><c:out value="${payment.periodStart}"/> to <c:out value="${payment.periodEnd}"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <div class="grid content-start gap-5">
            <section class="panel" id="teachers" aria-labelledby="teachers-title">
                <h2 id="teachers-title">Teachers</h2>
                <p class="panel-note">Their students count as this school's students.</p>
                <c:choose>
                    <c:when test="${empty schoolTeachers}"><p class="panel-note mt-2">No teachers in this school yet.</p></c:when>
                    <c:otherwise>
                        <ul class="data-list mt-2">
                            <c:forEach var="teacher" items="${schoolTeachers}">
                                <li class="subject-topic teacher-row">
                                    <span><strong><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/></strong>
                                        <span class="panel-note block"><c:out value="${teacher.email}"/></span></span>
                                    <form class="actions" method="post" action="<c:url value='/admin/schools/${school.id}/teachers/${teacher.id}/remove'/>">
                                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                        <button type="submit" class="button button-outline" data-confirm="Unassign this teacher? They will have no school."
                                                aria-label="Unassign <c:out value='${teacher.firstName}'/> <c:out value='${teacher.lastName}'/>">Unassign</button>
                                    </form>
                                </li>
                            </c:forEach>
                        </ul>
                    </c:otherwise>
                </c:choose>
                <c:if test="${not empty otherTeachers}">
                    <form method="post" action="<c:url value='/admin/schools/${school.id}/teachers'/>" class="stack-form mt-3">
                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                        <div class="field">
                            <label for="teacherId">Add a teacher</label>
                            <select id="teacherId" name="teacherId" required>
                                <c:forEach var="teacher" items="${otherTeachers}">
                                    <option value="${teacher.id}"><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/>
                                        (<c:out value="${empty teacher.school ? 'no school' : 'moves from '.concat(teacher.school.name)}"/>)</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="actions"><button class="button" type="submit">Add to school</button></div>
                    </form>
                </c:if>
            </section>

            <section class="panel" aria-labelledby="edit-title">
                <h2 id="edit-title">Edit school</h2>
                <form method="post" action="<c:url value='/admin/schools/${school.id}'/>" class="stack-form mt-2 grid gap-3 sm:grid-cols-2">
                    <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                    <div class="field sm:col-span-2"><label for="name">School name</label>
                        <input id="name" name="name" type="text" required minlength="2" maxlength="100" value="<c:out value='${school.name}'/>"></div>
                    <div class="field"><label for="plan">Plan</label>
                        <select id="plan" name="plan" required>
                            <c:forEach var="plan" items="${plans}">
                                <option value="${plan.id}"${plan.id eq school.plan ? ' selected' : ''}><c:out value="${plan.label}"/></option>
                            </c:forEach>
                        </select></div>
                    <div class="field"><label for="price">Price per payment (USD)</label>
                        <input id="price" name="price" type="number" required min="0.01" step="0.01" value="${school.price}"></div>
                    <div class="field"><label for="startDate">Start date</label>
                        <input id="startDate" name="startDate" type="date" required value="${school.startDate}"></div>
                    <div class="actions sm:col-span-2"><button class="button" type="submit">Save changes</button></div>
                </form>
            </section>

            <section class="panel" aria-labelledby="delete-title">
                <h2 id="delete-title">Delete school</h2>
                <c:choose>
                    <c:when test="${account.teacherCount > 0 or account.paymentCount > 0}">
                        <div class="notice notice-error mt-2" role="status">
                            <p>This school cannot be deleted while:</p>
                            <ul>
                                <c:if test="${account.teacherCount > 0}"><li>it has <c:out value="${account.teacherCount}"/> teacher(s): move or unassign them first</li></c:if>
                                <c:if test="${account.paymentCount > 0}"><li>it has <c:out value="${account.paymentCount}"/> payment(s): they are kept so revenue stays complete</li></c:if>
                            </ul>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="panel-note">Nothing depends on this school, so it can be deleted.</p>
                        <form class="actions mt-2" method="post" action="<c:url value='/admin/schools/${school.id}/delete'/>">
                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                            <button class="button button-danger" type="submit" data-confirm="Delete this school for good?">Delete school</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </div>
</main>
</body>
</html>
