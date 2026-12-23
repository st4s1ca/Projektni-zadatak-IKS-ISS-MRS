package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.NamirnicaDTO;
import com.cuisinecruise.backend.service.NamirnicaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingredients")
public class NamirnicaController {

    private final NamirnicaService namirnicaService;

    public NamirnicaController(NamirnicaService namirnicaService) {
        this.namirnicaService = namirnicaService;
    }

    @GetMapping
    public List<NamirnicaDTO> pretrazi(@RequestParam(defaultValue = "") String query) {
        return namirnicaService.pretrazi(query.trim());
    }
}
