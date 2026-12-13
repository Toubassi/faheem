package com.axsos.faheem.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.axsos.faheem.repositories.StudentRepository;
import com.axsos.faheem.services.StudentActivityService;
import com.axsos.faheem.services.StudentRewardsService;

@Configuration
public class StudentNavigationConfig implements WebMvcConfigurer {
    private final StudentRepository studentRepo;
    private final StudentRewardsService rewardsService;
    private final StudentActivityService activityService;

    public StudentNavigationConfig(StudentRepository studentRepo, StudentRewardsService rewardsService,
            StudentActivityService activityService) {
        this.studentRepo = studentRepo;
        this.rewardsService = rewardsService;
        this.activityService = activityService;
    }

    // Populate the common navbar only for rendered student views, after any XP updates in the handler.
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            // Any student page counts as signing in today for the daily streak.
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                if (request.getUserPrincipal() instanceof Authentication authentication) {
                    rewardsService.markSeen(StudentPrincipal.idOf(authentication));
                }
                return true;
            }

            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                    ModelAndView view) {
                if (view == null || view.getViewName() == null || view.getViewName().startsWith("redirect:")
                        || !(request.getUserPrincipal() instanceof Authentication authentication)) return;
                var studentId = StudentPrincipal.idOf(authentication);
                studentRepo.findById(studentId).ifPresent(student -> {
                    view.addObject("navXp", student.getTotalXp());
                    view.addObject("navLevel", student.getLevel());
                    view.addObject("navStreak", activityService.streak(studentId));
                    view.addObject("navGold", student.getGold());
                    view.addObject("navXpThisLevel", student.getTotalXp() % 100);
                    view.addObject("navLevelTitle", student.getLevelTitle());
                    view.addObject("navName", student.getFirstName() + " " + student.getLastName());
                    String first = student.getFirstName() == null ? "" : student.getFirstName().strip();
                    view.addObject("navInitial", first.isEmpty() ? "?" : first.substring(0, 1).toUpperCase());
                    // Lets level-up.js remember the last level seen per student.
                    view.addObject("navStudentId", studentId);
                });
            }
        }).addPathPatterns("/student/**");
    }
}
