<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Revenue | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Revenue</h1>
        <p>Every recorded school payment, as of <c:out value="${today}"/>. A school is <strong>due soon</strong> when its next payment is due within 7 days, and <strong>overdue</strong> once that day has passed.</p>
    </div>

    <div class="grid gap-4 sm:grid-cols-3">
        <div class="panel"><p class="panel-note">Total revenue</p>
            <p class="font-display text-4xl font-semibold" data-total-revenue><fmt:formatNumber value="${totalRevenue}" pattern="$#,##0.00"/></p></div>
        <div class="panel"><p class="panel-note">This year</p>
            <p class="font-display text-4xl font-semibold"><fmt:formatNumber value="${revenueThisYear}" pattern="$#,##0.00"/></p></div>
        <div class="panel"><p class="panel-note">This month</p>
            <p class="font-display text-4xl font-semibold"><fmt:formatNumber value="${revenueThisMonth}" pattern="$#,##0.00"/></p></div>
    </div>

    <section class="panel mt-5" aria-labelledby="due-title">
        <h2 id="due-title">Due and overdue</h2>
        <c:choose>
            <c:when test="${empty needingPayment}"><p class="panel-note mt-2">Every school is paid up for the next 7 days.</p></c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table class="student-table" data-due-table>
                        <thead><tr><th scope="col">School</th><th scope="col">Plan</th><th scope="col">Amount due</th><th scope="col">Due on</th><th scope="col">Status</th></tr></thead>
                        <tbody>
                        <c:forEach var="account" items="${needingPayment}">
                            <tr>
                                <td><a class="user-link" href="<c:url value='/admin/schools/${account.id}#payments'/>"><c:out value="${account.name}"/></a></td>
                                <td><c:out value="${account.plan.label}"/></td>
                                <td><fmt:formatNumber value="${account.price}" pattern="$#,##0.00"/></td>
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

    <div class="mt-5 grid gap-5 lg:grid-cols-3">
        <section class="panel lg:col-span-2" aria-labelledby="per-school-title">
            <h2 id="per-school-title">Revenue per school</h2>
            <c:choose>
                <c:when test="${empty bySchool}"><p class="panel-note mt-2">No schools yet.</p></c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table" data-revenue-table>
                            <thead><tr><th scope="col">School</th><th scope="col">Payments</th><th scope="col">Total paid</th><th scope="col">Paid through</th><th scope="col">Status</th></tr></thead>
                            <tbody>
                            <c:forEach var="account" items="${bySchool}">
                                <tr>
                                    <td><a class="user-link" href="<c:url value='/admin/schools/${account.id}'/>"><c:out value="${account.name}"/></a></td>
                                    <td><c:out value="${account.paymentCount}"/></td>
                                    <td><fmt:formatNumber value="${account.totalPaid}" pattern="$#,##0.00"/></td>
                                    <td><c:out value="${empty account.paidThrough ? '-' : account.paidThrough}"/></td>
                                    <td><%@ include file="admin-status-badge.jspf" %></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" aria-labelledby="recent-title">
            <h2 id="recent-title">Latest payments</h2>
            <c:choose>
                <c:when test="${empty recentPayments}"><p class="panel-note mt-2">No payments recorded yet.</p></c:when>
                <c:otherwise>
                    <ul class="mt-2 grid gap-2">
                        <c:forEach var="payment" items="${recentPayments}">
                            <li class="flex items-baseline justify-between gap-3 border-b border-line pb-2 last:border-0">
                                <span><c:out value="${payment.school.name}"/><span class="panel-note block"><c:out value="${payment.paidDate}"/></span></span>
                                <span class="font-semibold"><fmt:formatNumber value="${payment.amount}" pattern="$#,##0.00"/></span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>
</body>
</html>
