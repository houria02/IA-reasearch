package com.ia_technology.controller;

import com.ia_technology.model.Announcement;
import com.ia_technology.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping
    public List<Announcement> getAll() {
        return announcementService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Announcement> getById(@PathVariable Integer id) {
        return announcementService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Announcement create(@RequestBody Announcement announcement) {
        return announcementService.create(announcement);
    }

    @PutMapping("/{id}")
    public Announcement update(@PathVariable Integer id, @RequestBody Announcement announcement) {
        return announcementService.update(id, announcement);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        announcementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}