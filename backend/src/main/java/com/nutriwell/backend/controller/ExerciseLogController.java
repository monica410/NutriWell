package com.nutriwell.backend.controller;

import com.nutriwell.backend.dto.ExerciseLogRequest;
import com.nutriwell.backend.model.ExerciseLog;
import com.nutriwell.backend.service.ExerciseLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exercise-logs")
@CrossOrigin(origins = "http://localhost:5173")
public class ExerciseLogController {
    private final ExerciseLogService service;
    public ExerciseLogController(ExerciseLogService service) { this.service = service; }
    @PostMapping public ResponseEntity<ExerciseLog> create(@RequestBody ExerciseLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping public List<ExerciseLog> get(@RequestParam int userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) { return service.get(userId, date); }
    @PatchMapping("/{id}") public ResponseEntity<Void> update(@PathVariable int id, @RequestBody ExerciseLogRequest request) {
        service.update(id, request); return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable int id, @RequestParam int userId) {
        service.delete(id, userId); return ResponseEntity.noContent().build();
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handle(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(Map.of("error",
                exception.getReason() == null ? "Unable to process the request." : exception.getReason()));
    }
}
