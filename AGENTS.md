# Faheem coding guidance

Use the Ponytail skill in `full` mode for coding tasks in this repository unless the user selects another mode or turns it off. Read the installed skill when available.

Use the UI UX Pro Max skill for interface design and accessibility work. Apply its guidance to Faheem's existing JSP, Tailwind utilities, and shared theme styles. Use a focused search for targeted fixes and a design-system search for new pages.

- Make the smallest complete change. Trace affected callers, tests, fixtures, and configuration, and follow existing project conventions.
- Reuse existing code and dependencies. Give new files clear names that describe what they contain or do.
- Preserve validation, error handling, security, and accessibility. Verify the affected behavior with the Maven wrapper in `faheem/` and add a focused check when introducing nontrivial logic.
