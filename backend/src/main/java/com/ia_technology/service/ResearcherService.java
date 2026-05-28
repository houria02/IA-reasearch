package com.ia_technology.service;

import com.ia_technology.model.Researcher;
import com.ia_technology.repository.ResearcherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ResearcherService {

    @Autowired
    private ResearcherRepository researcherRepository;

    public List<Researcher> getAll() {
        return researcherRepository.findAll();
    }

    public Optional<Researcher> getById(Integer id) {
        return researcherRepository.findById(id);
    }

    public List<Researcher> searchByName(String name) {
        return researcherRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
    }

    public List<Researcher> getByDomain(Integer domainId) {
        return researcherRepository.findByDomainId(domainId);
    }

    public Researcher create(Researcher researcher) {
        return researcherRepository.save(researcher);
    }

    public Researcher update(Integer id, Researcher updated) {
        Researcher existing = researcherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Researcher not found"));
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setBio(updated.getBio());
        existing.setDomain(updated.getDomain());
        return researcherRepository.save(existing);
    }

    public void delete(Integer id) {
        researcherRepository.deleteById(id);
    }
}