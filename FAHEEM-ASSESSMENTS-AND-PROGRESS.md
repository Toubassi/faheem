# Faheem assessments, practice, and progress

AI-generated assessments open as drafts. The owner can correct choices, the answer key, and explanations on the review page. The server validates every answer and requires explicit confirmation before saving the changes and publishing in one transaction.

## Teacher subject management

- Each topic has its own edit, delete, and assessment actions. Topic updates preserve the topic ID and enforce unique names within a subject. Deletion requires confirmation and preserves topics with questions or dependent student work. The assessment link opens the authoring form with that topic selected.

- **My subjects** links directly to the topic form for each subject. Creating a subject opens the same form. A topic needs a name, with description and difficulty available under optional fields. The service checks for duplicate topic names within the subject.
- The **Subject library** lists existing subjects from the database. Adding one creates an independent subject for the current teacher and copies the topic names and difficulty levels. Curriculum files, descriptions, assessments, student assignments, and progress stay with the original.
- Teachers can edit the name and description of their own subjects. The subject ID and its links stay intact. Deletion requires confirmation and an authenticated POST with a CSRF token. Subjects with student assignments, assessments, or other dependent student records are protected from deletion.

## Curriculum practice

- `CurriculumMaterials` reads the selected subject's PDF and image uploads and encodes them as native Gemini inline data. Both `LearningPathService` and `TeacherAssessmentService` use it.
- `LearningPathService` looks up the Open Trivia DB category using only the subject name. Mathematics uses category 19. Topic names cannot switch a subject to another category.
- When a teacher has uploaded a curriculum, Gemini checks the candidate trivia question and its answer against the file and selected topic. It can reuse a supported candidate, write a practice question from the file, or report that the file lacks relevant material. The app checks that a generated question includes four distinct choices and a valid answer.
- Older subjects without an uploaded file can still use subject-category trivia or their existing topic-specific question bank. Published assessments and unpublished drafts are kept out of the practice question bank.
- `PracticeController` retains each correct answer in the server session, then consumes the question token on submission so duplicate requests cannot award points twice.

## Timed assessments

- `TeacherAssessmentController`, `TeacherAssessmentService`, and the teacher authoring page require ten distinct prompts for a new assessment. The existing publishing step still controls when AI drafts become available to students.
- `AssessmentController` checks the student's subject assignment, then chooses ten distinct questions. It starts with the selected published assessment and fills older, shorter assessments from the same subject's published bank. The assessment page receives one question at a time.
- `AssessmentSitting` records each question's deadline and the current answer index on the server. Each question has 60 seconds. Reloading preserves the current question and deadline. An expired question counts as unanswered, even if a late request includes an answer.
- `timed-assessment.js` shows the countdown and reports pointer exit, loss of window focus, tab changes, and 30 seconds of inactivity. Pointer movement, keyboard input, and touch count as activity. The server grants a 10-second warning. Returning in time clears the warning and leaves the question deadline in place. If the warning expires, the attempt ends without a score or XP.
- A retry leaves out the prompts from the abandoned attempt. Publish two sets of ten distinct questions to guarantee an immediate fresh retry for a subject.
- `AssessmentSubmissionService` grades the completed sitting, saves the score and topic progress, and awards XP in one transaction. The submission token protects against duplicate grading.

## XP, levels, streaks, and progress

- Assessments and practice give 5 XP per correct answer. The student's level increases each time the total crosses a 100 XP boundary.
- `StudentActivityService` records practice activity and combines its dates with completed assessment dates. A streak counts consecutive local calendar days with activity. A streak ending yesterday is still displayed until today passes.
- Assessment and curriculum-aligned practice scores contribute to a topic's mastery average. General category trivia can award XP and count toward the streak. It contributes to topic mastery only when checked against that topic's uploaded material.
- The dashboard shows curriculum progress as the percentage of assigned topics with a recorded result. Mastery measures accuracy. School-year charts show monthly averages of completed assessment scores by subject.

## Navigation and teacher access

- Existing JSP files stay in `faheem/src/main/webapp/WEB-INF`. Student pages use `student-classroom-nav.jspf` and teacher pages use `teacher-classroom-nav.jspf`. The left side holds the logo and page links. Sign out and the available student metrics appear on the right.
- `StudentNavigationConfig` loads the current XP, level, and streak after the controller finishes rendering the page model, so grading results are reflected immediately.
- Teachers open **View dashboard** next to a student or from the student's details page. `StudentDashboardController` checks roster ownership on the server and renders the student's progress in a read-only view.

## Local MySQL setup

1. In IntelliJ, open **Run → Edit Configurations → FaheemApplication → Environment variables**.
2. Set `SPRING_DATASOURCE_PASSWORD` to your local MySQL password. The project defaults to the `root` account and the `faheem` database. If you use a different MySQL account, also set `SPRING_DATASOURCE_USERNAME`.
3. Apply the settings and run Faheem again. MySQL error 1045 means the server rejected the account credentials.

`FaheemApplication` locates `src/main/webapp` from the compiled classes for local runs. This lets Tomcat find the JSPs when IntelliJ starts Faheem from the repository root.

## Gemini setup

1. Create a key in [Google AI Studio](https://aistudio.google.com/app/api-keys).
2. In IntelliJ, open **Run → Edit Configurations → FaheemApplication**. In **Environment variables**, set `GEMINI_API_KEY` to your key.
3. Apply the changes, stop the current Faheem run, and start it again. Open the AI Tutor and send a short message to check the connection.

- `GeminiClient` sends tutor chat, curriculum practice, assessment generation, and feedback to Google's native API using the fixed `gemini-3.5-flash-lite` model.
- Tutor requests include the selected subject and topic and recent conversation turns. Assessment and curriculum practice requests ask Gemini for JSON, which the services validate before use.
- `TutorTurn` stores full replies in a `LONGTEXT` column. At startup, `MySqlStorageMigration` widens existing MySQL reply columns in place while preserving chat history.
- When Gemini returns HTTP 503, `GeminiClient` makes one retry after a short delay. If Google sends a `Retry-After` header or the retry also fails, the tutor keeps the draft and displays the availability message. [Gemini troubleshooting guide](https://aistudio.google.com/docs/troubleshooting#retry-strategy)
- Previously generated questions and feedback remain readable. Newly generated records use the Gemini source label.
- If Faheem reports a quota or rate limit, check the Gemini project in [Google AI Studio](https://aistudio.google.com/rate-limit).

## Requirements that still depend on setup

- Subjects need an uploaded PDF or image set for curriculum-grounded practice. A retry after an expired warning requires ten published questions that were absent from the abandoned sitting.
- Browsers report pointer and visibility events. A regular web app cannot physically confine the cursor or guarantee delivery of a browser event after a crash or lost network connection. The server still checks recorded warnings and question deadlines.
