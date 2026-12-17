package com.cuisinecruise.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class KomentarFotoStorage {
    private static final long MAX_BYTES = 3L * 1024 * 1024;

    @Value("${app.upload.comments-dir:uploads/comments}")
    private String folder;

    @Value("${app.public-base-url:http://localhost:8080}")
    private String publicBaseUrl;

    public String sacuvaj(MultipartFile fajl) {
        String ext = proveri(fajl);
        try {
            Path dir = Path.of(folder).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String filename = UUID.randomUUID() + ext;
            Path destination = dir.resolve(filename);
            try (InputStream input = fajl.getInputStream()) {
                Files.copy(input, destination);
            }
            String base = publicBaseUrl.replaceAll("/+$", "");
            return base + "/uploads/comments/" + filename;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Nije moguce sacuvati fotografiju.", e);
        }
    }

    public void ukloniPosleUspesnogUpisa(String url) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { ukloni(url); }
            });
        } else {
            ukloni(url);
        }
    }

    // Poziva se samo za URL-ove koje server generise u svom folderu.
    public void ukloni(String url) {
        String base = publicBaseUrl.replaceAll("/+$", "") + "/uploads/comments/";
        if (url == null || !url.startsWith(base)) return;
        String filename = url.substring(base.length());
        if (!filename.matches("[0-9a-f-]{36}\\.(jpg|png)")) return;
        Path dir = Path.of(folder).toAbsolutePath().normalize();
        try {
            Files.deleteIfExists(dir.resolve(filename));
        } catch (IOException e) {
            // Ne blokiramo transakciju ako ciscenje diska nije uspelo.
            System.err.println("Nije moguce ukloniti sliku komentara: " + filename);
        }
    }

    public void proveriListu(java.util.List<MultipartFile> files, long postojecih) {
        if (files == null) return;
        if (files.size() + postojecih > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Dozvoljeno je najvise pet fotografija po komentaru.");
        }
        for (MultipartFile file : files) proveri(file);
    }

    private String proveri(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Fotografija mora imati najvise 3 MB.");
        }
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(8);
            boolean png = header.length == 8 && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47
                    && header[4] == 0x0D && header[5] == 0x0A
                    && header[6] == 0x1A && header[7] == 0x0A;
            boolean jpg = header.length >= 3 && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
            if (png && "image/png".equals(file.getContentType())) return ".png";
            if (jpg && "image/jpeg".equals(file.getContentType())) return ".jpg";
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Neispravna fotografija.", e);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Dozvoljene su JPG i PNG fotografije.");
    }
}
