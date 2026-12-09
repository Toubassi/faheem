<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
	NOTE - outside the bootcamp basics on this page:

	1. uri="jakarta.tags.core"  (Jakarta JSTL, not the old java.sun.com one)
	2. The hidden _csrf input - Spring Security rejects POSTs without it
	3. Tailwind from a CDN - class names only

	The ${firstNameError} style attributes are ordinary model attributes.
	AuthController copies each validation message into the model under
	"<field>Error" so this page can print them without Spring's form tags.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Teacher registration - Faheem</title>
	<script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="min-h-screen bg-slate-900 text-slate-100">

	<div class="min-h-screen flex flex-col items-center justify-center px-4 py-10">

		<div class="w-full max-w-lg">

			<div class="text-center mb-8">
				<h1 class="text-4xl font-bold text-indigo-400">Faheem</h1>
				<p class="mt-2 text-sm text-slate-400">Create your teacher account</p>
			</div>

			<div class="rounded-2xl bg-slate-800 p-8 shadow-xl">

				<form action="/register" method="post" class="space-y-5">

					<%-- OUTSIDE BASICS: the CSRF token, see note 2 at the top --%>
					<input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />

					<div class="grid grid-cols-1 sm:grid-cols-2 gap-5">
						<div>
							<label for="firstName" class="block text-sm font-medium text-slate-300 mb-1">First name</label>
							<input id="firstName" name="firstName" type="text" value="${teacher.firstName}"
							       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
							<c:if test="${not empty firstNameError}">
								<p class="mt-1 text-xs text-rose-300">${firstNameError}</p>
							</c:if>
						</div>
						<div>
							<label for="lastName" class="block text-sm font-medium text-slate-300 mb-1">Last name</label>
							<input id="lastName" name="lastName" type="text" value="${teacher.lastName}"
							       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
							<c:if test="${not empty lastNameError}">
								<p class="mt-1 text-xs text-rose-300">${lastNameError}</p>
							</c:if>
						</div>
					</div>

					<div>
						<label for="email" class="block text-sm font-medium text-slate-300 mb-1">Email</label>
						<input id="email" name="email" type="email" value="${teacher.email}"
						       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
						<c:if test="${not empty emailError}">
							<p class="mt-1 text-xs text-rose-300">${emailError}</p>
						</c:if>
						<p class="mt-1 text-xs text-slate-500">This is what you will sign in with.</p>
					</div>

					<div>
						<label for="password" class="block text-sm font-medium text-slate-300 mb-1">Password</label>
						<input id="password" name="password" type="password"
						       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
						<c:if test="${not empty passwordError}">
							<p class="mt-1 text-xs text-rose-300">${passwordError}</p>
						</c:if>
						<p class="mt-1 text-xs text-slate-500">At least 8 characters.</p>
					</div>

					<div>
						<label for="confirmPassword" class="block text-sm font-medium text-slate-300 mb-1">Confirm password</label>
						<input id="confirmPassword" name="confirmPassword" type="password"
						       class="w-full rounded-lg bg-slate-700 px-4 py-2 text-slate-100">
					</div>

					<button type="submit"
					        class="w-full rounded-lg bg-indigo-600 hover:bg-indigo-700 px-4 py-2 font-semibold text-white">
						Create account
					</button>
				</form>

				<p class="mt-6 text-center text-sm text-slate-400">
					Already have an account?
					<a href="/login" class="text-indigo-400 hover:text-indigo-300">Sign in</a>
				</p>
			</div>
		</div>
	</div>

</body>
</html>
