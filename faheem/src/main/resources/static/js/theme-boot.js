/* ===========================================================
   Faheem - resolving the "Match my device" theme
   ===========================================================

   The server already writes the chosen theme into the page:

       <html data-theme="forest">

   so a real palette needs no JavaScript at all and there is no flash of
   the wrong colours.

   The one value the server cannot resolve is "auto", because only the
   browser knows whether the device is in light or dark mode. This file
   turns "auto" into "light" or "dark" before the page paints, which is
   why it is loaded in <head> and NOT deferred.

   OUTSIDE THE BASICS: window.matchMedia.
   It asks the browser a CSS media question from JavaScript.
   "(prefers-color-scheme: dark)" is the setting the operating system
   flips - on a Mac set to Auto, that happens at sunset. Listening for
   its change event is what makes the page follow along live, without a
   reload and without us scheduling anything ourselves.
   =========================================================== */

(function () {
	var root = document.documentElement;
	if (root.getAttribute('data-theme') !== 'auto') {
		return;                       // a real palette was chosen; nothing to do
	}

	var darkQuery = window.matchMedia('(prefers-color-scheme: dark)');

	function apply() {
		root.setAttribute('data-theme', darkQuery.matches ? 'dark' : 'light');
		root.setAttribute('data-theme-source', 'auto');   // remember it was Auto
	}

	apply();

	// follow the device if it switches while the page is open
	if (darkQuery.addEventListener) {
		darkQuery.addEventListener('change', apply);
	}
})();
