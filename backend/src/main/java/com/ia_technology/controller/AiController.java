package com.ia_technology.controller;

import com.ia_technology.model.Publication;
import com.ia_technology.service.AiService;
import com.ia_technology.service.PublicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;
import com.ia_technology.model.Publication;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private PublicationService publicationService;

    @PostMapping("/summarize/{id}")
    public Map<String, String> summarize(@PathVariable Integer id) {
        return publicationService.getById(id).map(pub -> {
            String summary = aiService.summarize(pub.getAbstract_());
            return Map.of("summary", summary);
        }).orElse(Map.of("summary", "Publication not found"));
    }

    @GetMapping("/search")
    public List<Publication> semanticSearch(@RequestParam String query) {
        List<Publication> all = publicationService.getAll();
        
        // Build numbered list of titles for Groq
        List<String> numberedTitles = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            numberedTitles.add((i + 1) + ". " + all.get(i).getTitle());
        }

        String result = aiService.semanticSearch(query, numberedTitles);

        // Parse returned indices
        try {
            List<Integer> indices = Arrays.stream(result.split(","))
                .map(String::trim)
                .filter(s -> s.matches("\\d+"))
                .map(Integer::parseInt)
                .filter(i -> i >= 1 && i <= all.size())
                .map(i -> i - 1)
                .collect(Collectors.toList());

            return indices.stream().map(all::get).collect(Collectors.toList());
        } catch (Exception e) {
            return all; // fallback: return all
        }
    }
    // Ajoute ces classes internes pour le request/response
static class ChatRequest {
    public String message;
    public List<String> history;
}

static class ChatResponse {
    public String reply;
    public List<String> sources;
    public ChatResponse(String reply, List<String> sources) {
        this.reply = reply;
        this.sources = sources;
    }
}

@PostMapping("/chat")
public ChatResponse chat(@RequestBody ChatRequest request) {
    List<Publication> all = publicationService.getAll();

    String query = request.message.toLowerCase();

    // French -> English keyword mapping
    Map<String, String> translations = new HashMap<>();
    translations.put("transformeur", "transformer");
    translations.put("transformeurs", "transformer");
    translations.put("apprentissage", "learning");
    translations.put("profond", "deep");
    translations.put("réseau", "network");
    translations.put("réseaux", "network");
    translations.put("neurone", "neural");
    translations.put("neurones", "neural");
    translations.put("traduction", "translation");
    translations.put("image", "image");
    translations.put("détection", "detection");
    translations.put("génératif", "generative");
    translations.put("sécurité", "security");
    translations.put("données", "data");
    translations.put("langage", "language");
    translations.put("vision", "vision");
    translations.put("protéine", "protein");
    translations.put("renforcement", "reinforcement");
    translations.put("jeu", "game");
    translations.put("attention", "attention");
    translations.put("classification", "classification");
    translations.put("optimisation", "optimization");

    // Translate query
    String translatedQuery = query;
    for (Map.Entry<String, String> entry : translations.entrySet()) {
        translatedQuery = translatedQuery.replace(entry.getKey(), entry.getValue());
    }

    final String finalQuery = translatedQuery;
    String[] keywords = finalQuery.split("\\s+");

    // Score each publication by relevance
    List<Publication> relevant = all.stream()
    .sorted((a, b) -> {
        int scoreA = 0, scoreB = 0;
        for (String keyword : keywords) {
            if (keyword.length() > 3) {
                // Title match counts 3x more than abstract
                String titleA = a.getTitle().toLowerCase();
                String titleB = b.getTitle().toLowerCase();
                String textA = (a.getAbstract_() != null ? a.getAbstract_() : "" +
                               (a.getContent() != null ? a.getContent() : "")).toLowerCase();
                String textB = (b.getAbstract_() != null ? b.getAbstract_() : "" +
                               (b.getContent() != null ? b.getContent() : "")).toLowerCase();

                // Count title matches (weight x3)
                int idxA = 0;
                while ((idxA = titleA.indexOf(keyword, idxA)) != -1) { scoreA += 3; idxA++; }
                int idxB = 0;
                while ((idxB = titleB.indexOf(keyword, idxB)) != -1) { scoreB += 3; idxB++; }

                // Count content matches (weight x1)
                idxA = 0;
                while ((idxA = textA.indexOf(keyword, idxA)) != -1) { scoreA++; idxA++; }
                idxB = 0;
                while ((idxB = textB.indexOf(keyword, idxB)) != -1) { scoreB++; idxB++; }
            }
        }
        return Integer.compare(scoreB, scoreA);
    })
    .filter(pub -> {
        String titleText = pub.getTitle().toLowerCase();
        String text = (pub.getAbstract_() != null ? pub.getAbstract_() : "" +
                      (pub.getContent() != null ? pub.getContent() : "")).toLowerCase();
        for (String keyword : keywords) {
            if (keyword.length() > 3 && 
                (titleText.contains(keyword) || text.contains(keyword))) return true;
        }
        return false;
    })
    .limit(3)
    .collect(Collectors.toList());

    // If still empty, send all publications as context
    if (relevant.isEmpty()) {
        relevant = all.stream().limit(3).collect(Collectors.toList());
    }

    String reply = aiService.chat(request.message, relevant);

    List<String> sources = relevant.stream()
        .map(Publication::getTitle)
        .collect(Collectors.toList());

    return new ChatResponse(reply, sources);
}
}