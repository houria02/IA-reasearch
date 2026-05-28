package com.ia_technology.controller;

import com.ia_technology.model.Domain;
import com.ia_technology.service.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
public class DomainController {

    @Autowired
    private DomainService domainService;

    @GetMapping
    public List<Domain> getAll() {
        return domainService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Domain> getById(@PathVariable Integer id) {
        return domainService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Domain create(@RequestBody Domain domain) {
        return domainService.create(domain);
    }

    @PutMapping("/{id}")
    public Domain update(@PathVariable Integer id, @RequestBody Domain domain) {
        return domainService.update(id, domain);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        domainService.delete(id);
        return ResponseEntity.noContent().build();
    }
}