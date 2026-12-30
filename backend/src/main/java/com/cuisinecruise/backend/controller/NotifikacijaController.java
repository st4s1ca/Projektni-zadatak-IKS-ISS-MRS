package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.NotifikacijaDTO;
import com.cuisinecruise.backend.service.NotifikacijaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotifikacijaController {

    @Autowired
    private NotifikacijaService notifikacijaService;

    @GetMapping("/received")
    public ResponseEntity<List<NotifikacijaDTO>> getPrimljene(Principal principal) {
        return ResponseEntity.ok(notifikacijaService.getPrimljene(principal.getName()));
    }

    @GetMapping("/sent")
    public ResponseEntity<List<NotifikacijaDTO>> getPoslate(Principal principal) {

        return ResponseEntity.ok(notifikacijaService.getPoslate(principal.getName()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getBrojNeprocitanih(Principal principal) {

        return ResponseEntity.ok(notifikacijaService.getBrojNeprocitanih(principal.getName()));
    }

    @PatchMapping("/{id}/read")
    public ResponseEntity<NotifikacijaDTO> promeniStatusCitanja(@PathVariable Long id, @RequestParam(name = "read", defaultValue = "true") boolean procitana, Principal principal) {

        return ResponseEntity.ok(notifikacijaService.promeniStatusCitanja(id, principal.getName(), procitana));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatusException(
            ResponseStatusException ex) {

        String message = ex.getReason() != null
                ? ex.getReason()
                : "greska";

        return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", message));
    }
}