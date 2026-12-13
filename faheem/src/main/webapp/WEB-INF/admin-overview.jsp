<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Admin overview | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Overview</h1>
        <p>Signed in as <strong><c:out value="${adminName}"/></strong>.</p>
    </div>

    <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <a class="panel no-underline text-ink hover:border-brand" href="<c:url value='/admin/revenue'/>">
            <p class="panel-note">Total revenue</p>
            <p class="font-display text-4xl font-semibold"><fmt:formatNumber value="${totalRevenue}" pattern="$#,##0.00"/></p>
            <p class="panel-note">This month: <fmt:formatNumber value="${revenueThisMonth}" pattern="$#,##0.00"/></p>
        </a>
        <a class="panel no-underline text-ink hover:border-brand" href="<c:url value='/admin/schools'/>">
            <p class="panel-note">Schools</p>
            <p class="font-display text-4xl font-semibold"><c:out value="${schoolCount}"/></p>
        </a>
        <a class="panel no-underline text-ink hover:border-brand" href="<c:url value='/admin/teachers'/>">
            <p class="panel-note">Teachers</p>
            <p class="font-display text-4xl font-semibold"><c:out value="${teacherCount}"/></p>
        </a>
        <a class="panel no-underline text-ink hover:border-brand" href="<c:url value='/admin/students'/>">
            <p class="panel-note">Students</p>
            <p class="font-display text-4xl font-semibold"><c:out value="${studentCount}"/></p>
        </a>
    </div>

    <c:if test="${not empty needingPayment}">
        <section class="panel mt-4 border-red-200" aria-labelledby="due-heading">
            <div class="section-heading">
                <h2 id="due-heading">Payments due</h2>
                <a class="button button-outline" href="<c:url value='/admin/revenue'/>">Open revenue</a>
            </div>
            <ul class="mt-2 grid gap-2">
                <c:forEach var="account" items="${needingPayment}">
                    <li class="flex items-baseline justify-between gap-3">
                        <a href="<c:url value='/admin/schools/${account.id}'/>"><c:out value="${account.name}"/></a>
                        <span class="${account.overdue ? 'font-semibold text-red-700' : 'text-amber-700'}">
                            <c:out value="${account.statusLabel}"/> &middot; due <c:out value="${account.nextDue}"/>
                        </span>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>

    <h2 class="mt-8 font-display text-xl font-semibold">Recent activity</h2>
    <div class="mt-3 grid gap-4 lg:grid-cols-3">
        <section class="panel" aria-labelledby="results-heading">
            <h3 id="results-heading" class="font-semibold">Latest assessment results</h3>
            <c:choose>
                <c:when test="${empty recentResults}"><p class="panel-note mt-2">No assessments taken yet.</p></c:when>
                <c:otherwise>
                    <ul class="mt-2 grid gap-2">
                        <c:forEach var="result" items="${recentResults}">
                            <li class="flex items-baseline justify-between gap-3 border-b border-line pb-2 last:border-0">
                                <span><strong><c:out value="${result.student.firstName}"/> <c:out value="${result.student.lastName}"/></strong>
                                    <span class="panel-note block"><c:out value="${result.subject.name}"/> &middot; <c:out value="${result.completedAt.toLocalDate()}"/></span></span>
                                <span class="font-semibold"><c:out value="${result.score}"/>%</span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" aria-labelledby="new-students-heading">
            <h3 id="new-students-heading" class="font-semibold">New students</h3>
            <c:choose>
                <c:when test="${empty newestStudents}"><p class="panel-note mt-2">No students yet.</p></c:when>
                <c:otherwise>
                    <ul class="mt-2 grid gap-2">
                        <c:forEach var="student" items="${newestStudents}">
                            <li class="flex items-baseline justify-between gap-3 border-b border-line pb-2 last:border-0">
                                <span><c:out value="${student.firstName}"/> <c:out value="${student.lastName}"/>
                                    <span class="panel-note block"><c:out value="${student.username}"/></span></span>
                                <span class="panel-note"><c:out value="${student.createdAt.toLocalDate()}"/></span>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
        <section class="panel" aria-labelledby="new-teachers-heading">
            <h3 id="new-teachers-heading" class="font-semibold">New teachers</h3>
            <c:choose>
                <c:when test="${empty newestTeachers}"><p class="panel-note mt-2">No teachers yet.</p></c:when>
                <c:otherwise>
                    <ul class="mt-2 grid gap-2">
                        <c:forEach var="teacher" items="${newestTeachers}">
                            <li class="flex items-baseline justify-between gap-3 border-b border-line pb-2 last:border-0">
                                <span><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/>
                                    <span class="panel-note block"><c:out value="${teacher.email}"/></span></span>
                                <span class="panel-note"><c:out value="${teacher.createdAt.toLocalDate()}"/></span>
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
