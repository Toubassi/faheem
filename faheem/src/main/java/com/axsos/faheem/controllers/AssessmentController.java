package com.axsos.faheem.controllers;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.axsos.faheem.models.Question;
import com.axsos.faheem.models.QuizAttempt;
import com.axsos.faheem.services.AssessmentSubmissionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AssessmentController {
	 private final AssessmentSubmissionService assessmentService;

	    public AssessmentController(
	            AssessmentSubmissionService assessmentService) {

	        this.assessmentService = assessmentService;
	    }


	    // Display assigned subjects
	    @GetMapping("/student/assessments")
	    public String showSubjects(
	            Principal principal, Model model) {

	        model.addAttribute(
	                "subjects",
	                assessmentService.getAssignedSubjects(
	                        principal.getName()));

	        return "assessmentSubjects";
	    }


	    // Start an assessment
	    @GetMapping("/student/assessment/start/{subjectId}")
	    public String startAssessment(
	            @PathVariable("subjectId") Long subjectId,
	            Principal principal,
	            HttpSession session,
	            Model model) {

	        List<Question> questions =
	                assessmentService.getAssessmentQuestions(
	                        subjectId, principal.getName());


	        // Generate a unique token
	        String submissionToken =
	                UUID.randomUUID().toString();


	        // Store the original question IDs
	        List<Long> questionIds = new ArrayList<>();

	        for (Question question : questions) {

	            questionIds.add(question.getId());
	        }


	        // Store assessment information on the server
	        session.setAttribute(
	                "assessmentToken", submissionToken);

	        session.setAttribute(
	                "assessmentSubjectId", subjectId);

	        session.setAttribute(
	                "assessmentQuestionIds", questionIds);

	        session.setAttribute(
	                "assessmentUsername", principal.getName());


	        // Send information to JSP
	        model.addAttribute("questions", questions);
	        model.addAttribute("subjectId", subjectId);

	        model.addAttribute(
	                "subjectName",
	                questions.get(0).getTopic()
	                        .getSubject().getName());

	        model.addAttribute(
	                "submissionToken", submissionToken);

	        return "assessment";
	    }


	    // Submit and grade an assessment
	    @PostMapping("/student/assessment/submit/{subjectId}")
	    public String submitAssessment(
	            @PathVariable("subjectId") Long subjectId,
	            @RequestParam("submissionToken") String token,
	            @RequestParam Map<String, String> submittedAnswers,
	            Principal principal,
	            HttpSession session) {


	        // Return existing result for repeated submissions
	        QuizAttempt existingAttempt =
	                assessmentService.findExistingAttempt(
	                        token, principal.getName());

	        if (existingAttempt != null) {

	            if (!existingAttempt.getSubject()
	                    .getId().equals(subjectId)) {

	                throw new ResponseStatusException(
	                        HttpStatus.BAD_REQUEST,
	                        "Invalid assessment subject");
	            }

	            return "redirect:/student/assessment/"
	                    + existingAttempt.getId() + "/result";
	        }


	        // Retrieve the original assessment information
	        String sessionToken = (String)
	                session.getAttribute("assessmentToken");

	        Long sessionSubjectId = (Long)
	                session.getAttribute("assessmentSubjectId");

	        String sessionUsername = (String)
	                session.getAttribute("assessmentUsername");


	        // Validate the assessment session
	        if (!token.equals(sessionToken)
	                || !subjectId.equals(sessionSubjectId)
	                || !principal.getName().equals(sessionUsername)) {

	            throw new ResponseStatusException(
	                    HttpStatus.BAD_REQUEST,
	                    "Invalid or expired assessment session");
	        }


	        @SuppressWarnings("unchecked")
	        List<Long> questionIds = (List<Long>)
	                session.getAttribute("assessmentQuestionIds");

	        if (questionIds == null || questionIds.isEmpty()) {

	            throw new ResponseStatusException(
	                    HttpStatus.BAD_REQUEST,
	                    "Assessment questions not found");
	        }


	        // Grade and save
	        QuizAttempt attempt =
	                assessmentService.submitAssessment(
	                        subjectId,
	                        principal.getName(),
	                        token,
	                        questionIds,
	                        submittedAnswers);


	        // Redirect to the existing results page
	        return "redirect:/student/assessment/"
	                + attempt.getId() + "/result";
	    }
}
