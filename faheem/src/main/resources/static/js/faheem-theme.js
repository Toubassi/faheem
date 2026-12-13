// Faheem theme bridge for Tailwind.
//
// Tailwind no longer holds any colour of its own. Each name below points at
// a CSS variable declared in themes.css, so a Tailwind page and a page
// styled with faheem.css read the SAME colours and change together when the
// theme changes.
//
// Load order on every page:
//   <link rel="stylesheet" href="/css/themes.css">     <- declares the vars
//   <script src="https://cdn.tailwindcss.com"></script>
//   <script src="/js/faheem-theme.js"></script>        <- this file
//
// One naming trap, because the two systems were written separately:
//   Tailwind "muted"  ->  --text   (the body colour)
//   Tailwind "faint"  ->  --muted  (the lighter label colour)
// They read backwards. The variables are the source of truth.

tailwind.config = {
	theme: {
		extend: {
			colors: {
				canvas: 'var(--canvas)',
				card:   'var(--paper)',
				line:   'var(--line)',
				ink:    'var(--ink)',
				muted:  'var(--text)',
				faint:  'var(--muted)',
				brand: {
					DEFAULT: 'var(--brand)',
					hover:   'var(--brand-hover)',
					soft:    'var(--brand-soft)',
					pale:    'var(--brand-lavender)',
					tint:    'var(--brand-tint)'
				},
				good: {
					DEFAULT: 'var(--teal)',
					text:    'var(--teal-text)',
					tint:    'var(--teal-tint)',
					border:  'var(--notice-border)'
				},
				xp: {
					DEFAULT: 'var(--amber)',
					text:    'var(--amber-text)',
					tint:    'var(--amber-tint)'
				},
				warn: {
					DEFAULT: 'var(--danger)',
					text:    'var(--danger-text)',
					tint:    'var(--danger-tint)',
					border:  'var(--danger-border)'
				}
			},
			// Shape and type come from the theme too, so a Tailwind page
			// changes its corners and its font with everything else.
			// rounded-full is left alone - a pill is a pill in every theme.
			borderRadius: {
				DEFAULT: 'var(--radius-sm)',
				lg:      'var(--radius)',
				xl:      'var(--radius-lg)',
				'2xl':   'var(--radius-lg)'
			},
			boxShadow: {
				card: 'var(--shadow-card)'
			},
			fontFamily: {
				sans:    'var(--sans)',
				display: 'var(--display)',
				arabic:  ['Cairo', 'Inter', 'sans-serif'],
				// The round, friendly heading font on student pages.
				fun:     ['"Baloo 2"', 'var(--display)']
			}
		}
	}
};
