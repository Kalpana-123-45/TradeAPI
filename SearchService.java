package com.tradeapi.service;

import com.tradeapi.model.SearchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchService {

    private final RestTemplate restTemplate;

    private static final String DDG_URL = "https://html.duckduckgo.com/html/";
    private static final Pattern TITLE_PATTERN =
            Pattern.compile("class=\"result__a\"[^>]*href=\"([^\"]+)\"[^>]*>(.*?)</a>",
                    Pattern.DOTALL);
    private static final Pattern SNIPPET_PATTERN =
            Pattern.compile("class=\"result__snippet\"[^>]*>(.*?)</a>",
                    Pattern.DOTALL);

    public List<SearchResult> searchMarketData(String sector) {
        String query = String.format("India %s sector trade opportunities market analysis 2024 2025", sector);

        try {
            String url = UriComponentsBuilder.fromHttpUrl(DDG_URL)
                    .queryParam("q", query)
                    .build()
                    .toUriString();

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.USER_AGENT,
                    "Mozilla/5.0 (compatible; TradeOpportunitiesBot/1.0)");

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<SearchResult> results = parseDdgHtml(response.getBody(), 8);
                log.info("DuckDuckGo returned {} results for sector '{}'", results.size(), sector);
                return results;
            }
        } catch (Exception e) {
            log.warn("DuckDuckGo search failed for '{}': {}", sector, e.getMessage());
        }

        return getFallbackSnippets(sector);
    }

    private List<SearchResult> parseDdgHtml(String html, int maxResults) {
        List<SearchResult> results = new ArrayList<>();
        List<String[]> titles = new ArrayList<>();
        List<String> snippets = new ArrayList<>();

        Matcher titleMatcher = TITLE_PATTERN.matcher(html);
        while (titleMatcher.find() && titles.size() < maxResults) {
            titles.add(new String[]{titleMatcher.group(1), stripTags(titleMatcher.group(2))});
        }

        Matcher snippetMatcher = SNIPPET_PATTERN.matcher(html);
        while (snippetMatcher.find()) {
            snippets.add(stripTags(snippetMatcher.group(1)));
        }

        for (int i = 0; i < Math.min(titles.size(), maxResults); i++) {
            String snippet = i < snippets.size() ? snippets.get(i) : "";
            results.add(new SearchResult(titles.get(i)[1].trim(), snippet.trim(), titles.get(i)[0]));
        }

        return results;
    }

    private String stripTags(String html) {
        return html.replaceAll("<[^>]+>", "").trim();
    }

    private List<SearchResult> getFallbackSnippets(String sector) {
        log.info("Using fallback snippets for sector '{}'", sector);
        String sectorTitle = capitalize(sector);
        return List.of(
                new SearchResult(
                        "India " + sectorTitle + " Sector Overview",
                        "The " + sector + " sector in India continues to show strong growth driven by "
                                + "government initiatives, increased FDI, and expanding domestic demand.",
                        "https://www.ibef.org"
                ),
                new SearchResult(
                        "Export Opportunities in India's " + sectorTitle + " Sector",
                        "India's " + sector + " exports have grown steadily. Key destinations include "
                                + "USA, EU, and emerging markets in Southeast Asia and Africa.",
                        "https://commerce.gov.in"
                ),
                new SearchResult(
                        "Make in India – Sectoral Focus",
                        "The Make in India initiative covers 25+ sectors with PLI schemes, "
                                + "tax incentives, and simplified regulatory frameworks.",
                        "https://www.makeinindia.com"
                ),
                new SearchResult(
                        "EXIM Bank India – Trade Finance",
                        "EXIM Bank provides export credit, guarantees, and advisory services "
                                + "to support Indian businesses expanding into global markets.",
                        "https://www.eximbankindia.in"
                )
        );
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
