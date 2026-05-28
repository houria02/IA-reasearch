package com.ia_technology.controller;

import com.ia_technology.model.Publication;
import com.ia_technology.service.PublicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/publications")
public class PublicationController {

    @Autowired
    private PublicationService publicationService;

    // GET /api/publications
    @GetMapping
    public List<Publication> getAll() {
        return publicationService.getAll();
    }

    // GET /api/publications/1
    @GetMapping("/{id}")
    public ResponseEntity<Publication> getById(@PathVariable Integer id) {
        return publicationService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/publications/search?keyword=nlp
    @GetMapping("/search")
    public List<Publication> search(@RequestParam String keyword) {
        return publicationService.searchByKeyword(keyword);
    }

    // GET /api/publications/domain/1
    @GetMapping("/domain/{domainId}")
    public List<Publication> getByDomain(@PathVariable Integer domainId) {
        return publicationService.getByDomain(domainId);
    }

    // GET /api/publications/researcher/1
    @GetMapping("/researcher/{researcherId}")
    public List<Publication> getByResearcher(@PathVariable Integer researcherId) {
        return publicationService.getByResearcher(researcherId);
    }

    // POST /api/publications
    @PostMapping
    public Publication create(@RequestBody Publication publication) {
        return publicationService.create(publication);
    }

    // PUT /api/publications/1
    @PutMapping("/{id}")
    public Publication update(@PathVariable Integer id, @RequestBody Publication publication) {
        return publicationService.update(id, publication);
    }

    // DELETE /api/publications/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        publicationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/publications/1/researchers/2
    @PostMapping("/{publicationId}/researchers/{researcherId}")
    public Publication addResearcher(@PathVariable Integer publicationId,
                                     @PathVariable Integer researcherId) {
        return publicationService.addResearcher(publicationId, researcherId);
    }

    // POST /api/publications/upload
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String filename = publicationService.uploadFile(file);
            return ResponseEntity.ok(filename);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Upload failed: " + e.getMessage());
        }
    }
    // POST /api/publications/1/upload
@PostMapping("/{id}/upload")
public ResponseEntity<String> uploadFileForPublication(
        @PathVariable Integer id,
        @RequestParam("file") MultipartFile file) {
    try {
        // 1. Save file
        String filename = publicationService.uploadFile(file);

        // 2. Extract PDF text
        String content = publicationService.extractTextFromPdf(filename);
        System.out.println("PDF extracted for publication " + id + 
                          ": " + (content != null ? content.length() + " chars" : "failed"));

        // 3. Update publication
        publicationService.getById(id).ifPresent(pub -> {
            pub.setFilePath(filename);
            if (content != null) pub.setContent(content);
            publicationService.update(id, pub);
        });

        return ResponseEntity.ok(filename);
    } catch (IOException e) {
        return ResponseEntity.internalServerError()
               .body("Upload failed: " + e.getMessage());
    }
}
// POST /api/publications/extract-all
@PostMapping("/extract-all")
public ResponseEntity<Map<String, Object>> extractAllContent() {
    List<Publication> all = publicationService.getAll();
    int success = 0, failed = 0;

    for (Publication pub : all) {
        if (pub.getFilePath() != null && 
            (pub.getContent() == null || pub.getContent().isEmpty())) {
            
            String content = null;
            
            // If it's a URL
            if (pub.getFilePath().startsWith("http")) {
                content = publicationService.extractTextFromUrl(pub.getFilePath());
            } else {
                // If it's a local file
                content = publicationService.extractTextFromPdf(pub.getFilePath());
            }

            if (content != null) {
                pub.setContent(content);
                publicationService.update(pub.getId(), pub);
                System.out.println("✓ Extracted: " + pub.getTitle());
                success++;
            } else {
                System.out.println("✗ Failed: " + pub.getTitle());
                failed++;
            }
        }
    }

    Map<String, Object> result = new HashMap<>();
    result.put("success", success);
    result.put("failed", failed);
    result.put("total", all.size());
    return ResponseEntity.ok(result);
}
}