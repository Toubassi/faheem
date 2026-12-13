// Draws the curvy trail on the learning path map.
// Outside the course basics: it builds an SVG <path> from the circles'
// positions (getBoundingClientRect) and redraws when the window resizes.
// The trail is grey all the way to the boss chest, and green up to the
// step you are on.
(function () {
	var SVG = 'http://www.w3.org/2000/svg';

	function centers(map) {
		var box = map.getBoundingClientRect();
		var dots = map.querySelectorAll('[data-path-dot]');
		var points = [];
		for (var i = 0; i < dots.length; i++) {
			var r = dots[i].getBoundingClientRect();
			points.push({ x: r.left - box.left + r.width / 2, y: r.top - box.top + r.height / 2 });
		}
		return points;
	}

	// A smooth S-curve from each circle to the next one: it leaves downwards
	// on a tall map, and sideways on a short (3 steps or fewer) wide one.
	function curve(points) {
		var d = '';
		for (var i = 0; i < points.length; i++) {
			var p = points[i];
			if (i === 0) { d = 'M' + p.x + ' ' + p.y; continue; }
			var q = points[i - 1];
			var dx = (p.x - q.x) / 2;
			var dy = (p.y - q.y) / 2;
			if (Math.abs(dx) > Math.abs(dy)) {
				d += ' C' + (q.x + dx) + ' ' + q.y + ' ' + (p.x - dx) + ' ' + p.y + ' ' + p.x + ' ' + p.y;
			} else {
				d += ' C' + q.x + ' ' + (q.y + dy) + ' ' + p.x + ' ' + (p.y - dy) + ' ' + p.x + ' ' + p.y;
			}
		}
		return d;
	}

	function line(d, color) {
		var path = document.createElementNS(SVG, 'path');
		path.setAttribute('d', d);
		path.setAttribute('fill', 'none');
		path.setAttribute('stroke-width', '14');
		path.setAttribute('stroke-linecap', 'round');
		path.style.stroke = color;
		return path;
	}

	function draw(map) {
		var svg = map.querySelector('[data-path-trail]');
		var points = centers(map);
		var stops = map.querySelectorAll('[data-path-stop]');
		// Green runs up to the current step, or to the last done one.
		var reached = -1;
		for (var i = 0; i < stops.length; i++) {
			var state = stops[i].getAttribute('data-path-stop');
			if (state === 'done' || state === 'current') reached = i;
		}
		svg.innerHTML = '';
		svg.appendChild(line(curve(points), 'var(--line)'));
		if (reached > 0) svg.appendChild(line(curve(points.slice(0, reached + 1)), 'var(--teal)'));
	}

	function drawAll() {
		var maps = document.querySelectorAll('[data-path-map]');
		for (var i = 0; i < maps.length; i++) draw(maps[i]);
	}

	drawAll();
	window.addEventListener('resize', drawAll);
	// Fonts loading late can move the circles a little, so draw once more.
	window.addEventListener('load', drawAll);
})();
