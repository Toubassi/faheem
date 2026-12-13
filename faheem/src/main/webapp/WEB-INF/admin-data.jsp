<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title><c:out value="${dataset.title}"/> | Faheem Admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body>
<%@ include file="admin-navigation.jspf" %>
<main id="main-content" tabindex="-1" class="workspace grid gap-4">
    <div>
        <a href="<c:url value='/admin/dashboard'/>">Admin dashboard</a>
        <h1 id="dataset-heading" class="mt-2 font-display text-3xl font-semibold"><c:out value="${dataset.title}"/></h1>
    </div>
    <c:set var="showAction" value="${dataset.name() eq 'CURRICULUM' or dataset.name() eq 'REPORTS'}"/>
    <section class="panel" aria-labelledby="dataset-heading">
        <c:choose>
            <c:when test="${empty rows}"><p>No records on this page.</p></c:when>
            <c:otherwise>
                <div class="table-wrap" tabindex="0" role="region" aria-labelledby="dataset-heading">
                    <table class="student-table">
                        <thead><tr>
                            <c:forEach var="heading" items="${dataset.headings}"><th scope="col"><c:out value="${heading}"/></th></c:forEach>
                            <c:if test="${showAction}"><th scope="col">Action</th></c:if>
                        </tr></thead>
                        <tbody><c:forEach var="row" items="${rows}"><tr>
                            <c:forEach var="cell" items="${row}"><td class="min-w-[5rem] whitespace-pre-wrap"><c:out value="${cell}" default="—"/></td></c:forEach>
                            <c:if test="${showAction}"><td>
                                <c:choose>
                                    <c:when test="${dataset.name() eq 'CURRICULUM'}">
                                        <a href="<c:url value='/admin/curriculum/${row[0]}'/>">Download file <c:out value="${row[0]}"/></a>
                                    </c:when>
                                    <c:when test="${not row[7]}">
                                        <form method="post" action="<c:url value='/admin/reports/${row[0]}/resolve'/>">
                                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                            <button type="submit" class="button button-outline">Resolve report</button>
                                        </form>
                                    </c:when>
                                </c:choose>
                            </td></c:if>
                        </tr></c:forEach></tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
        <nav class="actions mt-4" aria-label="Record pages">
            <c:if test="${pageNumber gt 0}">
                <c:url var="previousUrl" value="/admin/data"><c:param name="dataset" value="${dataset.name()}"/><c:param name="page" value="${pageNumber - 1}"/></c:url>
                <a class="button button-outline" href="<c:out value='${previousUrl}'/>">Previous</a>
            </c:if>
            <span>Page <c:out value="${pageNumber + 1}"/></span>
            <c:if test="${hasMore}">
                <c:url var="nextUrl" value="/admin/data"><c:param name="dataset" value="${dataset.name()}"/><c:param name="page" value="${pageNumber + 1}"/></c:url>
                <a class="button button-outline" href="<c:out value='${nextUrl}'/>">Next</a>
            </c:if>
        </nav>
    </section>
</main>
</body>
</html>
