package com.ia_technology.controller;

import com.ia_technology.model.Researcher;
import com.ia_technology.service.ResearcherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/researchers")
public class ResearcherController {

    @Autowired
    private ResearcherService researcherService;

    // GET /api/researchers
    @GetMapping
    public List<Researcher> getAll() {
        return researcherService.getAll();
    }

    // GET /api/researchers/1
    @GetMapping("/{id}")
    public ResponseEntity<Researcher> getById(@PathVariable Integer id) {
        return researcherService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/researchers/search?name=ali
    @GetMapping("/search")
    public List<Researcher> searchByName(@RequestParam String name) {
        return researcherService.searchByName(name);
    }

    // GET /api/researchers/domain/1
    @GetMapping("/domain/{domainId}")
    public List<Researcher> getByDomain(@PathVariable Integer domainId) {
        return researcherService.getByDomain(domainId);
    }

    // POST /api/researchers
    @PostMapping
    public Researcher create(@RequestBody Researcher researcher) {
        return researcherService.create(researcher);
    }

    // PUT /api/researchers/1
    @PutMapping("/{id}")
    public Researcher update(@PathVariable Integer id, @RequestBody Researcher researcher) {
        return researcherService.update(id, researcher);
    }

    // DELETE /api/researchers/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        researcherService.delete(id);
        return ResponseEntity.noContent().build();
    }
}