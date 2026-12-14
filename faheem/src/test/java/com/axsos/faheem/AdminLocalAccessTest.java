package com.axsos.faheem;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.Clock;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.ui.ExtendedModelMap;

import com.axsos.faheem.controllers.AdminAccessController;
import com.axsos.faheem.services.AdminErrorService;
import com.axsos.faheem.services.AdminVerificationService;

class AdminLocalAccessTest {
    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void localSignInRequiresTheAdminPasswordAndWorksWithoutMailCredentials() {
        var mail = mock(JavaMailSender.class);
        var verification = new AdminVerificationService(new BCryptPasswordEncoder(), Optional.of(mail), "admin123",
                "admin@example.test", "", "", mock(AdminErrorService.class), Clock.systemUTC());
        var environment = new MockEnvironment();
        environment.setActiveProfiles("admin-local");
        var controller = new AdminAccessController(verification, new HttpSessionSecurityContextRepository(),
                environment);
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();
        var model = new ExtendedModelMap();
        String originalSessionId = request.getSession().getId();

        assertEquals("admin-access", controller.signIn("admin", "wrong", request, response, model));
        assertNull(request.getSession().getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        assertEquals("redirect:/admin/dashboard", controller.signIn("admin", "admin123", request, response, model));
        var session = request.getSession(false);
        assertNotEquals(originalSessionId, session.getId());
        var context = (SecurityContext) session.getAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertEquals("ROLE_ADMIN", context.getAuthentication().getAuthorities().iterator().next().getAuthority());
        verifyNoInteractions(mail);
    }
}
