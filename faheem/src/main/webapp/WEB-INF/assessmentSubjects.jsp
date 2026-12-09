
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Assessments - Faheem</title>

    <script src="https://cdn.tailwindcss.com"></script>

</head>

<body class="min-h-screen bg-slate-900 text-slate-100">

    <nav class="bg-slate-800 border-b border-slate-700">

        <div class="max-w-5xl mx-auto px-6 py-4
                    flex justify-between items-center">

            <h1 class="text-2xl font-bold text-sky-400">
                Faheem.
            </h1>

            <a href="${pageContext.request.contextPath}/student/dashboard"
               class="text-slate-300 hover:text-white">

                Dashboard

            </a>

        </div>

    </nav>

    <main class="max-w-5xl mx-auto px-6 py-10">

        <h1 class="text-3xl font-bold mb-2">
            Choose an Assessment
        </h1>

        <p class="text-slate-400 mb-8">
            Select a subject to evaluate your knowledge.
        </p>

        <c:if test="${empty subjects}">

            <div class="bg-slate-800 rounded-xl p-6">

                <p class="text-slate-400">
                    Your teacher has not assigned any subjects yet.
                </p>

            </div>

        </c:if>

        <div class="grid grid-cols-1 md:grid-cols-2
                    lg:grid-cols-3 gap-5">

            <c:forEach var="subject" items="${subjects}">

                <div class="bg-slate-800 rounded-xl p-6">

                    <h2 class="text-xl font-semibold mb-3">

                        <c:out value="${subject.name}"/>

                    </h2>

                    <p class="text-slate-400 mb-6">

                        <c:out value="${subject.description}"/>

                    </p>

                    <a href="${pageContext.request.contextPath}/student/assessment/start/${subject.id}"

                       class="block text-center bg-sky-400
                              hover:bg-sky-300 text-slate-900
                              font-semibold rounded-lg px-4 py-3">

                        Start Assessment

                    </a>

                </div>

            </c:forEach>

        </div>

    </main>

</body>

</html>
