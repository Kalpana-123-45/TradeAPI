package com.tradeapi.controller;

import com.tradeapi.model.AnalysisResponse;
import com.tradeapi.model.SearchResult;
import com.tradeapi.service.AiAnalysisService;
import com.tradeapi.service.SearchService;
import com.tradeapi.util.InMemoryCache;
import com.tradeapi.util.SessionStore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Slf4j
@Validated
@RestController
@RequestMapping("/analyze")
@RequiredArgsConstructor
@Tag(name = "Analysis", description = "Market sector trade opportunity analysis")
public class AnalyzeController {

    private final SearchService searchService;
    private final AiAnalysisService aiAnalysisService;
    private final InMemoryCache cache;
    private final SessionStore sessionStore;

    @GetMapping("/{sector}")
    @Operation(
        summary = "Analyse a market sector",
        description = """
            Accepts a sector name (e.g. `pharmaceuticals`, `technology`, `agriculture`)
            and returns a comprehensive AI-generated trade-opportunity report for India.

            **Authentication**: First call `POST /auth/token` to get a bearer token.

            **Caching**: Identical requests within 1 hour are served from cache.

            **Rate limiting**: 10 requests / 60 s per IP.
            """,
        security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<?> analyzeSector(
            @PathVariable
            @Parameter(description = "Sector name (letters, spaces, hyphens; 2–50 chars)")
            @Pattern(regexp = "^[a-zA-Z][a-zA-Z\\s\\-]{1,49}$",
                     message = "Sector name must be 2–50 characters and contain only letters, spaces, or hyphens.")
            @Size(min = 2, max = 50)
            String sector,

            @RequestHeader(value = "X-Session-ID", required = false)
            String sessionId,

            @RequestParam(defaultValue = "json")
            @Parameter(description = "Response format: json | markdown")
            String format
    ) {
        String normalizedSector = sector.strip().toLowerCase();

        // Session tracking
        SessionStore.Session session = sessionStore.getOrCreate(sessionId);
        session.recordRequest(normalizedSector);

        // Cache check
        String cacheKey = "analysis:" + normalizedSector;
        var cached = cache.get(cacheKey);
        if (cached.isPresent() && cached.get() instanceof AnalysisResponse cachedResponse) {
            AnalysisResponse response = AnalysisResponse.builder()
                    .sector(cachedResponse.getSector())
                    .sessionId(session.getSessionId())
                    .generatedAt(cachedResponse.getGeneratedAt())
                    .reportMarkdown(cachedResponse.getReportMarkdown())
                    .cached(true)
                    .build();

            if ("markdown".equalsIgnoreCase(format)) {
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType("text/markdown"))
                        .body(response.getReportMarkdown());
            }
            return ResponseEntity.ok(response);
        }

        // 1. Search for current market data
        log.info("Fetching market data for sector '{}'", normalizedSector);
        List<SearchResult> searchResults = searchService.searchMarketData(normalizedSector);

        // 2. AI analysis via Gemini
        log.info("Running AI analysis for sector '{}'", normalizedSector);
        String reportMarkdown = aiAnalysisService.analyzeWithGemini(normalizedSector, searchResults);

        // 3. Build and cache response
        AnalysisResponse result = AnalysisResponse.builder()
                .sector(normalizedSector)
                .sessionId(session.getSessionId())
                .generatedAt(Instant.now())
                .reportMarkdown(reportMarkdown)
                .cached(false)
                .build();

        cache.put(cacheKey, result);

        if ("markdown".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/markdown"))
                    .body(reportMarkdown);
        }

        return ResponseEntity.ok(result);
    }
}
