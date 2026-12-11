package com.axsos.faheem.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClassroomTimeConfig {
    @Bean
    Clock classroomClock(@Value("${faheem.daily-challenge.zone:Asia/Jerusalem}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
