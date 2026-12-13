<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- The teacher's assessments, grouped by subject. "locked" means a student
     already sent a try, so the questions can no longer change. --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Assessments | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="assessments"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title flex flex-wrap items-end justify-between gap-4">
        <div>
            <p class="eyebrow">Teacher</p>
            <h1>Assessments</h1>
            <p>Write your own questions or let Faheem AI draft them from your curriculum. Any number of questions.</p>
        </div>
        <c:if test="${not empty subjects}">
            <a class="button" href="<c:url value='/teacher/assessments/new'/>">+ New assessment</a>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${empty subjects}">
            <section class="panel text-center">
                <div class="text-5xl" aria-hidden="true">&#x1F4DA;</div>
                <h2 class="mt-2">Add a subject first</h2>
                <p class="panel-note mt-1">Every assessment belongs to one of your subjects.</p>
                <a class="button mt-4" href="<c:url value='/teacher/subjects'/>">Go to My Subjects</a>
            </section>
        </c:when>
        <c:otherwise>
            <c:forEach var="subject" items="${subjects}">
                <section class="mb-6" id="subject-${subject.id}">
                    <div class="mb-3 flex flex-wrap items-center justify-between gap-3">
                        <h2 class="font-fun text-2xl font-extrabold"><c:out value="${subject.name}"/></h2>
                        <a class="button button-outline" href="<c:url value='/teacher/assessments/new?subjectId=${subject.id}'/>">+ New in <c:out value="${subject.name}"/></a>
                    </div>
                    <c:set var="found" value="false"/>
                    <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                        <c:forEach var="row" items="${rows}">
                            <c:if test="${row.assessment().subject.id eq subject.id}">
                                <c:set var="found" value="true"/>
                                <c:set var="test" value="${row.assessment()}"/>
                                <article class="panel flex flex-col">
                                    <div class="flex flex-wrap gap-2">
                                        <c:choose>
                                            <c:when test="${test.published}"><span class="rounded-full bg-good-tint px-3 py-0.5 text-[14px] font-bold text-good-text">Published</span></c:when>
                                            <c:otherwise><span class="rounded-full bg-xp-tint px-3 py-0.5 text-[14px] font-bold text-xp-text">Draft</span></c:otherwise>
                                        </c:choose>
                                        <c:if test="${test.aiGenerated}"><span class="rounded-full bg-brand-tint px-3 py-0.5 text-[14px] font-bold text-brand">&#x2728; AI</span></c:if>
                                        <c:if test="${row.locked()}"><span class="rounded-full bg-canvas px-3 py-0.5 text-[14px] font-bold text-muted" title="Students already took it">&#x1F512; Taken</span></c:if>
                                    </div>
                                    <h3 class="mt-3 font-fun text-xl font-bold leading-tight"><c:out value="${test.title}"/></h3>
                                    <p class="panel-note mt-1">${fn:length(test.questions)} ${fn:length(test.questions) == 1 ? 'question' : 'questions'}</p>
                                    <div class="mt-auto flex flex-wrap gap-2 pt-4">
                                        <a class="button button-outline" href="<c:url value='/teacher/assessments/${test.id}'/>">${row.locked() ? 'View' : 'Edit'}</a>
                                        <c:if test="${not row.locked()}">
                                            <form method="post" action="<c:url value='/teacher/assessments/${test.id}/delete'/>">
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                                <button class="button button-danger-outline" type="submit" data-confirm="Delete &quot;${fn:escapeXml(test.title)}&quot; and its questions? This cannot be undone.">Delete</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </article>
                            </c:if>
                        </c:forEach>
                    </div>
                    <c:if test="${not found}">
                        <p class="rounded-2xl border-2 border-dashed border-line px-4 py-5 text-[16px] text-muted">No assessments in <c:out value="${subject.name}"/> yet.</p>
                    </c:if>
                </section>
            </c:forEach>
        </c:otherwise>
    </c:choose>
</main>
</body>
</html>
