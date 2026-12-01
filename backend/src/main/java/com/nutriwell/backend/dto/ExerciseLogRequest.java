package com.nutriwell.backend.dto;

import java.time.LocalDate;

public record ExerciseLogRequest(Integer userId, String exerciseType,
        Double durationMinutes, Double caloriesBurned, LocalDate loggedDate) { }
