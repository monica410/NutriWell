package com.nutriwell.backend.service;

import com.nutriwell.backend.dto.ExerciseLogRequest;
import com.nutriwell.backend.model.ExerciseLog;
import com.nutriwell.backend.repository.ExerciseLogRepository;
import com.nutriwell.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExerciseLogService {
    private final ExerciseLogRepository repository;
    private final UserRepository userRepository;

    public ExerciseLogService(ExerciseLogRepository repository, UserRepository userRepository) {
        this.repository = repository; this.userRepository = userRepository;
    }

    public ExerciseLog create(ExerciseLogRequest request) {
        validate(request); return repository.save(request.userId(), request.exerciseType().trim(),
                request.durationMinutes(), request.caloriesBurned(), request.loggedDate());
    }

    public List<ExerciseLog> get(int userId, LocalDate date) {
        validateUser(userId); if (date == null) throw badRequest("A date is required.");
        return repository.findByUserIdAndDate(userId, date);
    }

    public void update(int id, ExerciseLogRequest request) {
        if (id <= 0) throw badRequest("A positive exercise log ID is required.");
        validate(request);
        if (!repository.update(id, request.userId(), request.exerciseType().trim(), request.durationMinutes(),
                request.caloriesBurned(), request.loggedDate())) throw notFound();
    }

    public void delete(int id, int userId) {
        if (id <= 0) throw badRequest("A positive exercise log ID is required.");
        validateUser(userId); if (!repository.delete(id, userId)) throw notFound();
    }

    private void validate(ExerciseLogRequest request) {
        if (request == null || request.loggedDate() == null) throw badRequest("A logged date is required.");
        validateUser(request.userId());
        if (request.exerciseType() == null || request.exerciseType().isBlank() || request.exerciseType().trim().length() > 100)
            throw badRequest("Enter an exercise type between 1 and 100 characters.");
        if (request.durationMinutes() == null || request.durationMinutes() <= 0 || request.durationMinutes() > 9999999)
            throw badRequest("Enter a positive duration up to 9999999 minutes.");
        if (request.caloriesBurned() != null && (request.caloriesBurned() < 0 || request.caloriesBurned() > 9999999))
            throw badRequest("Calories burned must be between 0 and 9999999.");
    }

    private void validateUser(Integer userId) {
        if (userId == null || userId <= 0) throw badRequest("A positive userId is required.");
        if (!userRepository.existsById(userId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User was not found.");
    }
    private static ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Exercise log entry was not found."); }
}
