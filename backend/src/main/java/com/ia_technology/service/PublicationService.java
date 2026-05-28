package com.ia_technology.service;

import com.ia_technology.model.Publication;
import com.ia_technology.model.Researcher;
import com.ia_technology.repository.PublicationRepository;
import com.ia_technology.repository.ResearcherRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PublicationService {

    @Autowired
    private PublicationRepository publicationRepository;

    @Autowired
    private ResearcherRepository researcherRepository;

    @Value("${upload.dir}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public List<Publication> getAll() {
        return publicationRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public Optional<Publication> getById(Integer id) {
        return publicationRepository.findByIdWithDetails(id);
    }

    @Transactional(readOnly = true)
    public List<Publication> searchByKeyword(String keyword) {
        return publicationRepository.searchByKeyword(keyword);
    }

    @Transactional(readOnly = true)
    public List<Publication> getByDomain(Integer domainId) {
        return publicationRepository.findByDomainId(domainId);
    }

    @Transactional(readOnly = true)
    public List<Publication> getByResearcher(Integer researcherId) {
        return publicationRepository.findByResearchers_Id(researcherId);
    }

    public Publication create(Publication publication) {
        return publicationRepository.save(publication);
    }

    public Publication update(Integer id, Publication updated) {
        Publication existing = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication not found"));
        existing.setTitle(updated.getTitle());
        existing.setAbstract_(updated.getAbstract_());
        existing.setPublicationDate(updated.getPublicationDate());
        existing.setDoi(updated.getDoi());
        existing.setDomain(updated.getDomain());
        if (updated.getFilePath() != null) existing.setFilePath(updated.getFilePath());
        if (updated.getContent() != null) existing.setContent(updated.getContent());
        if (updated.getResearchers() != null) existing.setResearchers(updated.getResearchers());
        return publicationRepository.save(existing);
    }

    public void delete(Integer id) {
        publicationRepository.deleteById(id);
    }

    public Publication addResearcher(Integer publicationId, Integer researcherId) {
        Publication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new RuntimeException("Publication not found"));
        Researcher researcher = researcherRepository.findById(researcherId)
                .orElseThrow(() -> new RuntimeException("Researcher not found"));
        publication.getResearchers().add(researcher);
        return publicationRepository.save(publication);
    }

    public String uploadFile(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }

public String extractTextFromPdf(String filename) {
    try {
        Path filePath = Paths.get(uploadDir).resolve(filename);
        PDDocument document = PDDocument.load(filePath.toFile());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text.length() > 8000 ? text.substring(0, 8000) + "..." : text;
    } catch (Exception e) {
        System.err.println("PDF extraction failed: " + e.getMessage());
        return null;
    }
}

public String extractTextFromUrl(String url) {
    try {
        System.out.println("Downloading PDF from: " + url);
        String finalUrl = url;
        if (url.contains("arxiv.org/abs/")) {
            finalUrl = url.replace("arxiv.org/abs/", "arxiv.org/pdf/") + ".pdf";
        }

        java.net.URL pdfUrl = new java.net.URL(finalUrl);
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection) pdfUrl.openConnection();
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        connection.setInstanceFollowRedirects(true);

        byte[] pdfBytes = connection.getInputStream().readAllBytes();
        PDDocument document = PDDocument.load(pdfBytes);
        int totalPages = document.getNumberOfPages();
        System.out.println("Total pages: " + totalPages);

        PDFTextStripper stripper = new PDFTextStripper();

        // Extract introduction (pages 1-3)
        stripper.setStartPage(1);
        stripper.setEndPage(Math.min(3, totalPages));
        String intro = stripper.getText(document);

        // Extract middle section (pages 4-6)
        String middle = "";
        if (totalPages > 5) {
            stripper.setStartPage(4);
            stripper.setEndPage(Math.min(6, totalPages));
            middle = stripper.getText(document);
        }

        // Extract conclusion (last 2 pages)
        String conclusion = "";
        if (totalPages > 3) {
            stripper.setStartPage(Math.max(1, totalPages - 2));
            stripper.setEndPage(totalPages);
            conclusion = stripper.getText(document);
        }

        document.close();

        String combined = "=== INTRODUCTION ===\n" + intro +
                         (middle.isEmpty() ? "" : "\n=== METHODOLOGY ===\n" + middle) +
                         (conclusion.isEmpty() ? "" : "\n=== CONCLUSION ===\n" + conclusion);

        System.out.println("Extracted " + combined.length() + " chars from " + finalUrl);
        return combined.length() > 15000 ? combined.substring(0, 15000) + "..." : combined;

    } catch (Exception e) {
        System.err.println("URL extraction failed for " + url + ": " + e.getMessage());
        return null;
    }
}
}