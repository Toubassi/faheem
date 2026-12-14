<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Admin dashboard | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body>
<%@ include file="admin-navigation.jspf" %>
<main id="main-content" tabindex="-1" class="workspace grid gap-5">
    <h1 class="font-display text-3xl font-semibold">Admin dashboard</h1>
    <dl class="grid grid-cols-2 gap-3 lg:grid-cols-5">
        <div class="panel"><dt><a href="<c:url value='/admin/data?dataset=TEACHERS'/>">Teachers</a></dt><dd class="text-2xl font-semibold"><c:out value="${overview.teachers()}"/></dd></div>
        <div class="panel"><dt><a href="<c:url value='/admin/data?dataset=STUDENTS'/>">Students</a></dt><dd class="text-2xl font-semibold"><c:out value="${overview.students()}"/></dd></div>
        <div class="panel"><dt><a href="<c:url value='/admin/data?dataset=ASSESSMENTS'/>">Assessments</a></dt><dd class="text-2xl font-semibold"><c:out value="${overview.assessments()}"/></dd></div>
        <div class="panel"><dt><a href="<c:url value='/admin/data?dataset=REPORTS'/>">Open question reports</a></dt><dd class="text-2xl font-semibold"><c:out value="${overview.openReports()}"/></dd></div>
        <div class="panel"><dt><a href="<c:url value='/admin/data?dataset=SHOP'/>">In-game gold spent</a></dt><dd class="text-2xl font-semibold"><c:out value="${overview.goldSpent()}"/></dd></div>
    </dl>

    <section id="cash" class="panel" aria-labelledby="cash-heading">
        <div class="section-heading"><h2 id="cash-heading">Cash revenue</h2><a href="<c:url value='/admin/data?dataset=CASH'/>">View cash ledger</a></div>
        <c:choose>
            <c:when test="${empty totals}"><p class="panel-note">No cash transactions have been recorded.</p></c:when>
            <c:otherwise>
                <div class="table-wrap" tabindex="0" role="region" aria-label="Cash totals by currency">
                    <table class="student-table">
                        <thead><tr><th scope="col">Currency</th><th scope="col">Payments</th><th scope="col">Refunds</th><th scope="col">Net</th></tr></thead>
                        <tbody><c:forEach var="total" items="${totals}"><tr>
                            <th scope="row"><c:out value="${total[0]}"/></th>
                            <td><fmt:formatNumber value="${total[1]}" maxFractionDigits="4"/></td>
                            <td><fmt:formatNumber value="${total[2]}" maxFractionDigits="4"/></td>
                            <td><fmt:formatNumber value="${total[3]}" maxFractionDigits="4"/></td>
                        </tr></c:forEach></tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        <c:if test="${not empty cashError}"><p class="notice notice-error" role="alert"><c:out value="${cashError}"/></p></c:if>
        <c:if test="${not empty cashStatus}"><p class="notice" role="status"><c:out value="${cashStatus}"/></p></c:if>
        <form class="stack-form" method="post" action="<c:url value='/admin/cash'/>">
            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
            <input type="hidden" name="id" value="<c:out value='${cashId}'/>">
            <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
                <div class="field"><label for="cash-type">Transaction type</label><select id="cash-type" name="type">
                    <option value="PAYMENT">Payment</option><option value="REFUND"${cashType eq 'REFUND' ? ' selected' : ''}>Refund</option>
                </select></div>
                <div class="field"><label for="cash-date">Date</label><input id="cash-date" name="date" type="date" min="1900-01-01" max="${today}" value="<c:out value='${cashDate}'/>" required></div>
                <div class="field"><label for="cash-currency">Currency code</label><input id="cash-currency" name="currency" required minlength="3" maxlength="3" pattern="[A-Za-z]{3}" value="<c:out value='${cashCurrency}'/>"></div>
                <div class="field"><label for="cash-amount">Amount</label><input id="cash-amount" name="amount" inputmode="decimal" pattern="[0-9]{1,14}([.][0-9]{1,4})?" maxlength="19" value="<c:out value='${cashAmount}'/>" required></div>
            </div>
            <div class="field"><label for="cash-note">Note (optional)</label><input id="cash-note" name="note" maxlength="200" value="<c:out value='${cashNote}'/>"></div>
            <div class="actions"><button class="button" type="submit">Record cash transaction</button></div>
        </form>
    </section>

    <section class="panel" aria-labelledby="records-heading">
        <h2 id="records-heading">Platform records</h2>
        <ul class="mt-3 flex flex-wrap gap-2">
            <c:forEach var="dataset" items="${datasets}">
                <c:url var="datasetUrl" value="/admin/data"><c:param name="dataset" value="${dataset.name()}"/></c:url>
                <li><a class="button button-outline" href="<c:out value='${datasetUrl}'/>"><c:out value="${dataset.title}"/></a></li>
            </c:forEach>
        </ul>
    </section>

    <section id="errors" class="panel" aria-labelledby="errors-heading">
        <h2 id="errors-heading">Recent server errors</h2>
        <c:choose>
            <c:when test="${empty incidents}"><p class="panel-note">No server errors recorded since startup.</p></c:when>
            <c:otherwise>
                <div class="table-wrap" tabindex="0" role="region" aria-label="Recent server errors">
                    <table class="student-table">
                        <thead><tr><th scope="col">Time (UTC)</th><th scope="col">Error</th><th scope="col">Reference</th><th scope="col">Review</th></tr></thead>
                        <tbody><c:forEach var="incident" items="${incidents}">
                            <tr><td><c:out value="${incident.time()}"/></td>
                                <td><c:out value="${incident.operation()}"/> · <c:out value="${incident.status()}"/> <c:out value="${incident.type()}"/></td>
                                <td><c:out value="${incident.reference()}"/></td>
                                <td><c:choose><c:when test="${incident.acknowledged()}">Acknowledged</c:when><c:otherwise>
                                    <form method="post" action="<c:url value='/admin/errors/${incident.reference()}/acknowledge'/>">
                                        <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                        <button class="button button-outline" type="submit">Acknowledge</button>
                                    </form>
                                </c:otherwise></c:choose></td>
                            </tr>
                        </c:forEach></tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
