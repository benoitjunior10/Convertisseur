/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.convertion.Convertisseur.controller;

/**
 *
 * @author AQUARIAN
 */
import com.convertion.Convertisseur.model.Conversion;
import com.convertion.Convertisseur.service.AsposeService;
import com.convertion.Convertisseur.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.UUID;

@Controller
public class ConversionController {

    @Autowired private AsposeService asposeService;
    @Autowired private StorageService storageService;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/convert")
    public String processConversion(@RequestParam("file") MultipartFile file,
                                    @RequestParam("mode") String mode,
                                    Model model) {
        if (file.isEmpty()) return "redirect:/?error=empty";

        try {
            // Sauvegarde temporaire
            File tempDir = new File(System.getProperty("java.io.tmpdir"), "doc-converter");
            if (!tempDir.exists()) tempDir.mkdirs();
            
            String safeName = file.getOriginalFilename().replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
            File inputFile = new File(tempDir, UUID.randomUUID().toString().substring(0,5) + "-" + safeName);
            file.transferTo(inputFile);

            // Appel Service
            Conversion result = asposeService.convert(inputFile, mode);

            // Stockage & Token
            String token = UUID.randomUUID().toString();
            storageService.save(token, result);

            // Envoi des données à la vue (Model)
            model.addAttribute("fileName", result.getOutputFile().getName());
            model.addAttribute("token", token);
            model.addAttribute("downloadLink", "/download/" + token);
            model.addAttribute("previewLink", "/preview/" + token);
            // Pour le JS de partage (simulation url locale)
            model.addAttribute("shareLink", "http://localhost:8080/download/" + token); 
            model.addAttribute("shareText", "Voici votre fichier converti : " + result.getOutputFile().getName());
            model.addAttribute("previewAvailable", result.hasPreview());

            return "result"; // Renvoie templates/result.html

        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/?error=" + e.getMessage();
        }
    }

    // --- Téléchargement ---
    @GetMapping("/download/{token}")
    public ResponseEntity<InputStreamResource> download(@PathVariable String token) throws IOException {
        Conversion res = storageService.get(token);
        if (res == null || !res.getOutputFile().exists()) return ResponseEntity.notFound().build();
        return serveFile(res.getOutputFile(), true);
    }

    // --- Aperçu ---
    @GetMapping("/preview/{token}")
    public ResponseEntity<InputStreamResource> preview(@PathVariable String token) throws IOException {
        Conversion res = storageService.get(token);
        if (res == null || !res.hasPreview()) return ResponseEntity.notFound().build();
        return serveFile(res.getPreviewPdf(), false);
    }

    // Helper technique pour la réponse HTTP fichier
    private ResponseEntity<InputStreamResource> serveFile(File file, boolean attachment) throws IOException {
        InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
        String mime = asposeService.guessMimeType(file);
        String disposition = (attachment ? "attachment" : "inline") + "; filename=\"" + file.getName() + "\"";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .contentType(MediaType.parseMediaType(mime))
                .contentLength(file.length())
                .body(resource);
    }
}
