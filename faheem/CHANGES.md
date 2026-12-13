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

---

# Admin dashboard (branch `admin-dashboard`, made from `master`)

Not committed or pushed.

## Admin login

> **Changed in round 3:** there is no separate admin login any more. Admins sign in at `/login` with their email, `FAHEEM_ADMIN_USERNAME` is gone, and `AdminUserDetailsService`, `admin-login.jsp` and the admin Subjects pages were deleted. See the round 3 section below.

- New **`Admin`** model, `admins` table and `AdminRepository` (`CrudRepository`). Admins get **`ROLE_ADMIN`**.
- Admins sign in at **`/admin/login`** with a username. That page checks the `admins` table only (`AdminUserDetailsService`). Teachers and students keep using `/login`, which now checks only their own tables. A teacher's password can't open `/admin`, and an admin username can't clash with a student username.
- After signing in, an admin lands on **`/admin`**. `/login` and `/` also send a signed-in admin there.
- **First admin**: `AdminSeeder` creates one at startup from the environment variables **`FAHEEM_ADMIN_USERNAME`** and **`FAHEEM_ADMIN_PASSWORD`**. The password is hashed with BCrypt before it is saved.
  - If either variable is missing, no admin is made.
  - If that username already exists, the stored admin is left as it is: its password is not overwritten.
  - The password is never written in the code, in `application.properties` or in the log.
  - The log says one line, e.g. `[AdminSeeder] admin 'x' created`.

## Admin pages (all locked to `ROLE_ADMIN`)

| Page | What it does |
|---|---|
| **Overview** `/admin` | Counts of teachers, students and assessments. Recent activity: the latest 5 assessment results, the 5 newest students and the 5 newest teachers. |
| **Teachers** `/admin/teachers` | Lists every teacher with their number of subjects and students, and whether they are Active or Disabled. **Add** a teacher. **Disable / Enable**: a disabled teacher can't sign in, and nothing else changes. **Delete** opens a confirm page. Delete is **blocked while the teacher owns subjects**: deleting them would also delete those subjects, their topics and questions. When it is allowed, their students are kept (only the link goes) and their questions are kept with no author. |
| **Students** `/admin/students` | Every student with their teacher(s), XP and created date. A search box filters the rows (`admin-students.js`). |
| **Subjects** `/admin/subjects` | **Add** a subject for a chosen teacher, since every subject still has an owner. **Edit** opens a page to rename it, change its description or **move it to another teacher**. **Remove**: that page says exactly what goes (the subject, its N topics and N curriculum files). Remove is **blocked** while any student is assigned the subject, or while it has questions, assessments, results, learning paths, progress records, AI tutor messages or question reports. The page lists which of these apply. |

## Registration closed

- `POST /register` is removed and is no longer public. Only the admin creates teacher accounts.
- `GET /register` still opens the back page of the sign-in book. It now says "Teacher accounts are created by your school's Faheem admin", with no form.

## Security fix: teachers change only their own students

- `TeacherStudentService.update`, `delete`, `addTeacher` and `removeTeacher` now refuse with **403** unless `student.isTaughtBy(actingTeacherId)`. The confirm-delete page has the same check.
- Any teacher can still **open** any student, but read-only: on another teacher's student the edit, teacher and delete panels are hidden.
- **Behaviour change:** "Add to my students" on the Students page (**Other students**) is removed. If a teacher could add themselves to anyone's student, they could then edit or delete that student, which would undo the fix. Now one of the student's own teachers adds a colleague from the student's details page.

## Database (Hibernate `ddl-auto=update` adds these on restart)

- **New table** `admins`.
- `teachers`: new column `disabled` (`default false`, so every existing teacher stays active; see the round 2 fix below).

## Files

- **New:**
  - **Java:**
    - `models/Admin.java`, `repositories/AdminRepository.java`, `dto/SubjectRemovalCheck.java`
    - `services/AdminService.java`, `AdminTeacherService.java`, `AdminSubjectService.java`, `AdminUserDetailsService.java`
    - `controllers/AdminController.java`, `AdminTeacherController.java`, `AdminSubjectController.java`
    - `config/AdminSeeder.java`
  - **JSP:** `admin-nav.jspf`, `admin-login.jsp`, `admin-overview.jsp`, `admin-teachers.jsp`, `admin-teacher-delete.jsp`, `admin-students.jsp`, `admin-subjects.jsp`, `admin-subject.jsp`
  - **Static:** `js/admin-students.js`
- **Changed:**
  - **Java:**
    - `SecurityConfig`, `AuthController`, `Teacher`, `FaheemUserDetailsService`
    - `TeacherStudentService`, `TeacherStudentController`
    - repositories (new query methods only): `Assessment`, `LearningPath`, `Question`, `QuestionReport`, `QuizAttempt`, `Student`, `StudentProgress`, `Subject`, `Teacher`, `TutorTurn`
  - **JSP:** `auth-book.jsp`, `teacher-students.jsp`, `teacher-student-details.jsp`
  - **Static:** `js/auth-book.js`

## Beyond course basics (marked in the code)

- **Two `SecurityFilterChain` beans** with `@Order` and `securityMatcher`: one for `/admin/**` with its own login page, one for everything else. Each chain sets its own `userDetailsService(...)`.
- `@Value("${FAHEEM_ADMIN_USERNAME:}")` to read environment variables, plus `CommandLineRunner` (as in `DataSeeder`).
- **Spring Data projection interfaces with JPQL sub-query counts** (`TeacherRepository.AdminTeacherRow`, `SubjectRepository.AdminSubjectRow`). This is the same style as the existing `TeacherDashboardStudent`.
- `<details>`/`<summary>` for the Add teacher and Add subject bars, the same as Add a student.

---

# Admin dashboard, round 2: schools, subscriptions, revenue (same branch `admin-dashboard`)

Not committed or pushed. Built on top of round 1.

## School model

- **New `School`** (`schools` table): name (unique), plan, price, start date.
  - **Plan** is `MONTHLY` or `YEARLY`. It is stored as a plain string, the same way `Theme` is, and the values live in the `SubscriptionPlan` enum.
  - **Price** is what one payment costs, kept as a `BigDecimal` / `DECIMAL(10,2)`.
- **`Teacher.school`** is an optional `@ManyToOne`: a teacher can have no school. `School.teachers` is the `@OneToMany` side, with no cascade, so deleting a school can never delete teachers.
- **Students have no school column.** A student's school is their teachers' school (`Student.getSchoolNames()`, which lists every distinct school, or "No school").
- **New `SchoolPayment`** (`school_payments` table): one row per payment, with school, amount, paid date, and the period it covers (start and end dates, both included).

## Admin controls

| Page | What it does |
|---|---|
| **Schools** `/admin/schools` | Lists every school with its plan, price, teacher and student counts, total paid, next due date and status. **Add** a school. |
| **School** `/admin/schools/{id}` | **Edit** the school. **Teachers**: add one (it moves them if they were in another school) or unassign one. **Record a payment**: the form is pre-filled with the plan price, today, and the next period. **Payment history**. **Delete** is blocked while the school has teachers or payments (payments are kept so revenue stays complete). Only an empty school can be deleted. |
| **Teachers** | New **School** column with a dropdown and Save: assign, move, or choose "No school". The Add form now has an optional school. |
| **Students** | **Add** a student (name, username, password, optional teachers). A new **School** column shows the school(s) worked out from the teachers. The username opens the **student page**, where the admin can edit name, username and password, tick the student's **teachers** (one form for assign, move and unassign), or **delete** the student after a confirm page. Deleting also removes the student's shop purchases and question reports. These have no cascade, so without this step the delete would fail on a foreign key. |
| **Revenue** `/admin/revenue` | Total revenue, this year, this month. **Due and overdue** table (overdue first). **Revenue per school**, highest first. Latest 10 payments. |
| **Overview** | New cards for **Total revenue** (with this month) and **Schools**, plus a **Payments due** list when any school is due or overdue. |

### Due / overdue rule (`SchoolAccount`)

- **Next due date** = the day after the last day already paid for, or the start date if nothing is paid yet.
- **Overdue**: the next due date has passed.
- **Due soon**: the next due date is today or within the next 7 days.
- **Not started**: nothing paid yet, and the start date is more than 7 days away.
- **Paid up**: anything else.
- "Today" comes from the app's `Clock` (Asia/Jerusalem), like the daily challenge.

### Payment checks (`AdminSchoolService.recordPayment`)

- The amount must be more than 0, have at most 2 decimals, and fit in `DECIMAL(10,2)`.
- The paid date can't be in the future.
- The period can't end before it starts.
- The period can't overlap one this school has already paid for.

## Fix to round 1

- `teachers.disabled` now has `@ColumnDefault("false")`. Before, Hibernate ran `add column disabled ... not null` with no default. On a database that already has teachers, H2 refused it, so the column was never added and teacher pages broke. MySQL fills old rows with 0, so it would probably have worked there, but now it works on both.

## Database (Hibernate `ddl-auto=update` adds these on restart)

- **New tables**: `schools`, `school_payments` (with a foreign key to `schools`).
- `teachers`: new **nullable** column `school_id` with a foreign key to `schools`. Existing teachers get NULL, which means "no school".

## Files

- **New:**
  - **Java:**
    - `models/School.java`, `models/SchoolPayment.java`, `models/SubscriptionPlan.java`
    - `repositories/SchoolRepository.java`, `repositories/SchoolPaymentRepository.java`
    - `dto/SchoolAccount.java`
    - `services/AdminSchoolService.java`, `services/AdminStudentService.java`
    - `controllers/AdminSchoolController.java`, `controllers/AdminStudentController.java`
  - **JSP:** `admin-schools.jsp`, `admin-school.jsp`, `admin-revenue.jsp`, `admin-student.jsp`, `admin-student-delete.jsp`, `admin-status-badge.jspf`
  - **Static:** `js/admin-confirm.js` (asks "are you sure?" before deleting a school or unassigning a teacher)
- **Changed:**
  - **Java:**
    - `Teacher` (school, column default), `Student` (`getSchoolNames`)
    - `TeacherRepository`, `StudentRepository`, `ShopPurchaseRepository`, `QuestionReportRepository`
    - `AdminService`, `AdminTeacherService`
    - `AdminController` (Students moved to `AdminStudentController`), `AdminTeacherController`
  - **JSP:** `admin-nav.jspf` (Schools and Revenue links), `admin-overview.jsp`, `admin-teachers.jsp`, `admin-students.jsp`

## Beyond course basics (marked in the code)

- `@ColumnDefault` (Hibernate annotation).
- `BigDecimal` for money, and `<fmt:formatNumber>` from the JSTL `fmt` tags to show it.
- `Clock` and `LocalDate` date maths (`plusMonths`, `toEpochDay`).
- JPQL sub-queries in a projection, including `count(distinct ...)`, `coalesce(sum(...), 0)` and `max(...)` (`SchoolRepository.findAdminRows`).
- `event.submitter` in `admin-confirm.js` (renamed `confirm-delete.js` in round 3).

# Admin dashboard, round 3: one login, several admins, USD, confirmations (same branch `admin-dashboard`)

Not committed or pushed. Built on top of rounds 1 and 2.

## One sign-in page for everyone

- `/admin/login`, its page and its separate security chain are **removed**. Admins sign in at the normal **`/login`** with their **email**, like teachers. They land on `/admin`.
- `FaheemUserDetailsService` checks an email in this order: `admins` table (`ROLE_ADMIN`), then `teachers` (disabled teachers are still refused). Anything that is not an email is a student username.
- `AdminUserDetailsService` is deleted, so there is again one `UserDetailsService` (the startup warning about two of them is gone).
- An email can belong to an admin **or** a teacher, not both. Creating a teacher with an admin's email, or an admin with a teacher's email, is refused.
- The sign-in subtitle now says "Teachers and admins use their email, students their username."

## Admins

- `Admin` now has an **`email`** (unique) instead of a username.
- **Starting admins:** `AdminSeeder` creates `emil@faheem.com`, `bashar@faheem.com` and `yousef@faheem.com` at startup. They share one starting password, read from the environment variable **`FAHEEM_ADMIN_PASSWORD`** (BCrypt-hashed).
  - Not set: no admin is made (one log line says so).
  - Shorter than 8 characters or longer than 72 bytes: refused.
  - An admin that already exists is skipped: its password is never overwritten on restart.
  - `FAHEEM_ADMIN_USERNAME` is no longer used.
- **New page `/admin/admins`** ("Admins" in the menu): lists every admin and marks "(you)". Any admin can **add an admin** (email, password, confirm password).

## Other changes

| Item | Change |
|---|---|
| **Currency** | Every amount shows in **USD** (`$1,200.00`). Price and amount labels say "(USD)". |
| **Teachers table** | The school dropdown in each row gets real padding, a border, a rounded corner and room for its arrow. Tailwind's reset was stripping the browser's default look. |
| **Delete confirmations** | Every delete button asks "Are you sure…?" first (`confirm-delete.js`, renamed from `admin-confirm.js`, now loaded on teacher and student pages too). It covers: admin delete teacher, student and school, and unassign; teacher delete student, topic and subject. Cancel keeps the item. |
| **Subjects** | The admin **Subjects** pages are removed. Teachers manage their own subjects as before. A teacher who still owns subjects can't be deleted by the admin. The message now says: disable the account instead, or the teacher deletes those subjects first. |
| **Overview** | The assessments count is removed. The cards are Total revenue, Schools, Teachers and Students. |
| **Register page** | Still closed. It now has a **Contact us** link that opens an email to `contact@faheem.com`, with the three admins in CC. |
| **Multiple teachers** | Confirmed, no change needed. A student can have several teachers (`student_teachers` join table). The admin ticks them on the student page, and a student's own teacher can add a colleague. |

## Database (Hibernate `ddl-auto=update`)

- `admins.email` is added.
- **Fix for databases that ran round 1** (e.g. Bashar's): the old `admins.username` column was `NOT NULL`, so creating any new admin failed with "Field 'username' doesn't have a default value" and the app stopped at startup. Now:
  - `LegacySchemaMigration` makes `admins.username` nullable on MySQL at startup, the same way it already handles the old `difficulty` columns. It deletes nothing.
  - `AdminSeeder` catches a failure and prints one line instead of stopping the whole app.
  - On a fresh database the column never exists and nothing happens.

## Files

- **Added:** `forms/AdminForm.java`, `controllers/AdminAccountController.java`, `WEB-INF/admin-admins.jsp`, `static/js/confirm-delete.js` (was `admin-confirm.js`)
- **Changed:**
  - **Java:** `SecurityConfig`, `FaheemUserDetailsService`, `Admin`, `AdminRepository`, `AdminSeeder`, `AdminService`, `AdminTeacherService`, `AdminController`
  - **JSP:** `auth-book.jsp`, `admin-nav.jspf`, `admin-overview.jsp`, `admin-teachers.jsp`, `admin-teacher-delete.jsp`, `admin-student-delete.jsp`, `admin-school.jsp`, `admin-schools.jsp`, `admin-revenue.jsp`, `teacher-head.jspf`, `student-head.jspf`, `teacher-student-delete.jsp`, `teacher-subject.jsp`
  - Repositories: unused round-1 `count...` methods for the old Subjects page were removed.
- **Deleted:**
  - `AdminUserDetailsService.java`, `AdminSubjectController.java`, `AdminSubjectService.java`, `dto/SubjectRemovalCheck.java`
  - `admin-login.jsp`, `admin-subjects.jsp`, `admin-subject.jsp`

## Beyond course basics (marked in the code)

- `event.submitter` and `window.confirm` in `confirm-delete.js`.
- `@Value("${FAHEEM_ADMIN_PASSWORD:}")` with a `CommandLineRunner`.
- A `mailto:` link with `cc` and `subject`.

# Assessment review, auto-complete, fewer messages (same branch `admin-dashboard`)

Not committed or pushed. Built on top of the admin rounds.

## Teacher review for every assessment

- Every new assessment attempt is saved as **Waiting for review**. The student sees an **orange note** instead of a success message, in two places: on the "Assessment complete" panel and on the result page. The result page heading also says "Thanks for finishing" instead of "Excellent work" until the teacher decides.
- The teacher dashboard has a new **Assessments to review** panel. Each row shows the student, subject, score and date, plus which learning path steps a pass would complete. There is a **Passed** and a **Not passed** button for each. A teacher sees only attempts on their own subjects. A second decision on the same attempt is refused (404).
- After the review the student sees a **green "Passed!"** or a **red "Not passed."** note on the result page. The Assessments page has a new **Your recent results** list (the newest 10), with a Waiting / Passed / Not passed badge on each result and a link to its result page.
- Attempts made before this change have no review status. They show no note and never appear for review.

## Auto-complete at 80%

- When the teacher marks an attempt **Passed**, every step on the student's learning path for that subject is marked complete if its topic scored **80% or more** in that attempt. A manual assessment covers one topic, so for those it is simply the overall score.
- **Why after the pass, not at submission:** completing at submission would let a "Not passed" contradict a step that is already done. In the meantime the student could also have opened that page's gold pack. Waiting for the pass means nothing ever has to be undone.
- What each outcome does:
  - Not passed: completes nothing, even at 80%+.
  - Passed with a topic under 80%: completes nothing for that topic.
- The student's own **Mark complete** button still works as before.

## Fewer messages

- **Mark complete** now shows only the "✔ Page complete!" pop-up that fades away. The green "Step marked complete." message is gone. "Mark not done" still says "Step marked incomplete."
- **Sign out** now goes to plain `/login`, and the "You have been signed out." message is removed from `auth-book.jsp`.

## Database (Hibernate `ddl-auto=update`)

- `quiz_attempts`: new columns `review_status` (varchar 20) and `reviewed_at` (datetime). Both are **nullable**, so MySQL adds them to a table that already has rows. Null means "from before reviews".

## Files

- **Added:** `services/AssessmentReviewService.java`, `controllers/TeacherReviewController.java` (`POST /teacher/attempts/{id}/review`)
- **Changed:**
  - **Java:** `QuizAttempt`, `QuizAttemptRepository`, `AssessmentSubmissionService`, `StudentLearningPathService` (`completeSteps`), `StudentLearningPathController`, `AssessmentController`, `DashboardController`, `SecurityConfig`
  - **JSP:** `assessment.jsp`, `assessmentResult.jsp`, `assessmentSubjects.jsp`, `teacherDashboard.jsp`, `auth-book.jsp`

## Beyond course basics (marked in the code)

- A Java `record` (`AssessmentReviewService.ReviewRow`), read in the JSP as `${row.attempt()}`.
- `stream().map(...).toList()` in `AssessmentReviewService`.
- The shared `Clock` bean for `reviewedAt`.
- A derived query that walks two relations: `findBySubjectTeacherIdAndReviewStatus...`.
