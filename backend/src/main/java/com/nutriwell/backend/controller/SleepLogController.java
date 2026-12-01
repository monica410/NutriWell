package com.nutriwell.backend.controller;

import com.nutriwell.backend.dto.SleepLogRequest;
import com.nutriwell.backend.model.SleepLog;
import com.nutriwell.backend.service.SleepLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/sleep-logs")
@CrossOrigin(origins = "http://localhost:5173")
public class SleepLogController {
    private final SleepLogService service;
    public SleepLogController(SleepLogService service) { this.service = service; }
    @PostMapping public ResponseEntity<SleepLog> create(@RequestBody SleepLogRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }
    @GetMapping public SleepLog get(@RequestParam int userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) { return service.get(userId, date); }
    @PatchMapping("/{id}") public ResponseEntity<Void> update(@PathVariable int id, @RequestBody SleepLogRequest request) {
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
