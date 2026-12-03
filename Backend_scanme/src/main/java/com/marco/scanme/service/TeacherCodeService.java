package com.marco.scanme.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TeacherCodeService {
    private static final int MAX_FAILS = 5;
    private static final long LOCK_MS = 15 * 60 * 1000;

    private final String code;
    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();

    private static class Attempts { int fails; long lockedUntil; }

    public TeacherCodeService(@Value("${app.teacher.code}") String code) {
        this.code = code;
    }

    public synchronized void check(String ip, String given) {
        Attempts a = attempts.computeIfAbsent(ip, k -> new Attempts());
        long now = System.currentTimeMillis();
        if (a.lockedUntil > now)
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts, try later");

        if (MessageDigest.isEqual(code.getBytes(StandardCharsets.UTF_8),
                given.getBytes(StandardCharsets.UTF_8))) {
            attempts.remove(ip);
            return;
        }
        if (++a.fails >= MAX_FAILS) { a.fails = 0; a.lockedUntil = now + LOCK_MS; }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Wrong code");
    }
}