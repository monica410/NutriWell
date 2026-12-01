package com.nutriwell.backend.service;

import com.nutriwell.backend.dto.SleepLogRequest;
import com.nutriwell.backend.model.SleepLog;
import com.nutriwell.backend.repository.SleepLogRepository;
import com.nutriwell.backend.repository.UserRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
public class SleepLogService {
    private final SleepLogRepository repository;
    private final UserRepository userRepository;
    private static final java.util.Set<String> QUALITIES = java.util.Set.of("Poor", "Fair", "Good", "Excellent");

    public SleepLogService(SleepLogRepository repository, UserRepository userRepository) {
        this.repository = repository; this.userRepository = userRepository;
    }

    public SleepLog create(SleepLogRequest request) {
        validate(request);
        if (repository.findByUserIdAndDate(request.userId(), request.loggedDate()).isPresent()) throw exists();
        try { return repository.save(request.userId(), request.hoursSlept(), request.sleepQuality(), request.loggedDate()); }
        catch (DuplicateKeyException exception) { throw exists(); }
    }

    public SleepLog get(int userId, LocalDate date) {
        validateUser(userId); if (date == null) throw badRequest("A date is required.");
        return repository.findByUserIdAndDate(userId, date).orElseThrow(SleepLogService::notFound);
    }

    public void update(int id, SleepLogRequest request) {
        if (id <= 0) throw badRequest("A positive sleep log ID is required.");
        validate(request);
        if (!repository.update(id, request.userId(), request.hoursSlept(), request.sleepQuality(), request.loggedDate())) throw notFound();
    }

    public void delete(int id, int userId) {
        if (id <= 0) throw badRequest("A positive sleep log ID is required.");
        validateUser(userId); if (!repository.delete(id, userId)) throw notFound();
    }

    private void validate(SleepLogRequest request) {
        if (request == null || request.loggedDate() == null) throw badRequest("A logged date is required.");
        validateUser(request.userId());
        if (request.hoursSlept() == null || request.hoursSlept() <= 0 || request.hoursSlept() > 24)
            throw badRequest("Enter sleep between 0 and 24 hours.");
        if (request.sleepQuality() == null || !QUALITIES.contains(request.sleepQuality()))
            throw badRequest("Choose a valid sleep quality.");
    }

    private void validateUser(Integer userId) {
        if (userId == null || userId <= 0) throw badRequest("A positive userId is required.");
        if (!userRepository.existsById(userId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User was not found.");
    }
    private static ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private static ResponseStatusException notFound() { return new ResponseStatusException(HttpStatus.NOT_FOUND, "Sleep log entry was not found."); }
    private static ResponseStatusException exists() { return new ResponseStatusException(HttpStatus.CONFLICT, "Sleep is already logged for this day. Edit the existing entry instead."); }
}
