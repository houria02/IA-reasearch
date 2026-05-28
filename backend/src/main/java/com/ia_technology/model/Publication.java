package com.ia_technology.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "publication")
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(name = "abstract", columnDefinition = "TEXT")
    private String abstract_;

    @Column(name = "publication_date")
    private LocalDate publicationDate;

    @Column(unique = true)
    private String doi;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "domain_id")
    @JsonIgnoreProperties({"publications", "hibernateLazyInitializer"})
    private Domain domain;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "researcher_publication",
        joinColumns = @JoinColumn(name = "publication_id"),
        inverseJoinColumns = @JoinColumn(name = "researcher_id")
    )
    @JsonIgnoreProperties({"publications", "hibernateLazyInitializer", "domain"})
    private Set<Researcher> researchers = new HashSet<>();

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getAbstract_() { return abstract_; }
    public LocalDate getPublicationDate() { return publicationDate; }
    public String getDoi() { return doi; }
    public String getFilePath() { return filePath; }
    public Domain getDomain() { return domain; }
    public Set<Researcher> getResearchers() { return researchers; }

    public void setId(Integer id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAbstract_(String abstract_) { this.abstract_ = abstract_; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }
    public void setDoi(String doi) { this.doi = doi; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setDomain(Domain domain) { this.domain = domain; }
    public void setResearchers(Set<Researcher> researchers) { this.researchers = researchers; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}