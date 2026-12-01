package com.nutriwell.backend.dto;

import java.time.LocalDate;

public record SleepLogRequest(Integer userId, Double hoursSlept,
        String sleepQuality, LocalDate loggedDate) { }
