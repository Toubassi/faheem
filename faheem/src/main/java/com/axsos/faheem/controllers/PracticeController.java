package com.axsos.faheem.controllers;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.axsos.faheem.config.StudentPrincipal;
import com.axsos.faheem.services.PracticeService;

/**
 * Practice questions for one subject. The set lives in the session and is
 * handled by PracticeService.
 */
@Controller
@RequestMapping("/student/practice/subject/{subjectId}")
public class PracticeController {

    private final PracticeService practiceService;

    public PracticeController(PracticeService practiceService) {
        this.practiceService = practiceService;
    }

    @GetMapping
    public String current(@PathVariable Long subjectId, @RequestParam(defaultValue = "false") boolean restart,
            @RequestParam(defaultValue = "") String from,
            @RequestHeader(name = "X-Requested-With", defaultValue = "") String requestedWith,
            Authentication authentication, HttpSession session, Model model) {
        model.addAllAttributes(practiceService.current(StudentPrincipal.idOf(authentication), subjectId, restart, session));
        model.addAttribute("from", from);
        return view(requestedWith);
    }

    @PostMapping
    public String answer(@PathVariable Long subjectId, @RequestParam String token, @RequestParam int choice,
            @RequestParam(defaultValue = "") String from,
            @RequestHeader(name = "X-Requested-With", defaultValue = "") String requestedWith,
            Authentication authentication, HttpSession session, Model model) {
        model.addAllAttributes(practiceService.answer(StudentPrincipal.idOf(authentication), subjectId, token, choice, session));
        model.addAttribute("from", from);
        return view(requestedWith);
    }

    // After the last question: send ticked questions to the teacher, or just continue.
    @PostMapping("/finish")
    public String finish(@PathVariable Long subjectId, @RequestParam(defaultValue = "continue") String action,
            @RequestParam(name = "report", required = false) List<Integer> report,
            @RequestParam(defaultValue = "") String from, Authentication authentication, HttpSession session,
            RedirectAttributes redirect) {
        int sent = practiceService.finish(StudentPrincipal.idOf(authentication), subjectId,
                "review".equals(action), report, session);
        if (sent < 0) {
            redirect.addFlashAttribute("error", "Tick the questions you think are wrong, then press Send for review.");
            redirect.addAttribute("from", from);
            return "redirect:/student/practice/subject/" + subjectId;
        }
        if (sent > 0) {
            redirect.addFlashAttribute("status", sent == 1 ? "1 question was sent to your teacher. Thank you!"
                    : sent + " questions were sent to your teacher. Thank you!");
        }
        if ("path".equals(from)) return "redirect:/student/learning-path";
        return "redirect:/student/subjects/" + subjectId;
    }

    // A fetch() from practice.js only needs the inner panel, not the whole page.
    private String view(String requestedWith) {
        return "XMLHttpRequest".equals(requestedWith) ? "student-practice-panel" : "student-practice";
    }
}
