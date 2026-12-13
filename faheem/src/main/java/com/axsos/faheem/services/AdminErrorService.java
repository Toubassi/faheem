package com.axsos.faheem.services;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AdminErrorService {
    private static final Logger log = LoggerFactory.getLogger(AdminErrorService.class);
    private final LinkedHashMap<UUID, Incident> incidents = new LinkedHashMap<>();
    private final Clock clock;

    public AdminErrorService(Clock clock) {
        this.clock = clock;
    }

    public UUID record(int status, String operation, Throwable failure) {
        UUID reference = UUID.randomUUID();
        String type = failure == null ? "" : failure.getClass().getSimpleName();
        synchronized (this) {
            incidents.put(reference, new Incident(reference, clock.instant(), status, operation, type, false));
            if (incidents.size() > 100) incidents.pollFirstEntry();
        }
        log.error("Faheem error {}: {} {} ({})", reference, operation, status, type);
        return reference;
    }

    public synchronized List<Incident> recent() {
        return List.copyOf(incidents.reversed().values());
    }

    public synchronized void acknowledge(UUID reference) {
        incidents.computeIfPresent(reference, (id, incident) -> new Incident(id, incident.time(), incident.status(),
                incident.operation(), incident.type(), true));
    }

    public record Incident(UUID reference, Instant time, int status, String operation, String type,
                           boolean acknowledged) {}
}
