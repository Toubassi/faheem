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
