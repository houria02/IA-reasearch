package com.ia_technology.repository;

import com.ia_technology.model.Researcher;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResearcherRepository extends JpaRepository<Researcher, Integer> {
    List<Researcher> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(String firstName, String lastName);
    List<Researcher> findByDomainId(Integer domainId);
}