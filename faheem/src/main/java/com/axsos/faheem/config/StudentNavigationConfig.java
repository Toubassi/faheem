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
import com.axsos.faheem.services.StudentPrincipal;

@Configuration
public class StudentNavigationConfig implements WebMvcConfigurer {
    private final StudentRepository students;
    private final StudentActivityService activity;

    public StudentNavigationConfig(StudentRepository students, StudentActivityService activity) {
        this.students = students;
        this.activity = activity;
    }

    // Populate the common navbar only for rendered student views, after any XP updates in the handler.
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                    ModelAndView view) {
                if (view == null || view.getViewName() == null || view.getViewName().startsWith("redirect:")
                        || !(request.getUserPrincipal() instanceof Authentication authentication)) return;
                var studentId = StudentPrincipal.idOf(authentication);
                students.findById(studentId).ifPresent(student -> {
                    view.addObject("navXp", student.getTotalXp());
                    view.addObject("navLevel", student.getLevel());
                    view.addObject("navStreak", activity.streak(studentId));
                });
            }
        }).addPathPatterns("/student/**");
    }
}
