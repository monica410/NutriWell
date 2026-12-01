package com.nutriwell.backend.model;

import java.time.LocalDate;

public record ExerciseLog(int exerciseLogId, int userId, String exerciseType,
        Double durationMinutes, Double caloriesBurned, LocalDate loggedDate) { }
