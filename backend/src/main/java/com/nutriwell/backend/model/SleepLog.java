package com.nutriwell.backend.model;

import java.time.LocalDate;

public record SleepLog(int sleepLogId, int userId, Double hoursSlept,
        String sleepQuality, LocalDate loggedDate) { }
