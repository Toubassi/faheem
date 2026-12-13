package com.axsos.faheem.controllers;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.env.Environment;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.axsos.faheem.config.SecurityConfig;
import com.axsos.faheem.services.AdminVerificationService;

@Controller
@RequestMapping("/admin")
public class AdminAccessController {
    private final AdminVerificationService verification;
    private final SecurityContextRepository contexts;
    private final boolean passwordOnly;

    public AdminAccessController(AdminVerificationService verification, SecurityContextRepository contexts,
            Environment environment) {
        this.verification = verification;
        this.contexts = contexts;
        this.passwordOnly = environment.matchesProfiles("admin-local");
    }

    @ModelAttribute("passwordOnly")
    public boolean passwordOnly() {
        return passwordOnly;
    }

    @GetMapping("/login")
    public String login() {
        return "admin-access";
    }

    @PostMapping("/login")
    public String signIn(@RequestParam String username, @RequestParam String password,
            HttpServletRequest request, HttpServletResponse response, Model model) {
        if (passwordOnly) {
            if (!verification.checkPassword(username, password)) {
                return failure(model, "The username or password is incorrect.", false);
            }
            return signInAdmin(request, response);
        }

        var result = verification.sendCode(username, password, request.getSession());
        return switch (result) {
            case SENT -> "redirect:/admin/verify";
            case INVALID -> failure(model, "The username or password is incorrect.", false);
            case RATE_LIMITED -> failure(model, "Wait one minute before requesting another code.",
                    verification.pending(request.getSession(false)));
            case UNAVAILABLE -> failure(model, "Verification email is unavailable. Try again later.", false);
        };
    }

    @GetMapping("/verify")
    public String verifyPage(HttpServletRequest request, Model model) {
        if (!verification.pending(request.getSession(false))) return "redirect:/admin/login";
        model.addAttribute("verifying", true);
        return "admin-access";
    }

    @PostMapping("/verify")
    public String verify(@RequestParam String code, HttpServletRequest request, HttpServletResponse response,
            Model model) {
        var session = request.getSession(false);
        if (!verification.verify(session, code)) {
            return verification.pending(session) ? failure(model, "Enter the six-digit code from your email.", true)
                    : failure(model, "The code expired or ran out of attempts. Request a new one.", false);
        }

        return signInAdmin(request, response);
    }

    private String signInAdmin(HttpServletRequest request, HttpServletResponse response) {
        // Replace the pre-login session and its CSRF token before granting admin access.
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        var authentication = UsernamePasswordAuthenticationToken.authenticated("admin", null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority(SecurityConfig.VERIFIED_ADMIN)));
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        return "redirect:/admin/dashboard";
    }

    private String failure(Model model, String message, boolean verifying) {
        model.addAttribute("error", message);
        model.addAttribute("verifying", verifying);
        return "admin-access";
    }
}
