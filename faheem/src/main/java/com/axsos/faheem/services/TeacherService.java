package com.axsos.faheem.services;

import java.security.Principal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Teacher;
import com.axsos.faheem.models.Theme;
import com.axsos.faheem.repositories.QuestionReportRepository;
import com.axsos.faheem.repositories.ShopPurchaseRepository;
import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.repositories.StudentRepository.TeacherDashboardStudent;
import com.axsos.faheem.repositories.SubjectRepository;
import com.axsos.faheem.repositories.TeacherRepository;

/*
 * The signed-in teacher: finding their account, their dashboard, the
 * classroom reward, shop requests and reported questions.
 *
 * Every lookup uses the teacher's id, so a teacher only ever reaches their
 * own students and subjects.
 */
@Service
public class TeacherService {

	private final TeacherRepository teacherRepo;
	private final StudentRepository studentRepo;
	private final SubjectRepository subjectRepo;
	private final ShopPurchaseRepository shopPurchaseRepo;
	private final QuestionReportRepository questionReportRepo;
	private final AssessmentReviewService reviewService;
	private final TeacherAssessmentService assessmentService;

	public TeacherService(TeacherRepository teacherRepo, StudentRepository studentRepo, SubjectRepository subjectRepo,
			ShopPurchaseRepository shopPurchaseRepo, QuestionReportRepository questionReportRepo,
			AssessmentReviewService reviewService, TeacherAssessmentService assessmentService) {
		this.teacherRepo = teacherRepo;
		this.studentRepo = studentRepo;
		this.subjectRepo = subjectRepo;
		this.shopPurchaseRepo = shopPurchaseRepo;
		this.questionReportRepo = questionReportRepo;
		this.reviewService = reviewService;
		this.assessmentService = assessmentService;
	}

	// The account of whoever is signed in (teachers sign in with their email).
	public Teacher current(Principal principal) {
		return teacherRepo.findByEmail(principal.getName())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
	}

	public Long currentId(Principal principal) {
		return current(principal).getId();
	}

	public String displayName(Teacher teacher) {
		String name = (teacher.getFirstName().strip() + " " + teacher.getLastName().strip()).strip();
		return name.isEmpty() ? teacher.getEmail() : name;
	}

	@Transactional(readOnly = true)
	public Map<String, Object> dashboard(Teacher teacher, String search, Long subjectId, boolean leastFirst) {
		Long teacherId = teacher.getId();
		var subjects = subjectRepo.findByTeacherIdOrderByNameAsc(teacherId);
		Long selectedSubject = subjects.stream().anyMatch(subject -> subject.getId().equals(subjectId)) ? subjectId : null;
		String term = search == null ? "" : search.strip();
		Map<String, Object> page = new HashMap<>();
		page.put("teacher", teacher);
		page.put("teacherDisplayName", displayName(teacher));
		page.put("topStudent", studentRepo.findTopRosterStudents(teacherId, PageRequest.of(0, 1)).stream().findFirst()
				.filter(student -> student.getTotalXp() > 0 || student.getActivityCount() > 0).orElse(null));
		page.put("requests", shopPurchaseRepo.findOpenForTeacher(teacherId));
		page.put("reports", questionReportRepo.findOpenForTeacher(teacherId));
		page.put("reviews", reviewService.waitingForTeacher(teacherId));
		page.put("drafts", assessmentService.draftsFor(teacherId));
		page.put("subjects", subjects);
		page.put("selectedSubject", selectedSubject);
		page.put("search", term);
		List<TeacherDashboardStudent> roster = studentRepo.findTeacherDashboardRoster(teacherId,
				term.toLowerCase(Locale.ROOT), selectedSubject);
		page.put("leastFirst", leastFirst);
		page.put("roster", leastFirst ? roster.stream()
				.sorted(Comparator.comparingInt(TeacherDashboardStudent::getTotalXp)
						.thenComparingLong(TeacherDashboardStudent::getActivityCount)).toList() : roster);
		return page;
	}

	// The weekly or monthly reward for the top student on the leaderboard.
	@Transactional
	public void saveReward(Long teacherId, String period, String emoji, String name) {
		String rewardName = name == null ? "" : name.strip();
		String rewardEmoji = emoji == null ? "" : emoji.strip();
		if (rewardName.isEmpty() || rewardName.length() > 60 || rewardEmoji.isEmpty() || rewardEmoji.length() > 16) {
			throw new IllegalArgumentException("Pick an emoji and give the reward a name (up to 60 letters).");
		}
		Teacher teacher = teacherRepo.findLockedById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."));
		teacher.setRewardPeriod("MONTHLY".equals(period) ? "MONTHLY" : "WEEKLY");
		teacher.setRewardEmoji(rewardEmoji);
		teacher.setRewardName(rewardName);
	}

	// A classroom item a student bought has been handed out.
	@Transactional
	public void purchaseDone(Long teacherId, Long purchaseId) {
		var purchase = shopPurchaseRepo.findOpenForTeacher(teacherId).stream()
				.filter(item -> item.getId().equals(purchaseId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found."));
		purchase.setDone(true);
		shopPurchaseRepo.save(purchase);
	}

	// A reported practice question was checked.
	@Transactional
	public void reportResolved(Long teacherId, Long reportId) {
		var report = questionReportRepo.findOpenForTeacher(teacherId).stream()
				.filter(item -> item.getId().equals(reportId)).findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found."));
		report.setResolved(true);
		questionReportRepo.save(report);
	}

	@Transactional
	public void setTheme(Long teacherId, String theme) {
		teacherRepo.findById(teacherId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Teacher account not found."))
				.setTheme(Theme.fromId(theme).getId());
	}
}
