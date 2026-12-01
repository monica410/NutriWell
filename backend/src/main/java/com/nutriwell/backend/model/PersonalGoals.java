package com.nutriwell.backend.model;

import java.util.Map;

public record PersonalGoals(
        int userId,
        Double caloriesKcal,
        Double proteinG,
        Double carbohydratesG,
        Double totalFatG,
        Double fiberG,
        Double totalSugarG,
        Double sodiumMg,
        Double saturatedFatG,
        Double waterMl,
        Double sleepHours,
        Double exerciseMinutes,
        Map<String, Boolean> maxGoals
) { }
