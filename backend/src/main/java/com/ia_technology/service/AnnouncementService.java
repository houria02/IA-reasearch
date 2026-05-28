package com.ia_technology.service;

import com.ia_technology.model.Announcement;
import com.ia_technology.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementRepository announcementRepository;

    public List<Announcement> getAll() {
        return announcementRepository.findAll();
    }

    public Optional<Announcement> getById(Integer id) {
        return announcementRepository.findById(id);
    }

    public Announcement create(Announcement announcement) {
        return announcementRepository.save(announcement);
    }

    public Announcement update(Integer id, Announcement updated) {
        Announcement existing = announcementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));
        existing.setTitle(updated.getTitle());
        existing.setContent(updated.getContent());
        return announcementRepository.save(existing);
    }

    public void delete(Integer id) {
        announcementRepository.deleteById(id);
    }
}
