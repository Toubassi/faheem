package com.axsos.faheem.services;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminVerificationService {
    private static final String CHALLENGE = AdminVerificationService.class.getName() + ".challenge";
    private final PasswordEncoder passwords;
    private final String passwordHash;
    private final Optional<JavaMailSender> mail;
    private final String email;
    private final String sender;
    private final boolean mailConfigured;
    private final AdminErrorService errors;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();
    private Instant nextSend = Instant.MIN;

    public AdminVerificationService(PasswordEncoder passwords, Optional<JavaMailSender> mail,
            @Value("${faheem.admin.password:}") String password, @Value("${faheem.admin.email:}") String email,
            @Value("${faheem.admin.mail-from:}") String sender, @Value("${spring.mail.password:}") String mailPassword,
            AdminErrorService errors, Clock clock) {
        this.passwords = passwords;
        this.passwordHash = password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72
                ? null : passwords.encode(password);
        this.mail = mail;
        this.email = email;
        this.sender = sender;
        this.mailConfigured = mail.isPresent() && !email.isBlank() && !sender.isBlank() && !mailPassword.isBlank();
        this.errors = errors;
        this.clock = clock;
    }

    public boolean checkPassword(String username, String password) {
        return passwordHash != null && "admin".equals(username)
                && password.getBytes(StandardCharsets.UTF_8).length <= 72
                && passwords.matches(password, passwordHash);
    }

    public Result sendCode(String username, String password, HttpSession session) {
        if (passwordHash == null || !mailConfigured) return Result.UNAVAILABLE;
        if (!checkPassword(username, password)) return Result.INVALID;
        if (!reserveSend()) return Result.RATE_LIMITED;

        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        var message = new SimpleMailMessage();
        message.setFrom(sender);
        message.setTo(email);
        message.setSubject("Faheem admin verification code");
        message.setText("Your Faheem admin verification code is " + code
                + ". It expires in 10 minutes. Ignore this email if you did not request it.");
        try {
            mail.orElseThrow().send(message);
        } catch (MailException failure) {
            errors.record(503, "Admin verification email", failure);
            return Result.UNAVAILABLE;
        }
        session.setAttribute(CHALLENGE, new Challenge(code, clock.instant().plusSeconds(600)));
        return Result.SENT;
    }

    private synchronized boolean reserveSend() {
        Instant now = clock.instant();
        if (now.isBefore(nextSend)) return false;
        nextSend = now.plusSeconds(60);
        return true;
    }

    public boolean pending(HttpSession session) {
        return challenge(session) instanceof Challenge challenge && challenge.active(clock.instant());
    }

    public boolean verify(HttpSession session, String code) {
        return challenge(session) instanceof Challenge challenge && challenge.verify(code, clock.instant());
    }

    private Object challenge(HttpSession session) {
        return session == null ? null : session.getAttribute(CHALLENGE);
    }

    public enum Result { SENT, INVALID, RATE_LIMITED, UNAVAILABLE }

    private static final class Challenge {
        private final byte[] code;
        private final Instant expiresAt;
        private int attempts = 5;

        private Challenge(String code, Instant expiresAt) {
            this.code = code.getBytes(StandardCharsets.US_ASCII);
            this.expiresAt = expiresAt;
        }

        private synchronized boolean active(Instant now) {
            return attempts > 0 && now.isBefore(expiresAt);
        }

        private synchronized boolean verify(String candidate, Instant now) {
            if (!active(now)) return false;
            attempts--;
            if (!candidate.matches("[0-9]{6}")
                    || !MessageDigest.isEqual(code, candidate.getBytes(StandardCharsets.US_ASCII))) return false;
            attempts = 0;
            return true;
        }
    }
}
