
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

    <title>Assessment - Faheem</title>

    <script src="https://cdn.tailwindcss.com"></script>

</head>

<body class="min-h-screen bg-slate-900 text-slate-100">

    <!-- Navigation -->

    <nav class="bg-slate-800 border-b border-slate-700">

        <div class="max-w-4xl mx-auto px-6 py-4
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


    <main class="max-w-4xl mx-auto px-6 py-10">

        <h1 class="text-3xl font-bold mb-2">

            <c:out value="${subjectName}"/> Assessment

        </h1>

        <p class="text-slate-400 mb-8">
            Answer all questions before submitting.
        </p>


        <!-- Assessment form -->

        <form method="POST"

              action="${pageContext.request.contextPath}/student/assessment/submit/${subjectId}">


            <!-- CSRF protection -->

            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}"/>


            <!-- Submission token -->

            <input type="hidden"
                   name="submissionToken"
                   value="${submissionToken}"/>


            <!-- Questions -->

            <c:forEach var="question"
                       items="${questions}"
                       varStatus="loop">

                <section class="bg-slate-800 rounded-xl
                                p-6 mb-6">


                    <!-- Question information -->

                    <div class="flex justify-between mb-4">

                        <p class="text-sky-400 text-sm">

                            Question ${loop.count}

                        </p>

                        <p class="text-slate-400 text-sm">

                            <c:out value="${question.topic.name}"/>

                        </p>

                    </div>


                    <!-- Question text -->

                    <h2 class="text-xl font-semibold mb-5">

                        <c:out value="${question.questionText}"/>

                    </h2>


                    <!-- Option A -->

                    <label class="flex items-center gap-3
                                  bg-slate-900 border border-slate-700
                                  rounded-lg p-4 mb-3 cursor-pointer
                                  hover:border-sky-400
                                  has-[:checked]:border-sky-400">

                        <input type="radio"
                               name="answer_${question.id}"
                               value="A"
                               class="accent-sky-400"
                               required>

                        <span>

                            A. <c:out value="${question.optionA}"/>

                        </span>

                    </label>


                    <!-- Option B -->

                    <label class="flex items-center gap-3
                                  bg-slate-900 border border-slate-700
                                  rounded-lg p-4 mb-3 cursor-pointer
                                  hover:border-sky-400
                                  has-[:checked]:border-sky-400">

                        <input type="radio"
                               name="answer_${question.id}"
                               value="B"
                               class="accent-sky-400"
                               required>

                        <span>

                            B. <c:out value="${question.optionB}"/>

                        </span>

                    </label>


                    <!-- Option C -->

                    <label class="flex items-center gap-3
                                  bg-slate-900 border border-slate-700
                                  rounded-lg p-4 mb-3 cursor-pointer
                                  hover:border-sky-400
                                  has-[:checked]:border-sky-400">

                        <input type="radio"
                               name="answer_${question.id}"
                               value="C"
                               class="accent-sky-400"
                               required>

                        <span>

                            C. <c:out value="${question.optionC}"/>

                        </span>

                    </label>


                    <!-- Option D -->

                    <label class="flex items-center gap-3
                                  bg-slate-900 border border-slate-700
                                  rounded-lg p-4 cursor-pointer
                                  hover:border-sky-400
                                  has-[:checked]:border-sky-400">

                        <input type="radio"
                               name="answer_${question.id}"
                               value="D"
                               class="accent-sky-400"
                               required>

                        <span>

                            D. <c:out value="${question.optionD}"/>

                        </span>

                    </label>

                </section>

            </c:forEach>


            <!-- Submit button -->

            <button type="submit"

                    class="w-full bg-sky-400 hover:bg-sky-300
                           text-slate-900 font-bold
                           py-4 rounded-xl">

                Submit Assessment

            </button>

        </form>

    </main>

</body>

</html>
