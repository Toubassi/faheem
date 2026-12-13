<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Learning Paths: pick one of your students, tick one or more of your
     subjects and number them 1, 2, 3... Saving again edits the path.
     A step is completed when you mark an assessment in that subject Passed. --%>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Learning Paths | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="paths"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Teacher</p>
        <h1>Learning Paths</h1>
        <p>Give a student the subjects to study, in order. A step turns green when you pass one of their assessments in it.</p>
    </div>

    <div class="grid items-start gap-5 lg:grid-cols-[minmax(0,1fr)_minmax(0,1.1fr)]">
        <section class="panel" id="path-form">
            <h2><c:out value="${empty path ? 'Create a learning path' : 'Edit learning path'}"/></h2>
            <c:choose>
                <c:when test="${empty students}">
                    <p class="panel-note mt-2">You have no students yet. <a href="<c:url value='/teacher/students'/>">Add a student</a> first.</p>
                </c:when>
                <c:when test="${empty subjects}">
                    <p class="panel-note mt-2">You have no subjects yet. <a href="<c:url value='/teacher/subjects'/>">Add a subject</a> first.</p>
                </c:when>
                <c:otherwise>
                    <%-- Step 1: the student. Changing it reloads the form with their current path. --%>
                    <form class="stack-form" method="get" action="<c:url value='/teacher/learning-paths'/>">
                        <div class="field"><label>Student
                            <select name="studentId" required onchange="this.form.submit()">
                                <option value="">Choose a student</option>
                                <c:forEach var="item" items="${students}"><option value="${item.id}"<c:if test="${item.id eq student.id}"> selected</c:if>><c:out value="${item.firstName} ${item.lastName}"/></option></c:forEach>
                            </select>
                        </label></div>
                        <noscript><button class="button button-outline" type="submit">Open</button></noscript>
                    </form>

                    <c:if test="${not empty student}">
                        <%-- Step 2: the subjects and their order. --%>
                        <form class="stack-form" method="post" action="<c:url value='/teacher/learning-paths'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <input type="hidden" name="studentId" value="${student.id}">
                            <fieldset class="assignment-list">
                                <legend>Subjects for <c:out value="${student.firstName}"/>: type 1, 2, 3... (leave blank to skip)</legend>
                                <c:forEach var="subject" items="${subjects}">
                                    <label class="flex items-center justify-between gap-3 rounded-xl px-1 py-1.5">
                                        <span class="font-semibold"><c:out value="${subject.name}"/></span>
                                        <input class="!min-h-[2.5rem] w-20 text-center" type="number" min="1" name="step_${subject.id}" value="${order[subject.id]}" aria-label="Position of ${fn:escapeXml(subject.name)}">
                                    </label>
                                </c:forEach>
                            </fieldset>
                            <div class="flex flex-wrap gap-3">
                                <button class="button" type="submit">Save path</button>
                                <a class="button button-outline" href="<c:url value='/teacher/learning-paths'/>">Cancel</a>
                            </div>
                        </form>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="panel">
            <div class="section-heading"><h2>Your learning paths</h2><span class="count">${paths.size()}</span></div>
            <c:choose>
                <c:when test="${empty paths}">
                    <div class="empty-state">
                        <div class="text-4xl" aria-hidden="true">&#x1F5FA;&#xFE0F;</div>
                        <h3>No learning paths yet</h3>
                        <p>Pick a student on the left to make the first one.</p>
                    </div>
                </c:when>
                <c:otherwise>
                    <ul class="mt-3 grid gap-3">
                        <c:forEach var="item" items="${paths}">
                            <li class="rounded-2xl border-2 border-line p-4 ${item.student.id eq student.id ? 'border-brand bg-brand-tint' : ''}">
                                <div class="flex flex-wrap items-center justify-between gap-2">
                                    <a class="user-link !font-sans !text-base" href="<c:url value='/teacher/students/${item.student.id}'/>"><c:out value="${item.student.firstName} ${item.student.lastName}"/></a>
                                    <span class="count">${item.completedCount} of ${item.items.size()} done</span>
                                </div>
                                <ol class="mt-2 flex flex-wrap gap-2">
                                    <c:forEach var="step" items="${item.items}" varStatus="n">
                                        <li class="rounded-full px-3 py-1 text-[14px] font-bold ${step.completed ? 'bg-good-tint text-good-text' : 'bg-canvas text-muted'}">${n.count}. <c:out value="${step.subject.name}"/><c:if test="${step.completed}"> &#x2714;</c:if></li>
                                    </c:forEach>
                                </ol>
                                <div class="mt-3 flex flex-wrap gap-2">
                                    <a class="button button-outline" href="<c:url value='/teacher/learning-paths?studentId=${item.student.id}'/>#path-form">Edit</a>
                                    <form method="post" action="<c:url value='/teacher/learning-paths/${item.id}/delete'/>">
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                                        <button class="button button-danger-outline" type="submit" data-confirm="Delete the learning path of ${fn:escapeXml(item.student.firstName)}? Their scores and assessments stay.">Delete</button>
                                    </form>
                                </div>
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
