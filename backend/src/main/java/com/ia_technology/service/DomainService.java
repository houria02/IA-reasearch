package com.ia_technology.service;

import com.ia_technology.model.Domain;
import com.ia_technology.repository.DomainRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DomainService {

    @Autowired
    private DomainRepository domainRepository;

    public List<Domain> getAll() {
        return domainRepository.findAll();
    }

    public Optional<Domain> getById(Integer id) {
        return domainRepository.findById(id);
    }

    public Domain create(Domain domain) {
        return domainRepository.save(domain);
    }

    public Domain update(Integer id, Domain updated) {
        Domain existing = domainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Domain not found"));
        existing.setName(updated.getName());
        return domainRepository.save(existing);
    }

    public void delete(Integer id) {
        domainRepository.deleteById(id);
    }
}