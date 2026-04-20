package com.museum.notification.presentation.controller;

import com.museum.notification.application.dto.NotificationDto;
import com.museum.notification.application.dto.NotificationRequestDto;
import com.museum.notification.domain.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** Internal endpoint used by other services (User Service Observer trigger). */
    @PostMapping("/bulk")
    public ResponseEntity<List<NotificationDto>> bulk(@Valid @RequestBody List<NotificationRequestDto> requests) {
        if (requests == null || requests.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(202).body(notificationService.dispatchBulk(requests));
    }

    @GetMapping
    public List<NotificationDto> list() {
        return notificationService.listAll();
    }

    @GetMapping("/{id}")
    public NotificationDto getById(@PathVariable UUID id) {
        return notificationService.getById(id);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> notFound(NoSuchElementException e) {
        return ResponseEntity.status(404).body(e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}
