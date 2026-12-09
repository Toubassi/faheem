<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	NOTE - things on this page that are outside the bootcamp basics:

	1. uri="jakarta.tags.core"
	   Older tutorials use uri="http://java.sun.com/jsp/jstl/core".
	   Spring Boot 3+ moved to Jakarta, so the old one silently fails
	   and your <c:if> tags print as plain text on the page.

	2. The hidden _csrf input inside the form
	   Spring Security blocks every POST that does not carry this token
	   (you get a 403). Spring's own form tags add it automatically;
	   we write plain HTML forms, so we add it by hand.

	3. The Tailwind <script> tag
	   Tailwind from a CDN, as the project requirements ask for.
	   It is only CSS class names after that - nothing to learn.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Sign in - Faheem</title>
	<script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="min-h-screen bg-slate-900 text-slate-100">

	<div class="min-h-screen flex flex-col items-center justify-center px-4">

		<div class="w-full max-w-md">

			<div class="text-center mb-8">
				<h1 class="text-4xl font-bold text-indigo-400">Faheem</h1>
				<p class="mt-2 text-sm text-slate-400">Learning that adapts to you</p>
			</div>

			<div class="rounded-2xl bg-slate-800 p-8 shadow-xl">

				<h2 class="text-xl font-semibold mb-1">Sign in</h2>
				<p class="text-sm text-slate-400 mb-6">
					Teachers use their email. Students use the username their teacher gave them.
				</p>

				<c:if test="${param.error != null}">
					<div class="mb-4 rounded-lg bg-rose-900 px-4 py-3 text-sm text-rose-100">
						That login or password is not right. Please try again.
					</div>
				</c:if>
				<c:if test="${param.logout != null}">
					<div class="mb-4 rounded-lg bg-sky-900 px-4 py-3 text-sm text-sky-100">
						You have been signed out.
					</div>
				</c:if>
				<c:if test="${param.registered != null}">
					<div class="mb-4 rounded-lg bg-emerald-900 px-4 py-3 text-sm text-emerald-100">
						Account created. Sign in with your email.
					</div>
				</c:if>

				<form action="/login" method="post" class="space-y-5">

					<%-- OUTSIDE BASICS: the CSRF token, see note 2 at the top --%>
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />

					<div>
						<label for="login" class="block text-sm font-medium text-slate-300 mb-1">
							Email or username
						</label>
						<input id="login" name="login" type="text" required autofocus
						       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
					</div>

					<div>
						<label for="password" class="block text-sm font-medium text-slate-300 mb-1">
							Password
						</label>
						<input id="password" name="password" type="password" required
						       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
					</div>

					<button type="submit"
					        class="w-full rounded-lg bg-indigo-600 hover:bg-indigo-700 px-4 py-2 font-semibold text-white">
						Sign in
					</button>
				</form>

				<p class="mt-6 text-center text-sm text-slate-400">
					Are you a teacher without an account?
					<a href="/register" class="text-indigo-400 hover:text-indigo-300">Register here</a>
				</p>
			</div>

			<p class="mt-6 text-center text-xs text-slate-500">
				Students do not register. Your teacher creates your account.
			</p>
		</div>
	</div>

	<script src="/js/auth.js"></script>
</body>
</html>
