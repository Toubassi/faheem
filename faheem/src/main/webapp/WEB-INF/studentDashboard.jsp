<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
	NOTE - outside the bootcamp basics on this page:
	The hidden _csrf input. Logout is a POST (a GET logout link would let
	another site sign your users out), and Spring Security rejects a POST
	without the token.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Student dashboard - Faheem</title>
	<script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="min-h-screen bg-slate-900 text-slate-100">

	<div class="min-h-screen flex items-center justify-center px-4">
		<div class="w-full max-w-2xl rounded-2xl bg-slate-800 p-8 text-center shadow-xl">
			<p class="text-xs uppercase tracking-widest text-sky-400 mb-2">Student</p>
			<h1 class="text-2xl font-semibold mb-2">Welcome, ${name}</h1>
			<p class="text-slate-400 mb-6">Placeholder page - XP, subjects and the daily challenge go here.</p>
			
			<a href="${pageContext.request.contextPath}/student/assessments"
			   class="inline-block bg-sky-400 hover:bg-sky-300
			          text-slate-900 font-semibold
			          px-6 py-3 rounded-lg">
    				Take an Assessment
    			</a>
			<form action="/logout" method="post" class="inline">
				<%-- OUTSIDE BASICS: the CSRF token, see the note at the top --%>
				<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />
				<button type="submit" class="rounded-lg bg-slate-700 hover:bg-slate-600 px-4 py-2 text-sm font-medium">
					Sign out
				</button>
			</form>
		</div>
	</div>

</body>
</html>
