// Faheem theme - the colours and fonts from the design system.
//
// Kept in its own file so every page shares one copy instead of
// repeating it. Load it right after the Tailwind CDN script:
//
//   <script src="https://cdn.tailwindcss.com"></script>
//   <script src="/js/faheem-theme.js"></script>
//
// After that, class names like bg-canvas, text-ink, bg-brand and
// border-line work on every page.

tailwind.config = {
	theme: {
		extend: {
			colors: {
				canvas: '#F4F1FF',   // page background
				card:   '#FFFFFF',   // content surfaces
				line:   '#E8E3F5',   // card edges, dividers
				ink:    '#242044',   // headings and body
				muted:  '#4A4663',   // secondary text
				faint:  '#5F5B78',   // small labels
				brand: {
					DEFAULT: '#5B42C3',  // buttons, active nav, links
					hover:   '#4932A8',
					soft:    '#8B72E8',
					pale:    '#C9BCFF'   // fills, track bars
				},
				good: { DEFAULT: '#20B8A5', text: '#0E7A6E' },  // mastered
				xp:   { DEFAULT: '#F59E0B', text: '#B45309' },  // XP, badges
				warn: { DEFAULT: '#E87979', text: '#C0484B' }   // weak topics
			},
			fontFamily: {
				sans:    ['Inter', 'system-ui', 'sans-serif'],
				display: ['Poppins', 'Inter', 'sans-serif'],
				arabic:  ['Cairo', 'Inter', 'sans-serif']
			}
		}
	}
};
