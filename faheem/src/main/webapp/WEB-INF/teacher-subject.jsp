<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Manage subject | Faheem</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<c:set var="teacherSection" value="subjects"/>
<%@ include file="teacher-classroom-nav.jspf" %>
<main class="workspace">
    <header class="workspace-title">
        <p class="eyebrow">My Subjects</p>
        <h1><c:out value="${subject.name}"/></h1>
        <c:if test="${not empty subject.description}"><p><c:out value="${subject.description}"/></p></c:if>
        <div class="actions subject-header-actions">
            <a class="button" href="<c:url value='/teacher/assessments/new?subjectId=${subject.id}'/>">+ New assessment</a>
            <a class="button button-outline" href="<c:url value='/teacher/assessments'/>#subject-${subject.id}">Assessments for <c:out value="${subject.name}"/></a>
        </div>
    </header>
    <div class="teacher-grid">
        <div class="details-sidebar">
            <section class="panel" id="subject-curriculum" aria-labelledby="curriculum-heading">
                <h2 id="curriculum-heading">Curriculum for <c:out value="${subject.name}"/></h2>
                <c:choose>
                    <c:when test="${fileCount gt 0}">
                        <p class="panel-note"><c:out value="${fileCount}"/> <c:out value="${fileCount eq 1 ? 'file uploaded' : 'files uploaded'}"/>.</p>
                    </c:when>
                    <c:otherwise>
                        <form class="stack-form" method="post" enctype="multipart/form-data" action="<c:url value='/teacher/subjects/${subject.id}/curriculum'/>">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                            <div class="field"><label for="book">Book or page images</label><input id="book" type="file" name="curriculumFiles" multiple required accept=".pdf,.jpg,.jpeg,.png,.webp" aria-describedby="curriculum-file-hint"></div>
                            <p class="panel-note" id="curriculum-file-hint">Up to 10 files and 20 MB total. Faheem sends these files to Gemini when you generate an assessment.</p>
                            <div class="actions"><button class="button" type="submit">Upload to <c:out value="${subject.name}"/></button></div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </section>
            <section class="panel" aria-labelledby="edit-subject-heading">
                <h2 id="edit-subject-heading">Edit subject</h2>
                <form class="stack-form" method="post" action="<c:url value='/teacher/subjects/${subject.id}/edit'/>">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                    <div class="field"><label for="subject-name">Name</label><input id="subject-name" name="name" required maxlength="80" value="<c:out value='${subject.name}'/>"></div>
                    <div class="field"><label for="subject-description">Description</label><textarea id="subject-description" name="description" maxlength="500" rows="3"><c:out value="${subject.description}"/></textarea></div>
                    <div class="actions"><button class="button button-outline" type="submit">Save changes</button></div>
                </form>
                <details>
                    <summary>Delete subject</summary>
                    <p class="panel-note">Permanently delete this subject and its curriculum. Subjects linked to students or assessments are kept.</p>
                    <form class="actions" method="post" action="<c:url value='/teacher/subjects/${subject.id}/delete'/>">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        <button class="button button-danger-outline" type="submit" data-confirm="Delete ${fn:escapeXml(subject.name)} for good? This cannot be undone.">Delete subject</button>
                    </form>
                </details>
            </section>
        </div>
    </div>
    <div class="mt-6"><a class="button button-outline" href="<c:url value='/teacher/subjects'/>">&larr; Back to My Subjects</a></div>
</main>
</body>
</html>
