package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.AdministratorskaPrijavaDTO;
import com.cuisinecruise.backend.dto.OdbijanjePrijaveDTO;
import com.cuisinecruise.backend.service.ModeracijaPrijaveService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

// /api/admin/** je u SecurityConfig dozvoljen ISKLJUCIVO ulozi ADMIN.
@RestController
@RequestMapping("/api/admin/reports")
public class AdministratorskePrijaveController {
    private final ModeracijaPrijaveService service;
    public AdministratorskePrijaveController(ModeracijaPrijaveService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdministratorskaPrijavaDTO> sve() { return service.sve(); }

    @PatchMapping("/{id}/accept")
    public AdministratorskaPrijavaDTO prihvati(@PathVariable Long id) {
        return service.prihvati(id);
    }

    @PatchMapping("/{id}/reject")
    public AdministratorskaPrijavaDTO odbij(@PathVariable Long id,
                                              @RequestBody OdbijanjePrijaveDTO razlog) {
        return service.odbij(id, razlog);
    }

    @PostMapping("/{id}/remove-content")
    public AdministratorskaPrijavaDTO ukloni(@PathVariable Long id) {
        return service.ukloni(id);
    }
}
