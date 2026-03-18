package com.tradeapi.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AnalysisResponse {

    private String sector;

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("generated_at")
    private Instant generatedAt;

    @JsonProperty("report_markdown")
    private String reportMarkdown;

    private boolean cached;
}
