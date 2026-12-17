package com.cuisinecruise.backend.controller;

import com.cuisinecruise.backend.dto.KomentarReceptaDTO;
import com.cuisinecruise.backend.service.KomentarReceptaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/recipes/{receptId}/comments")
public class KomentarReceptaController {
    private final KomentarReceptaService service;

    public KomentarReceptaController(KomentarReceptaService service) {
        this.service = service;
    }

    @GetMapping
    public List<KomentarReceptaDTO> listaj(@PathVariable Long receptId,
                                          @RequestParam(name = "sort", defaultValue = "newest") String sort) {
        return service.listaj(receptId, sort);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> dodaj(@PathVariable Long receptId,
                                     @RequestParam("text") String text,
                                     @RequestParam(value = "parentId", required = false) Long parentId,
                                     @RequestParam(value = "files", required = false) List<MultipartFile> files,
                                     Principal principal) {
        service.dodaj(receptId, text, parentId, files, principal);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping(value = "/{komentarId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void izmeni(@PathVariable Long receptId, @PathVariable Long komentarId,
                       @RequestParam("text") String text,
                       @RequestParam(value = "files", required = false) List<MultipartFile> files,
                       Principal principal) {
        service.izmeni(receptId, komentarId, text, files, principal);
    }

    @DeleteMapping("/{komentarId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@PathVariable Long receptId, @PathVariable Long komentarId,
                       Principal principal) {
        service.obrisi(receptId, komentarId, principal);
    }

    @DeleteMapping("/{komentarId}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ukloniFotografiju(@PathVariable Long receptId, @PathVariable Long komentarId,
                                  @PathVariable Long photoId, Principal principal) {
        service.ukloniFotografiju(receptId, komentarId, photoId, principal);
    }
}
