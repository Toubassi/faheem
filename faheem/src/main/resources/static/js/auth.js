// Faheem - auth pages
// Kept in its own file rather than inline in the JSP.

document.addEventListener('DOMContentLoaded', function () {

	// Show / hide the password
	var toggle = document.getElementById('togglePassword');
	var password = document.getElementById('password');

	if (toggle && password) {
		toggle.addEventListener('click', function () {
			var hidden = password.type === 'password';
			password.type = hidden ? 'text' : 'password';
			toggle.textContent = hidden ? 'Hide' : 'Show';
		});
	}

	// Tell the person which account we will look for, so the single
	// field does not feel like a guess. Cosmetic only - the real
	// decision is made on the server.
	var login = document.getElementById('login');
	var hint = document.getElementById('loginHint');

	if (login && hint) {
		login.addEventListener('input', function () {
			var value = login.value.trim();
			if (value === '') {
				hint.innerHTML = '&nbsp;';
			} else if (value.indexOf('@') !== -1) {
				hint.textContent = 'Signing in as a teacher';
			} else {
				hint.textContent = 'Signing in as a student';
			}
		});
	}
});
