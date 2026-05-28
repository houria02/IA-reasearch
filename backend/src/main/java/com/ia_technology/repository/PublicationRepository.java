package com.ia_technology.repository;

import com.ia_technology.model.Publication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PublicationRepository extends JpaRepository<Publication, Integer> {

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN FETCH p.domain LEFT JOIN FETCH p.researchers r LEFT JOIN FETCH r.domain")
    List<Publication> findAllWithDetails();

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN FETCH p.domain LEFT JOIN FETCH p.researchers r LEFT JOIN FETCH r.domain WHERE p.id = :id")
    Optional<Publication> findByIdWithDetails(@Param("id") Integer id);

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN FETCH p.domain LEFT JOIN FETCH p.researchers r LEFT JOIN FETCH r.domain WHERE p.domain.id = :domainId")
    List<Publication> findByDomainId(@Param("domainId") Integer domainId);

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN FETCH p.domain LEFT JOIN FETCH p.researchers r LEFT JOIN FETCH r.domain WHERE r.id = :researcherId")
    List<Publication> findByResearchers_Id(@Param("researcherId") Integer researcherId);

    @Query("SELECT DISTINCT p FROM Publication p LEFT JOIN FETCH p.domain LEFT JOIN FETCH p.researchers r LEFT JOIN FETCH r.domain WHERE " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.abstract_) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Publication> searchByKeyword(@Param("keyword") String keyword);
}