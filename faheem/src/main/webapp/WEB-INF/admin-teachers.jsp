<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en" data-theme="${currentTheme}">
<head>
    <title>Teachers | Faheem admin</title>
    <%@ include file="teacher-head.jspf" %>
</head>
<body class="min-h-screen bg-canvas font-sans text-ink staff-ui lg:pl-[var(--sidebar-w)]">
<%@ include file="admin-nav.jspf" %>
<main class="workspace">
    <div class="workspace-title">
        <p class="eyebrow">Admin</p>
        <h1>Teachers</h1>
        <p>Teachers cannot sign up themselves. Create their accounts here, with or without a school, and give them their email and password.</p>
    </div>

    <c:if test="${not empty errors}">
        <div role="alert" class="notice notice-error">
            <ul><c:forEach var="error" items="${errors}"><li><c:out value="${error}"/></li></c:forEach></ul>
        </div>
    </c:if>

    <div class="grid gap-5">
        <%-- OUTSIDE BASICS: <details>/<summary> (plain HTML, no JavaScript),
             same fold-out bar as "Add a student" on the teacher side. --%>
        <details class="group panel"${not empty errors ? ' open' : ''}>
            <summary class="flex min-h-[2.75rem] cursor-pointer list-none items-center justify-between gap-3 [&::-webkit-details-marker]:hidden">
                <span>
                    <span class="block font-display text-lg font-semibold">Add a teacher</span>
                    <span class="panel-note">They sign in at the normal sign-in page with this email.</span>
                </span>
                <span class="button">
                    <span class="group-open:hidden">+ New teacher</span><span class="hidden group-open:inline">Close</span>
                </span>
            </summary>
            <form method="post" action="<c:url value='/admin/teachers'/>" class="stack-form mt-4 grid gap-4 md:grid-cols-2">
                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                <div class="field">
                    <label for="firstName">First name</label>
                    <input id="firstName" name="firstName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.firstName}'/>">
                </div>
                <div class="field">
                    <label for="lastName">Last name</label>
                    <input id="lastName" name="lastName" type="text" required minlength="2" maxlength="50" value="<c:out value='${form.lastName}'/>">
                </div>
                <div class="field md:col-span-2">
                    <label for="email">Teacher email</label>
                    <input id="email" name="email" type="email" required maxlength="120" autocomplete="off" value="<c:out value='${form.email}'/>">
                </div>
                <div class="field md:col-span-2">
                    <label for="schoolId">School (optional)</label>
                    <select id="schoolId" name="schoolId">
                        <option value="">No school</option>
                        <c:forEach var="school" items="${schools}">
                            <option value="${school.id}"${school.id eq chosenSchoolId ? ' selected' : ''}><c:out value="${school.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field">
                    <label for="password">Temporary password</label>
                    <input id="password" name="password" type="password" required minlength="8" maxlength="72" autocomplete="new-password">
                </div>
                <div class="field">
                    <label for="confirmPassword">Confirm password</label>
                    <input id="confirmPassword" name="confirmPassword" type="password" required minlength="8" maxlength="72" autocomplete="new-password">
                </div>
                <div class="actions md:col-span-2"><button type="submit" class="button">Create teacher account</button></div>
            </form>
        </details>

        <section class="panel">
            <div class="section-heading">
                <div>
                    <h2>All teachers</h2>
                    <p class="panel-note">Disabled teachers cannot sign in. Their subjects and students stay as they are.</p>
                </div>
                <span class="count"><c:out value="${teachers.size()}"/> total</span>
            </div>
            <c:choose>
                <c:when test="${empty teachers}">
                    <div class="empty-state"><p>No teachers yet</p><p class="panel-note">Add the first one above.</p></div>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="student-table">
                            <thead>
                            <tr>
                                <th scope="col">Teacher</th>
                                <th scope="col">Email</th>
                                <th scope="col">School</th>
                                <th scope="col">Subjects</th>
                                <th scope="col">Students</th>
                                <th scope="col">Status</th>
                                <th scope="col">Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="teacher" items="${teachers}">
                                <tr>
                                    <td><c:out value="${teacher.firstName}"/> <c:out value="${teacher.lastName}"/></td>
                                    <td><c:out value="${teacher.email}"/></td>
                                    <td>
                                        <%-- One small form: pick a school (or "No school") and Save.
                                             That covers assign, move and unassign. --%>
                                        <form class="flex items-center gap-2" method="post" action="<c:url value='/admin/teachers/${teacher.id}/school'/>">
                                            <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                            <label class="sr-only" for="school-${teacher.id}">School for <c:out value="${teacher.firstName}"/></label>
                                            <%-- Tailwind sizes it like the page's other fields; faheem.css draws the arrow.
                                                 (A bare <select> outside .field lost its padding to Tailwind's reset.) --%>
                                            <select id="school-${teacher.id}" name="schoolId"
                                                    class="min-h-[2.5rem] min-w-[11rem] rounded-[.625rem] border border-line bg-card py-2 pl-3 pr-10 text-[15px] text-ink shadow-sm transition hover:border-brand focus:border-brand">
                                                <option value="">No school</option>
                                                <c:forEach var="school" items="${schools}">
                                                    <option value="${school.id}"${school.id eq teacher.schoolId ? ' selected' : ''}><c:out value="${school.name}"/></option>
                                                </c:forEach>
                                            </select>
                                            <button type="submit" class="button button-outline">Save</button>
                                        </form>
                                    </td>
                                    <td><c:out value="${teacher.subjectCount}"/></td>
                                    <td><c:out value="${teacher.studentCount}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${teacher.disabled}"><span class="rounded-md bg-red-100 px-2 py-0.5 text-sm font-semibold text-red-700">Disabled</span></c:when>
                                            <c:otherwise><span class="rounded-md bg-green-100 px-2 py-0.5 text-sm font-semibold text-green-700">Active</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="actions">
                                            <%-- POST, not a link: it changes data and needs the CSRF token. --%>
                                            <form method="post" action="<c:url value='/admin/teachers/${teacher.id}/${teacher.disabled ? "enable" : "disable"}'/>">
                                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                                <button type="submit" class="button button-outline"
                                                        aria-label="${teacher.disabled ? 'Enable' : 'Disable'} <c:out value='${teacher.firstName}'/> <c:out value='${teacher.lastName}'/>">${teacher.disabled ? 'Enable' : 'Disable'}</button>
                                            </form>
                                            <form method="post" action="<c:url value='/admin/teachers/${teacher.id}/delete'/>">
                                                <input type="hidden" name="<c:out value='${_csrf.parameterName}'/>" value="<c:out value='${_csrf.token}'/>">
                                                <button type="submit" class="button button-danger-outline"
                                                        data-confirm="Delete ${fn:escapeXml(teacher.firstName)} ${fn:escapeXml(teacher.lastName)}? Their students are kept."
                                                        aria-label="Delete ${fn:escapeXml(teacher.firstName)} ${fn:escapeXml(teacher.lastName)}">Delete</button>
                                            </form>
                                        </div>
                                    </td>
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
