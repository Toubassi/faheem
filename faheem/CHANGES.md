# Changes: big UI round (branch `ui-readability-gamification`)

Not committed or pushed. Built with the Ponytail and UI/UX Pro Max skills
(for kids: a chunky, rounded, playful look on student pages; a calm,
professional look on teacher pages).

## Student side

| What | How |
|---|---|
| **Sidebar** | The student top bar is now a **left sidebar** with the same colours: logo, then the profile circle with its gold XP ring (clicking it opens the settings right under it: XP, gold, XP bar, dark/light, Sign out), then the links with icons, then the streak and gold at the bottom. Every student page makes room for it on a computer. On phones a slim top bar has a ☰ button that slides the sidebar in (close with ✕, a tap beside it, or Escape). Teacher pages keep their top bar. On a computer the sidebar is **frosted glass**: a soft purple and gold glow sits behind it so the blur always shows colour, with a thin light shine on its edge (light and dark). The phone menu stays solid so it reads well over the page. |
| **Profile circle** | Round avatar in the top bar with a **gold XP ring** that fills towards the next level. The ring grows when a page opens and again when XP is earned. Clicking it opens a menu with level and title, total XP, gold, the XP bar, Leaderboards, Shop, the dark/light switch and Sign out. |
| **Daily streak** | On the Dashboard it shows "🔥 5 day streak", then shrinks to "🔥 5". It counts days the student opened Faheem. Missing a whole calendar day (00:00–23:59) resets it. Gold is never lost. |
| **Gold** | Saved per student, like the Ninja Gold assignment. The daily quest chest gives **25 gold** once a day, after all 3 quests are done. **Page 3** of every learning path holds a **50 gold** pack, collected once that page is done. A "+25" floats up when gold is earned or spent. |
| **Gold shop** (`/student/shop`) | Classroom items from the teacher: bathroom pass, teacher tells a joke, sit with a friend, exam hint. Also AI tutor skins: Caped Hero, Princess, Astronaut, Ninja, Wizard. The teacher sees classroom items on their dashboard. |
| **Daily challenge** | Answer tiles in four colours. After answering, the result shows for a moment and then the card disappears until the next day's question. |
| **Continue learning** | Split in two halves: **Right now** (the current page of the path) and **Study new subjects** (subjects not started yet). |
| **Practice and assessments** | Answers are a **2×2 grid of coloured tiles** (red ▲, blue ◆, yellow ●, green ■) instead of radio buttons. |
| **End of a practice set** | A results list shows each answer next to the right one. The student can tick questions they think are wrong and press **Send for review**, or press **Continue**. Both go back to the Learning path. |
| **Learning path** | "Step 1" is now **"First page"**, then "Second page" and so on, with **"% completed"** beside each. The percent is how much of that topic's 10-question practice set is answered. The trail now starts from the first circle. |
| **Learning path map** | Above the page cards, a winding trail like a game map: green checks for done steps, the current step big and numbered with **"You're here"**, padlocks on locked steps, the step title under each circle, a 🎁 on the gold-pack step, and a **Boss quiz** chest at the end. The chest opens the subject test once every step is done. Tapping a stop jumps to its card. A short path (3 steps or fewer) runs as a row that bobs up and down on a tablet or computer, so it fills the card; longer paths, and every path on a phone, wind down as a column. |
| **Level / XP card** | The "Keep going…" card on the Dashboard shows **once per sign-in**, fades out after **30 seconds**, and stays away until the next sign-in. XP is still on the gold ring around the profile circle. |
| **AI tutor skins** | The tutor's avatar wears the chosen skin. Bought skins can be switched on the AI Tutor page. |
| **Leaderboards** (`/student/leaderboards`) | Replaces My Progress for students; old links redirect here. It shows the teacher's reward, the classroom top 5 for **this week or this month**, and every badge. The teacher still sees full stats on the student's progress page. |
| **Subjects** | Explore no longer has the **Diagnostic quiz** button; Practice stays. Each subject card has the same gold ring as the profile circle, filled to its mastery. |

## Teacher side

- One style for every button, dropdown, field and table:
  - The same 2.5rem height and padding on all controls.
  - Custom dropdown arrows.
  - Quiet table headers, row hover, compact row buttons.
  - Plain links styled.
- **Usernames** in My students (Students page and Dashboard) link to the student's profile.
- New **Dashboard** panels:
  - **Leaderboard reward**: weekly or monthly, an emoji (🍪 🍭 🍦 ⭐ 🏆 …) and a name.
  - **Shop requests**: a **Done** button for each.
  - **Questions to check**: a **Mark checked** button for each.

## General

- The **Theme page is deleted** (student and teacher). A **dark/light switch** replaces it: in the profile menu for students, in the top bar for teachers. The choice is saved on the account.
- Every page now loads Tailwind through a shared head include, `student-head.jspf` or `teacher-head.jspf`. New and rebuilt pages are styled with Tailwind classes. The CSS files keep the shared parts:
  - the XP ring
  - animations
  - tile colours
  - dropdown arrow
  - teacher controls

## Database (Hibernate `ddl-auto=update` adds these on restart)

- `students`: new columns
  - `gold`
  - `login_streak`, `last_seen_date`
  - `chest_date`
  - `tutor_skin`
  - `week_xp`, `week_start`, `month_xp`, `month_start`
- `teachers`: new columns `reward_period`, `reward_emoji`, `reward_name`.
- `learning_path_items`: new column `gold_claimed`.
- **New tables**:
  - `shop_purchases`: what students bought.
  - `question_reports`: questions sent for review.

  The shop items themselves are a Java enum (`ShopItem`), not a table.

## Files

**New:**
- **Java:**
  - `models/ShopItem.java`, `models/ShopPurchase.java`, `models/QuestionReport.java`
  - `repositories/ShopPurchaseRepository.java`, `repositories/QuestionReportRepository.java`
  - `controllers/StudentShopController.java`, `controllers/TeacherRewardsController.java`
- **JSP:**
  - `student-head.jspf`, `teacher-head.jspf`
  - `student-leaderboards.jsp`, `student-shop.jsp`
  - `student-assessment-tile.jspf`
- **Static:**
  - `js/nav-menu.js` (also opens/closes the phone sidebar), `js/path-map.js`, `js/level-card.js`
  - `css/teacher.css`

**Deleted:**
- `student-themes.jsp`, `teacher-themes.jsp`, `student-progress.jsp`
- `css/themes-picker.css`, `css/student-home.css`, `css/learning-path.css`

**Changed:**
- **Java:**
  - `Student`, `Teacher`, `LearningPathItem`
  - `StudentRewardsService`, `DailyChallengeService`, `AssessmentSubmissionService`, `StudentActivityService`
  - `StudentDashboardController`, `StudentLearningPathController`, `PracticeController`, `TutorController`, `DashboardController`, `ThemeController`
  - `StudentNavigationConfig`
- **JSP:**
  - both navs
  - student pages: dashboard, learning path, practice, practice panel, assessment, assessments list, tutor, subjects, subject details, assessment result
  - every teacher page (shared head)
- **Static:**
  - `student-dashboard.js`, `student-practice.js`, `faheem-theme.js`
  - `faheem.css`, `student-dashboard.css`, `student-game.css`

## Beyond course basics (marked in the code)

- CSS `@property` and `conic-gradient` (XP ring)
- `@keyframes` (streak shrink, gold pop)
- `appearance` plus an SVG data URL (dropdown arrow)
- `localStorage` (level-up)
- `color-mix()`, `backdrop-filter` and `radial-gradient` (glass sidebar and its glow)
- An SVG trail drawn by JavaScript from the circles' positions (`getBoundingClientRect`), redrawn on resize (learning path map)

---

# Round 3 (branch `ui-round-3`, made from `ui-readability-gamification`)

Not committed or pushed.

## Student side

| What | How |
|---|---|
| **Streak number** | The number now matches the lit days in "Your week". Both come from one list (`StudentActivityService.activeDates`), which now also counts the days the student opened Faheem (`Student.visitDays()`). Before, the number only counted visits since the streak column was added. |
| **Sidebar opens and closes** | On a computer, a **«  Close menu** button at the bottom folds the sidebar to just its icons; » opens it again. The choice is remembered between pages (`localStorage`) and applied before the page paints, so there is no flash. Clicking the profile circle while it is folded opens it. The streak 🔥 and gold 🪙 are stacked at the bottom and always visible. |
| **No ring replay** | The XP ring around the profile picture no longer grows from 0 on every page. It starts where the last page left it (`sessionStorage`) and only grows when XP really changed. |
| **Dashboard tab removed** | The logo goes to the Dashboard. |
| **AI tutors** | Four tutors with real faces: **Kareem** and **Maryam** are free; **Sara** unlocks with the 🔥 *On fire* badge (3 days in a row); **Adam** with the 📚 *Quiz regular* badge (5 assessments). Locked tutors show grey with a 🔒. Their chat messages show the tutor's picture. |
| **Tutor skins** | The 5 emoji skins are replaced by **8 picture skins**, two per tutor (Ninja / Rooftop Kareem, Witch / Wizard Maryam, Princess / Explorer Sara, Cyborg / Robot Adam). A skin of a locked tutor cannot be bought. Skins bought earlier under the old codes no longer show (they were test data). |
| **AI Tutor page without reloads** | Choosing a subject, topic, tutor or look swaps only the page content (`fetch` + `history.pushState`); Back works. Picking from the dropdown applies straight away. Replies already came without reloading. The page is smaller and fits one screen: the chat scrolls on its own. |
| **Practice from Subjects** | Subjects → Explore → **Practice** stays on the **Subjects** tab and goes back to the subject (not to the learning path). It works through the whole set: links carry `?from=subjects`. |
| **Dashboard** | The two top cards are the same size with their content centred; the bottom two (Daily quests, Your week) are now equal halves. "Your week" keeps the days and shows the **4 closest badges** (the next one plus 3 more). Smaller spacing and challenge tiles, so less scrolling. |
| **Assessment result** | "Review my answers" is a real button with an arrow that turns when it opens. |
| **Login / register** | Tighter spacing so the whole form fits a laptop screen without scrolling (and on phones). |

## Teacher side

| What | How |
|---|---|
| **AI draft review** (`/teacher/assessments/{id}`) | One column, so the curriculum analysis and the questions are the same width. Each question folds open like the manual form. The teacher can **remove** questions and **add** new ones (1 to 10). The reviewed checkbox is a clear tick card that turns green. "Back to assessments" is a button. The published view shows the four choices in a grid with the right one in green. Removed questions are **deleted**, so they never reach students as "legacy" pool questions. |
| **Students** (`/teacher/students`) | "Add a student" folds into a bar with a **+ New student** button (it opens by itself if the form has errors). My students and Other students now use the full width. |
| **Subjects** (`/teacher/subjects`) | The "Subject library" box is removed. The controller had stopped filling it, so it always said "No other subjects". The `/teacher/subjects/reuse` endpoint is still there, unused. |

## Database (added on restart)

- `students.tutor`: which AI tutor the student picked (null = Kareem).

## Files

- **New:**
  - `models/Tutor.java`
  - `static/js/sidebar-boot.js`
  - `static/images/tutors/*.jpg` (12 faces: everyday, fantasy and painted for each tutor)
- **Java:**
  - `Student`, `ShopItem`
  - `StudentActivityService`, `StudentRewardsService`, `StudentService`, `DailyChallengeService`, `TeacherAssessmentService`
  - `StudentNavigationConfig`, `StudentDashboardController`, `PracticeController`, `TutorController`, `StudentShopController`, `TeacherAssessmentController`
- **JSP:**
  - the student sidebar
  - every student page body (sidebar width)
  - student pages: dashboard, tutor, shop, practice and practice panel, subject details, assessment result
  - teacher pages: students, subjects, assessment review, assessments
- **Static:**
  - `nav-menu.js`, `student-tutor.js`, `student-dashboard.js`, `teacher-assessments.js` (now also runs the draft review)
  - `student-game.css`, `auth-book.css`

## Beyond course basics (marked in the code)

- `localStorage` / `sessionStorage` (sidebar open or closed, XP ring position)
- `fetch` + `DOMParser` + `history.pushState` (AI Tutor page swaps its content without reloading)
- `<details>` / `<summary>` (Add a student bar, draft questions, Review my answers)
