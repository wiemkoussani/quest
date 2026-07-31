package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.agentic.model.news.ArticleResultDTO;
import com.africinvest.erp.dto.monitoring.ArticleSignalDTO;
import com.africinvest.erp.dto.monitoring.MonitoringAnalysisDTO;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import dev.langchain4j.service.AiServices;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Slf4j
public class MonitoringAnalysisService {

    private static final int  BATCH_SIZE      = 10;
    private static final long RATE_LIMIT_MS   = 1_000;
    /** Mirrors MonitoringController.LOOKBACK_DAYS — used only to populate history metadata. */
    private static final int  LOOKBACK_DAYS   = 90;

    private final AtomicLong lastRequestTime = new AtomicLong(0);

    // LLM output occasionally embeds a literal newline/tab inside a JSON string value
    // instead of escaping it as \n/\t (seen in judge "issues" arrays) — tolerate that
    // rather than dropping the whole response and silently falling back to unjudged output.
    private final ObjectMapper objectMapper = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    private final MonitoringAiServices.SignalExtractor signalExtractor;
    private final MonitoringAiServices.AnalysisService analysisService;
    private final MonitoringAiServices.JudgeService    judgeService;
    private final MonitoringAiServices.JudgeService    judgeFallbackService;
    private final MonitoringReportHistoryService       historyService;
    private final NimModelFactory                      nimModelFactory;

    public MonitoringAnalysisService(NimModelFactory nimModelFactory, MonitoringReportHistoryService historyService) {
        this.nimModelFactory = nimModelFactory;
        this.historyService = historyService;
        this.signalExtractor = AiServices.builder(MonitoringAiServices.SignalExtractor.class)
                .chatModel(nimModelFactory.extractionModel())
                .build();
        this.analysisService = AiServices.builder(MonitoringAiServices.AnalysisService.class)
                .chatModel(nimModelFactory.analysisModel())
                .build();
        this.judgeService = AiServices.builder(MonitoringAiServices.JudgeService.class)
                .chatModel(nimModelFactory.judgeModel())
                .build();
        // Fallback judge model — uses the extraction/analysis model (mistral-small-2603)
        // when the primary judge model fails or times out.
        this.judgeFallbackService = AiServices.builder(MonitoringAiServices.JudgeService.class)
                .chatModel(nimModelFactory.judgeFallbackModel())
                .build();
    }

    // ── Public entry points ───────────────────────────────────────────────────

    /** HTTP-path entry point — no snapshot changes. Persisted to report history. */
    public MonitoringAnalysisReport analyze(String companyName,
                                            List<ArticleResultDTO> articles,
                                            String financialContext) {
        log.info("[Monitoring] analyze START — company={} articles={}", companyName, articles.size());
        return runPipeline(companyName, articles, financialContext, List.of(), true);
    }

    /**
     * Proactive-agent entry point — includes snapshot changes for the WHAT CHANGED block.
     * Not persisted to report history: the nightly sweep analyzes only the net-new articles
     * since the last run, not the full lookback window, so its report is a thinner, incremental
     * view rather than a full re-analysis — its alerts are still persisted/notified separately
     * via MonitoringNotificationService, just not archived as a standalone history entry.
     */
    public MonitoringAnalysisReport analyze(String companyName,
                                            List<ArticleResultDTO> articles,
                                            String financialContext,
                                            List<SnapshotChange> snapshotChanges) {
        log.info("[Monitoring] analyze START — company={} articles={} snapshotChanges={}",
                companyName, articles.size(), snapshotChanges.size());
        return runPipeline(companyName, articles, financialContext,
                snapshotChanges != null ? snapshotChanges : List.of(), false);
    }

    public MonitoringAnalysisReport getLastReport(String companyName) {
        return historyService.latestReportFor(companyName);
    }

    // ── Pipeline ──────────────────────────────────────────────────────────────

    private MonitoringAnalysisReport runPipeline(String companyName,
                                                  List<ArticleResultDTO> articles,
                                                  String financialContext,
                                                  List<SnapshotChange> snapshotChanges,
                                                  boolean persistHistory) {
        List<String> warnings = new ArrayList<>();
        if (!snapshotChanges.isEmpty()) {
            warnings.add("Triggered by snapshot changes: " + snapshotChanges.size() + " field(s) added/changed");
        }

        if (articles.isEmpty()) {
            boolean hasPortfolioData = financialContext != null && !financialContext.isBlank()
                    && !financialContext.contains("(no financial monitoring data recorded)");
            if (!hasPortfolioData) {
                return new MonitoringAnalysisReport(null, 0, 0, List.of(), List.of(), false, warnings);
            }
            warnings.add("No news articles available — analysis based on portfolio data only");
            log.info("[Monitoring] Portfolio-only mode — company={}", companyName);
        }

        MonitoringPipelineContext context = new MonitoringPipelineContext(
                companyName, articles, financialContext, snapshotChanges);
        context.warnings.addAll(warnings);

        log.info("[Monitoring] Pipeline agent START — company={} articles={}", companyName, articles.size());
        runOrchestratedPipeline(context);
        log.info("[Monitoring] Pipeline agent DONE — company={}", companyName);

        List<ArticleSignal> signals = context.signals != null ? context.signals : List.of();
        warnings = context.warnings;

        if (!articles.isEmpty() && signals.isEmpty()) {
            warnings.add("All article batches failed to extract — no signals produced");
            // Fall through instead of returning here: the orchestrator may still have produced
            // a real degraded-mode analysis from financial context alone (see the agent's
            // 0-signals retry-then-proceed rule in MONITORING_PIPELINE_AGENT_PROMPT) — discarding
            // context.finalAnalysis in that case would throw away real, judged output.
        }

        if (context.finalAnalysis == null) {
            log.warn("[Monitoring] Pipeline agent produced no analysis — returning signals-only report");
            warnings.add("Analysis could not be generated — using signals-only report");
            int stress = (int) signals.stream().filter(s -> "risk".equals(s.peRelevance())).count();
            List<Alert> snapshotAlerts = new ArrayList<>();
            addSnapshotAlerts(snapshotAlerts, financialContext);
            return new MonitoringAnalysisReport(null, signals.size(), stress,
                    signals.stream().map(this::toDTO).toList(), snapshotAlerts, true, warnings);
        }

        AnalysisWithAlerts result = context.finalAnalysis;
        boolean extractionDegraded = context.extractionDegraded;

        logSwotAlertGaps(result, companyName);
        logRecommendationAlertMismatches(result.alerts(), companyName);

        int stressFromSignals = (int) signals.stream().filter(s -> "risk".equals(s.peRelevance())).count();
        long stressFromAlerts = result.alerts().stream()
                .filter(a -> "risk".equals(a.type()) && "high".equals(a.severity())).count();
        int reconciledStress = (int) Math.max(stressFromSignals, stressFromAlerts);

        List<Alert> finalAlerts = anchorTemporalReferences(result.alerts());

        // Partial = the pipeline itself degraded (dropped batches, failed stages) —
        // informational notes (snapshot trigger, portfolio-only mode) don't count.
        boolean isPartial = extractionDegraded;
        MonitoringAnalysisReport report = new MonitoringAnalysisReport(
                result.analysis(), signals.size(), reconciledStress,
                signals.stream().map(this::toDTO).toList(), finalAlerts, isPartial, warnings);

        if (persistHistory) {
            historyService.record(companyName, null, report, articles, financialContext, LOOKBACK_DAYS);
        }
        return report;
    }

    /**
     * Drives extractSignals → analyzeCompany → judgeAnalysis via a ReAct agent instead of a
     * fixed Java sequence. Results land in {@code context}; the orchestrator's own text output
     * is discarded since it only ever decides which tool to call next. Any failure here falls
     * back to whatever the tools already wrote into {@code context} — runPipeline()'s existing
     * null/empty checks handle a partially-completed context the same way they always have.
     */
    private void runOrchestratedPipeline(MonitoringPipelineContext context) {
        MonitoringPipelineTools tools = new MonitoringPipelineTools(this, context);
        try {
            MonitoringAiServices.PipelineOrchestrator orchestrator = AiServices
                    .builder(MonitoringAiServices.PipelineOrchestrator.class)
                    .chatModel(nimModelFactory.analysisModel())
                    .tools(tools)
                    .maxSequentialToolsInvocations(8)
                    .build();
            orchestrator.run("Run the monitoring analysis pipeline for " + context.companyName + ".");
        } catch (Exception e) {
            if (isExpectedModelOutage(e)) {
                log.warn("[Monitoring] Pipeline agent degraded — company={} error={}",
                        context.companyName, e.getMessage());
            } else {
                log.error("[Monitoring] Pipeline agent FAILED — company={} error={}",
                        context.companyName, e.getMessage(), e);
            }
        }
    }

    private boolean isExpectedModelOutage(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof org.springframework.web.reactive.function.client.WebClientResponseException we
                    && (we.getStatusCode().is5xxServerError() || we.getStatusCode().value() == 429)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    // ── Stage 1 ───────────────────────────────────────────────────────────────

    List<ArticleSignal> batchExtractSignals(List<ArticleResultDTO> articles, List<String> warnings) {
        List<List<ArticleResultDTO>> batches = new ArrayList<>();
        for (int i = 0; i < articles.size(); i += BATCH_SIZE) {
            batches.add(articles.subList(i, Math.min(i + BATCH_SIZE, articles.size())));
        }
        List<ArticleSignal> allSignals = new ArrayList<>();
        int succeeded = 0, totalDropped = 0;
        for (List<ArticleResultDTO> batch : batches) {
            List<ArticleSignal> result = extractBatchWithRetry(batch);
            if (!result.isEmpty()) { succeeded++; allSignals.addAll(result); }
            else { totalDropped += batch.size(); warnings.add(batch.size() + " articles could not be extracted (NIM error after 3 retries)"); }
        }
        log.info("[Monitoring] batchExtract SUMMARY — batches={} succeeded={} articlesIn={} signalsOut={} dropped={}",
                batches.size(), succeeded, articles.size(), allSignals.size(), totalDropped);
        return allSignals;
    }

    private List<ArticleSignal> extractBatchWithRetry(List<ArticleResultDTO> batch) {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            List<ArticleSignal> result = extractBatch(batch);
            if (!result.isEmpty()) return result;
            if (attempt < maxAttempts) {
                long backoffMs = 1000L * attempt;
                log.warn("[Monitoring] Batch attempt {}/{} returned empty — retrying in {}ms", attempt, maxAttempts, backoffMs);
                try { Thread.sleep(backoffMs); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); return List.of(); }
            }
        }
        log.error("[Monitoring] Batch permanently FAILED after {} attempts — batchSize={}", maxAttempts, batch.size());
        return List.of();
    }

    /**
     * Strips code fences and, if the model wrapped the JSON in explanatory prose
     * (e.g. a response starting with "We noticed..."), extracts the substring
     * between the first {@code open} and last {@code close} character instead of
     * failing outright.
     */
    private String extractJson(String raw, char open, char close) {
        String cleaned = raw.strip();
        if (cleaned.startsWith("```")) cleaned = cleaned.replaceAll("^```(?:json)?\\s*", "").replaceAll("```\\s*$", "").strip();
        if (cleaned.startsWith(String.valueOf(open))) return cleaned;
        int start = cleaned.indexOf(open);
        int end = cleaned.lastIndexOf(close);
        if (start >= 0 && end > start) {
            log.warn("[Monitoring] Response wrapped in non-JSON prose — extracting '{}'..'{}' substring instead of failing", open, close);
            return cleaned.substring(start, end + 1);
        }
        return cleaned;
    }

    private List<ArticleSignal> extractBatch(List<ArticleResultDTO> batch) {
        String userPrompt = buildBatchExtractionPrompt(batch);
        try {
            String json = callModel("extraction", () -> signalExtractor.extractSignals(userPrompt));
            if (json == null || json.isBlank()) { log.warn("[Monitoring] extractBatch — empty response"); return List.of(); }
            String cleaned = extractJson(json, '[', ']');
            List<ArticleSignal> signals = objectMapper.readValue(cleaned,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, ArticleSignal.class));
            if (signals.isEmpty()) { log.warn("[Monitoring] extractBatch — empty array"); return List.of(); }
            return attachArticleTitles(signals, batch);
        } catch (Exception e) {
            log.warn("[Monitoring] extractBatch FAILED — batchSize={} error={}", batch.size(), e.getMessage(), e);
            return List.of();
        }
    }

    // ── Stage 2 ───────────────────────────────────────────────────────────────

    AnalysisWithAlerts unifiedAnalysis(String companyName, List<ArticleSignal> signals,
                                                String financialSnapshot, List<SnapshotChange> snapshotChanges) {
        String userPrompt = buildUnifiedAnalysisPrompt(companyName, signals, financialSnapshot, snapshotChanges);
        AnalysisWithAlerts result = attemptAnalysis(companyName, userPrompt, 1);
        if (result != null) return result;
        log.warn("[Monitoring] Call 2 attempt 1 failed — retrying once");
        return attemptAnalysis(companyName, userPrompt, 2);
    }

    private AnalysisWithAlerts attemptAnalysis(String companyName, String userPrompt, int attempt) {
        try {
            String json = callModel("analysis", () -> analysisService.analyze(userPrompt));
            if (json != null) log.info("[Monitoring] Analysis raw output length={} chars", json.length());
            if (json == null || json.isBlank()) { log.warn("[Monitoring] Call 2 attempt {} — empty response", attempt); return null; }
            String cleaned = extractJson(json, '{', '}');
            AnalysisWithAlerts result = objectMapper.readValue(cleaned, AnalysisWithAlerts.class);
            if (result != null && result.analysis() != null) return postProcessAnalysis(result);
            log.warn("[Monitoring] Call 2 attempt {} — null or missing analysis field", attempt);
            return null;
        } catch (Exception e) {
            log.warn("[Monitoring] Call 2 attempt {} FAILED — company={} error={}", attempt, companyName, e.getMessage());
            return null;
        }
    }

    // ── Stage 3 ───────────────────────────────────────────────────────────────

    JudgeOutcome judgePass(String companyName, AnalysisWithAlerts result,
                                          List<ArticleSignal> signals, List<ArticleResultDTO> articles,
                                          String financialSnapshot) {
        if (result.analysis() == null) return new JudgeOutcome(result, "unknown", List.of());
        String judgePrompt = buildJudgePrompt(companyName, result, signals, articles, financialSnapshot);

        JudgeOutcome primary = attemptJudge(companyName, judgePrompt, judgeService, "primary", result);
        if (primary != null) return primary;

        log.warn("[Monitoring] Primary judge failed — company={} — falling back to extraction/analysis model", companyName);
        JudgeOutcome fallback = attemptJudge(companyName, judgePrompt, judgeFallbackService, "fallback", result);
        if (fallback != null) return fallback;

        log.error("[Monitoring] Judge UNAVAILABLE — company={} — both primary and fallback models failed; " +
                "analysis was NOT reviewed", companyName);
        return new JudgeOutcome(result, "unreviewed",
                List.of("Judge unavailable — both primary and fallback models failed. This analysis was not reviewed."));
    }

    /** Returns null (never throws) on any failure, so judgePass can try the next model. */
    private JudgeOutcome attemptJudge(String companyName, String judgePrompt,
                                       MonitoringAiServices.JudgeService svc, String label, AnalysisWithAlerts result) {
        try {
            String json = callModel("judge-" + label, () -> svc.judge(judgePrompt));
            if (json == null || json.isBlank()) { log.warn("[Monitoring] Judge ({}) returned null/blank", label); return null; }
            String cleaned = extractJson(json, '{', '}');
            JudgeCorrections corrections = objectMapper.readValue(cleaned, JudgeCorrections.class);
            if (corrections == null) { log.warn("[Monitoring] Judge ({}) parse returned null", label); return null; }

            log.info("[Monitoring] Judge parsed ({}) — quality={} issues={} hasCorrectedAnalysis={} alertsToAdd={} alertsToRemove={} alertsToModify={}",
                    label, corrections.quality(),
                    corrections.issues() != null ? corrections.issues().size() : 0,
                    corrections.correctedAnalysis() != null ? "yes" : "no",
                    corrections.alertsToAdd() != null ? corrections.alertsToAdd().size() : 0,
                    corrections.alertsToRemoveIndices() != null ? corrections.alertsToRemoveIndices().size() : 0,
                    corrections.alertsToModify() != null ? corrections.alertsToModify().size() : 0);

            MonitoringAnalysisDTO correctedAnalysis = applyAnalysisCorrections(result.analysis(), corrections);
            List<Alert>           correctedAlerts   = applyAlertCorrections(result.alerts(), corrections);
            AnalysisWithAlerts finalResult = (correctedAnalysis == result.analysis() && correctedAlerts == result.alerts())
                    ? result
                    : new AnalysisWithAlerts(correctedAnalysis, correctedAlerts);
            return new JudgeOutcome(finalResult, corrections.quality(), corrections.issues());
        } catch (Exception e) {
            log.warn("[Monitoring] Judge ({}) FAILED — company={} error={}", label, companyName, e.getMessage());
            return null;
        }
    }

    // ── Prompt builders ───────────────────────────────────────────────────────

    private String buildBatchExtractionPrompt(List<ArticleResultDTO> articles) {
        StringBuilder sb = new StringBuilder();
        sb.append("Extract one signal per article. Return a JSON array of ")
                .append(articles.size()).append(" objects.\n\n");
        for (int i = 0; i < articles.size(); i++) {
            ArticleResultDTO a = articles.get(i);
            String content = a.getRawContent() != null ? a.getRawContent() : safeText(a.getSummary());
            sb.append("--- ARTICLE ").append(i + 1).append(" OF ").append(articles.size()).append(" ---\n")
                    .append("Title  : ").append(safeText(a.getTitle())).append("\n")
                    .append("Source : ").append(safeText(a.getSource())).append("\n")
                    .append("Date   : ").append(a.getPublishedAt() != null ? a.getPublishedAt().format(DateTimeFormatter.ISO_LOCAL_DATE) : "unknown").append("\n")
                    .append("URL    : ").append(safeText(a.getUrl())).append("\n")
                    .append("Content: ").append(safeText(content)).append("\n\n");
        }
        return sb.toString().trim();
    }

    private String buildUnifiedAnalysisPrompt(String companyName, List<ArticleSignal> signals,
                                               String financialSnapshot, List<SnapshotChange> snapshotChanges) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        StringBuilder sb = new StringBuilder();
        sb.append("Today's date: ").append(today).append("\n");
        sb.append("Company under analysis: ").append(companyName).append("\n\n");

        if (snapshotChanges != null && !snapshotChanges.isEmpty()) {
            sb.append("═══ WHAT CHANGED SINCE LAST REVIEW (highest priority) ═══\n");
            sb.append("Portfolio data added or changed since the last monitoring run:\n");
            for (SnapshotChange c : snapshotChanges) sb.append("  ").append(c.formatted()).append("\n");
            sb.append("""
                    These are the REASON this review was triggered. Assess each one:
                      - An ADDED entry is a brand-new fact. Judge its standalone materiality.
                      - A CHANGED entry is a movement; judge direction and magnitude of old → new.
                    If materially adverse → risk alert (severity high when it crosses a threshold).
                    If materially favorable → opportunity alert.
                    Do not relegate a triggering change to a watch-level footnote.
                    ═══════════════════════════════════════════════════════════════

                    """);
        }

        sb.append("=== EXTRACTED SIGNALS (").append(signals.size()).append(" total) ===\n");
        try {
            sb.append(new com.fasterxml.jackson.databind.ObjectMapper()
                    .writerWithDefaultPrettyPrinter().writeValueAsString(signals));
        } catch (Exception e) { sb.append("[signals serialization failed]"); }

        sb.append("\n\nSource reliability weighting: ")
                .append("regulatory_filing > trade_press > mainstream > analyst_note > official_pr.");

        if (!signals.isEmpty()) {
            sb.append("\n\n⚠ SIGNAL COUNT GATE: ").append(signals.size())
              .append(" signals are present above — do NOT write any sentence implying that no news")
              .append(" signals are available, that the thesis lacks external validation, or that the")
              .append(" analysis is grounded only in disclosed initiatives. Those phrases are reserved")
              .append(" for zero-signal runs. Writing one here is a factual error.\n");
        }

        if (financialSnapshot != null && !financialSnapshot.isBlank()) {
            sb.append("\n\n").append(financialSnapshot);
            sb.append("\n\n⚠ FIGURE CONSISTENCY: When citing a snapshot figure in multiple sections")
              .append(" (Strategic Analysis, SWOT, alerts), use the exact same numeric notation each")
              .append(" time — same unit, same currency symbol, same decimal format. Do not restate")
              .append(" $85M as \"$85 million\" in one section and \"USD 85M\" in another. Every figure")
              .append(" must be traceable verbatim to the snapshot above.\n");
            log.info("[Monitoring] Unified analysis prompt — snapshot appended ({} chars)", financialSnapshot.length());
        } else {
            sb.append("\n\nFINANCIAL SNAPSHOT: (no financial monitoring data recorded)\n");
        }

        return sb.toString().trim();
    }

    private String buildJudgePrompt(String companyName, AnalysisWithAlerts result,
                                     List<ArticleSignal> signals, List<ArticleResultDTO> articles,
                                     String financialSnapshot) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        StringBuilder sb = new StringBuilder();
        sb.append("Today's date: ").append(today).append("\n");
        sb.append("Company: ").append(companyName).append("\n\n");

        sb.append("=== SIGNALS (").append(signals.size()).append(") ===\n");
        for (ArticleSignal s : signals) {
            String snippet = articles.stream()
                    .filter(a -> s.articleTitle() != null && s.articleTitle().equals(safeText(a.getTitle())))
                    .findFirst()
                    .map(a -> {
                        String c = a.getRawContent() != null ? a.getRawContent() : safeText(a.getSummary());
                        return c.length() > 150 ? c.substring(0, 150) + "…" : c;
                    })
                    .orElse("");
            sb.append("event=").append(s.eventType())
                    .append(" pe_relevance=").append(s.peRelevance())
                    .append(" entity=").append(s.entity())
                    .append(" key=").append(s.keySignal())
                    .append(" article_title=[").append(s.articleTitle() != null ? s.articleTitle() : "").append("]")
                    .append(" article_snippet=[").append(snippet).append("]\n");
        }

        sb.append("\n=== ANALYSIS ===\n")
                .append(result.analysis().getAnalysis()).append("\n")
                .append(" risk=").append(result.analysis().getRiskLevel()).append("\n");

        sb.append("\n=== ALERTS (").append(result.alerts().size()).append(") ===\n");
        for (int i = 0; i < result.alerts().size(); i++) {
            Alert a = result.alerts().get(i);
            sb.append(i).append(": [").append(a.type()).append("/").append(a.severity())
                    .append("/").append(a.category()).append("] ").append(a.title()).append("\n");
        }

        if (financialSnapshot != null && !financialSnapshot.isBlank()) {
            sb.append("\n\n").append(financialSnapshot);
        } else {
            sb.append("\n\nFINANCIAL SNAPSHOT: (no financial monitoring data recorded)\n");
        }
        return sb.toString().trim();
    }

    // ── Post-processing ───────────────────────────────────────────────────────

    private AnalysisWithAlerts postProcessAnalysis(AnalysisWithAlerts raw) {
        MonitoringAnalysisDTO analysis = MonitoringAnalysisDTO.builder()
                .analysis(raw.analysis().getAnalysis())
                .strengths(raw.analysis().getStrengths())
                .weaknesses(raw.analysis().getWeaknesses())
                .opportunities(raw.analysis().getOpportunities())
                .threats(raw.analysis().getThreats())
                .riskLevel(validatedRiskLevel(raw.analysis().getRiskLevel()))
                .confidenceExplanation(raw.analysis().getConfidenceExplanation())
                .build();

        List<Alert> alerts = raw.alerts() == null ? List.of() : raw.alerts().stream()
                .map(a -> {
                    String cat  = cleanCategory(a.category());
                    String type = "Narrative Conflict".equalsIgnoreCase(cat) ? "risk" : a.type();
                    return new Alert(
                            type != null && !type.isBlank() ? type.toLowerCase(Locale.ROOT).strip() : "risk",
                            normalizeSeverity(a.severity()), cat, a.title(), a.body(), a.sourceField(), a.recommendation());
                })
                .collect(Collectors.toCollection(ArrayList::new));

        int rawCount = alerts.size();
        alerts = validateAndFilterAlerts(alerts);
        int postValidationCount = alerts.size();
        alerts = deduplicateAlerts(alerts);
        if (alerts.isEmpty()) {
            if (rawCount == 0) {
                log.warn("[Monitoring] Model returned zero alerts in its raw response — not a validation/dedup issue");
            } else {
                log.warn("[Monitoring] All alerts filtered out — raw={} postValidation={} postDedup=0",
                        rawCount, postValidationCount);
            }
        }
        return new AnalysisWithAlerts(analysis, alerts);
    }

    private MonitoringAnalysisDTO applyAnalysisCorrections(MonitoringAnalysisDTO original, JudgeCorrections corrections) {
        String analysis  = corrections.correctedAnalysis()  != null ? corrections.correctedAnalysis()  : original.getAnalysis();
        String riskLevel = corrections.correctedRiskLevel() != null ? corrections.correctedRiskLevel() : original.getRiskLevel();
        if (analysis.equals(original.getAnalysis()) && riskLevel.equals(original.getRiskLevel())) return original;
        return MonitoringAnalysisDTO.builder()
                .analysis(analysis).strengths(original.getStrengths()).weaknesses(original.getWeaknesses())
                .opportunities(original.getOpportunities()).threats(original.getThreats())
                .riskLevel(validatedRiskLevel(riskLevel)).confidenceExplanation(original.getConfidenceExplanation())
                .build();
    }

    List<Alert> applyAlertCorrections(List<Alert> original, JudgeCorrections corrections) {
        List<Alert> alerts = new ArrayList<>(original);

        // Both alertsToModify and alertsToRemoveIndices reference indices in the
        // ORIGINAL list shown to the judge — modifications must be applied before
        // removals shift positions.
        List<JudgeCorrections.AlertModification> modifications = corrections.alertsToModify() != null
                ? corrections.alertsToModify() : List.of();
        for (var mod : modifications) {
            int idx = mod.index();
            if (idx >= 0 && idx < alerts.size()) {
                Alert a = alerts.get(idx);
                String newType   = mod.type()           != null && !mod.type().isBlank()           ? mod.type().toLowerCase(Locale.ROOT).strip() : a.type();
                String newSev    = mod.severity()       != null && !mod.severity().isBlank()       ? normalizeSeverity(mod.severity())           : a.severity();
                String newCat    = mod.category()       != null && !mod.category().isBlank()       ? cleanCategory(mod.category())               : a.category();
                String newTitle  = mod.title()          != null && !mod.title().isBlank()          ? mod.title()                                 : a.title();
                String newBody   = mod.body()           != null && !mod.body().isBlank()           ? mod.body()                                  : a.body();
                String newSource = mod.sourceField()    != null && !mod.sourceField().isBlank()    ? mod.sourceField()                           : a.sourceField();
                String newRec    = mod.recommendation() != null && !mod.recommendation().isBlank() ? mod.recommendation()                        : a.recommendation();
                Alert modified = new Alert(newType, newSev, newCat, newTitle, newBody, newSource, newRec);
                if (!modified.equals(a)) alerts.set(idx, modified);
            }
        }

        List<Integer> toRemove = corrections.alertsToRemoveIndices() != null
                ? corrections.alertsToRemoveIndices().stream().sorted(Comparator.reverseOrder()).toList()
                : List.of();
        for (int idx : toRemove) { if (idx >= 0 && idx < alerts.size()) alerts.remove(idx); }

        if (corrections.alertsToAdd() != null) {
            Set<String> existingTitles = alerts.stream()
                    .filter(a -> a.title() != null)
                    .map(a -> a.title().toLowerCase(Locale.ROOT).strip())
                    .collect(Collectors.toCollection(HashSet::new));
            Set<String> existingFps = alerts.stream()
                    .map(MonitoringAnalysisService::alertFingerprint)
                    .collect(Collectors.toCollection(HashSet::new));

            for (Alert raw : corrections.alertsToAdd()) {
                Alert candidate = new Alert(
                        raw.type() != null ? raw.type().strip() : "risk", normalizeSeverity(raw.severity()),
                        cleanCategory(raw.category()), raw.title(), raw.body(), raw.sourceField(), raw.recommendation());
                String ct = candidate.title() != null ? candidate.title().toLowerCase(Locale.ROOT).strip() : "";
                String cf = alertFingerprint(candidate);
                if (existingTitles.contains(ct) || existingFps.contains(cf)) {
                    log.info("[Monitoring] Judge alertsToAdd skipped — duplicate title=\"{}\"", candidate.title());
                    continue;
                }
                alerts.add(candidate);
                existingTitles.add(ct);
                existingFps.add(cf);
            }
        }

        alerts = validateAndFilterAlerts(alerts);
        alerts = deduplicateAlerts(alerts);
        return alerts.equals(original) ? original : alerts;
    }

    // ── Temporal reference anchoring ──────────────────────────────────────────

    private List<Alert> anchorTemporalReferences(List<Alert> alerts) {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonthValue();
        String nextQuarter = switch ((currentMonth - 1) / 3) {
            case 0 -> "Q2 " + today.getYear();
            case 1 -> "Q3 " + today.getYear();
            case 2 -> "Q4 " + today.getYear();
            default -> "Q1 " + (today.getYear() + 1);
        };

        return alerts.stream().map(a -> {
            if (a.recommendation() == null) return a;
            String rec = a.recommendation()
                .replaceAll("(?i)before (the )?next (board|IC|investment committee|compliance|portfolio) meeting",
                            "before the " + nextQuarter + " board meeting")
                .replaceAll("(?i)before (the )?next (quarterly|annual|q[1-4]) review",
                            "before the " + nextQuarter + " review")
                .replaceAll("(?i)at (the )?next (board|IC|portfolio|committee) meeting",
                            "at the " + nextQuarter + " board meeting");

            // Replace hardcoded past dates (e.g. "before May 1, 2026 deadline")
            java.util.regex.Matcher dm = STALE_DATE_PATTERN.matcher(rec);
            StringBuffer sb = new StringBuffer();
            boolean replaced = false;
            while (dm.find()) {
                int month = MONTH_INDEX.getOrDefault(dm.group(1).toLowerCase(Locale.ROOT), 0);
                boolean stale = false;
                if (month > 0) {
                    try {
                        int day  = Integer.parseInt(dm.group(2));
                        int year = Integer.parseInt(dm.group(3));
                        stale = LocalDate.of(year, month, Math.min(day, 28)).isBefore(today);
                    } catch (Exception ignored) {}
                }
                if (stale) {
                    dm.appendReplacement(sb, "before the " + nextQuarter + " board meeting");
                    replaced = true;
                    log.warn("[Monitoring] Stale date replaced in recommendation: '{}' → {} board meeting (alert='{}')",
                            dm.group(0), nextQuarter, a.title());
                } else {
                    dm.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(dm.group(0)));
                }
            }
            dm.appendTail(sb);
            if (replaced) rec = sb.toString();

            if (rec.equals(a.recommendation())) return a;
            return new Alert(a.type(), a.severity(), a.category(), a.title(),
                             a.body(), a.sourceField(), rec);
        }).toList();
    }

    // ── Validation / Normalization ────────────────────────────────────────────

    private static final Set<String> VALID_TYPES      = Set.of("risk", "opportunity");
    private static final Set<String> VALID_SEVERITIES = Set.of("high", "medium", "watch");
    private static final Set<String> VALID_CATEGORIES = Set.of(
            "liquidity", "regulatory", "credit", "concentration",
            "exit signal", "entry signal", "narrative conflict",
            "valuation", "lp risk", "macro");

    private List<Alert> validateAndFilterAlerts(List<Alert> alerts) {
        List<Alert> result = new ArrayList<>();
        for (Alert a : alerts) {
            String type = a.type()     != null ? a.type().toLowerCase(Locale.ROOT).strip()     : "";
            String sev  = a.severity() != null ? a.severity().toLowerCase(Locale.ROOT).strip() : "";
            String cat  = a.category() != null ? a.category().toLowerCase(Locale.ROOT).strip() : "";
            if (!VALID_TYPES.contains(type))     { log.warn("[Monitoring] Dropped alert — bad type=\"{}\" title=\"{}\"", a.type(), a.title()); continue; }
            if (!VALID_SEVERITIES.contains(sev)) { log.warn("[Monitoring] Dropped alert — bad severity=\"{}\" title=\"{}\"", a.severity(), a.title()); continue; }
            if (!VALID_CATEGORIES.contains(cat)) { log.info("[Monitoring] Non-standard category=\"{}\" accepted for \"{}\"", a.category(), a.title()); }
            result.add(a);
        }
        return result;
    }

    private String normalizeSeverity(String raw) {
        if (raw == null) return "watch";
        String s = raw.toLowerCase(Locale.ROOT).strip();
        if (s.contains("high"))   return "high";
        if (s.contains("medium")) return "medium";
        if (s.contains("watch") || s.contains("low")) return "watch";
        return "watch";
    }

    private String cleanCategory(String raw) {
        if (raw == null) return null;
        return raw.replaceAll("\\s+\\d+([\\s,]+\\d+)*$", "").strip();
    }

    private List<Alert> deduplicateAlerts(List<Alert> alerts) {
        // Pass 1: exact fingerprint match
        Set<String> seen = new HashSet<>();
        List<Alert> pass1 = new ArrayList<>();
        for (Alert a : alerts) {
            String fp = alertFingerprint(a);
            if (seen.add(fp)) pass1.add(a);
            else log.info("[Monitoring] Dedup removed alert — type={} title=\"{}\"", a.type(), a.title());
        }

        // Pass 2: same type + category + shared large figure (≥$5B) catches same-deal
        // alerts where entity names differ (e.g. Anthropic vs Broadcom for same $35B facility)
        List<Alert> pass2 = new ArrayList<>();
        for (Alert a : pass1) {
            boolean dup = false;
            for (Alert kept : pass2) {
                if (sameTypeAndCategory(a, kept) && shareLargeFigure(a, kept)) {
                    log.warn("[Monitoring] Dedup (large-figure) removed '{}' — matches kept alert '{}'",
                            a.title(), kept.title());
                    dup = true;
                    break;
                }
            }
            if (!dup) pass2.add(a);
        }
        return pass2;
    }

    private boolean sameTypeAndCategory(Alert a, Alert b) {
        String at = a.type() != null ? a.type().toLowerCase(Locale.ROOT) : "";
        String bt = b.type() != null ? b.type().toLowerCase(Locale.ROOT) : "";
        String ac = a.category() != null ? a.category().toLowerCase(Locale.ROOT) : "";
        String bc = b.category() != null ? b.category().toLowerCase(Locale.ROOT) : "";
        return at.equals(bt) && ac.equals(bc);
    }

    private boolean shareLargeFigure(Alert a, Alert b) {
        Set<String> af = extractLargeFigures(a.body());
        Set<String> bf = extractLargeFigures(b.body());
        if (af.isEmpty() || bf.isEmpty()) return false;
        af.retainAll(bf);
        return !af.isEmpty();
    }

    private Set<String> extractLargeFigures(String body) {
        if (body == null) return new HashSet<>();
        Set<String> figs = new HashSet<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "\\$([\\d,]+(?:\\.\\d+)?)\\s*(billion|trillion|B|T|bn)",
                java.util.regex.Pattern.CASE_INSENSITIVE).matcher(body);
        while (m.find()) {
            try {
                double val = Double.parseDouble(m.group(1).replaceAll(",", ""));
                if (m.group(2).toLowerCase(Locale.ROOT).startsWith("t")) val *= 1000;
                if (val >= 5) figs.add(String.valueOf(Math.round(val)));
            } catch (NumberFormatException ignored) {}
        }
        return figs;
    }

    static String alertFingerprint(Alert a) {
        String body = a.body() != null ? a.body().toLowerCase(Locale.ROOT) : "";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+(?:\\.\\d+)?%?|\\$[\\d,\\.]+|\\d+x").matcher(body);
        java.util.Set<String> numSet = new java.util.TreeSet<>();
        while (m.find()) numSet.add(m.group().replaceAll("[,\\$%x]", ""));
        StringBuilder nums = new StringBuilder();
        for (String n : numSet) nums.append(n).append("|");
        String bodyPrefix = body.length() > 150 ? body.substring(0, 150) : body;
        String cat = a.category() != null ? a.category().toLowerCase(Locale.ROOT).strip() : "";
        return cat + "|" + nums + "|" + bodyPrefix;
    }

    private String validatedRiskLevel(String raw) {
        if (raw == null) return "Medium";
        String s = raw.trim();
        if (s.toLowerCase(Locale.ROOT).contains("critical")) return "Critical";
        if (s.toLowerCase(Locale.ROOT).contains("high"))     return "High";
        if (s.toLowerCase(Locale.ROOT).contains("medium"))   return "Medium";
        if (s.toLowerCase(Locale.ROOT).contains("low"))      return "Low";
        return "Medium";
    }

    private static final java.util.regex.Pattern STALE_DATE_PATTERN = java.util.regex.Pattern.compile(
            "(?i)(?:before|by|prior to)\\s+(January|February|March|April|May|June|July|August|September|October|November|December)\\s+(\\d{1,2}),?\\s+(\\d{4})(?:\\s+deadline)?");

    private static final Map<String, Integer> MONTH_INDEX = Map.ofEntries(
            Map.entry("january", 1),  Map.entry("february", 2), Map.entry("march", 3),
            Map.entry("april", 4),    Map.entry("may", 5),      Map.entry("june", 6),
            Map.entry("july", 7),     Map.entry("august", 8),   Map.entry("september", 9),
            Map.entry("october", 10), Map.entry("november", 11), Map.entry("december", 12));

    private static final Set<String> REC_STOPWORDS = Set.of(
            "this", "that", "with", "from", "have", "will", "been", "they", "their",
            "them", "into", "also", "when", "before", "after", "should", "would", "could",
            "must", "portfolio", "company", "team", "review", "next", "board", "meeting",
            "deal", "lead", "legal", "counsel", "sector", "within", "business", "days",
            "weeks", "quarter", "earnings", "escalate", "request", "confirm", "assess",
            "monitor", "track", "report", "update", "findings", "present", "brief",
            "prepare", "document", "material", "specific", "named", "include", "ensure");

    private Set<String> domainWords(String text) {
        Set<String> words = new HashSet<>();
        for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) {
            if (token.length() >= 5 && !REC_STOPWORDS.contains(token)) words.add(token);
        }
        return words;
    }

    private void logRecommendationAlertMismatches(List<Alert> alerts, String companyName) {
        for (int i = 0; i < alerts.size(); i++) {
            Alert a = alerts.get(i);
            if (a.body() == null || a.recommendation() == null || a.recommendation().length() < 20) continue;
            Set<String> bodyWords = domainWords(a.body());
            Set<String> recWords  = domainWords(a.recommendation());
            long shared = recWords.stream().filter(bodyWords::contains).count();
            if (shared == 0 && !bodyWords.isEmpty() && !recWords.isEmpty()) {
                log.warn("[Monitoring] Rec/alert mismatch — alert[{}] '{}' cat={}: recommendation shares no domain terms with body — possible index mis-wiring (company={})",
                        i, a.title(), a.category(), companyName);
            }
        }
    }

    private void logSwotAlertGaps(AnalysisWithAlerts result, String companyName) {
        if (result.analysis() == null || result.alerts() == null || result.alerts().isEmpty()) return;
        java.util.regex.Pattern namedTerm = java.util.regex.Pattern.compile(
                "\\b([A-Z][a-zA-Z]{2,}(?:[\\s/][A-Z][a-zA-Z]{2,})+|[A-Z]{3,})\\b");
        Set<String> swotTerms = new HashSet<>();
        List<List<String>> allSwot = List.of(
                result.analysis().getStrengths()     != null ? result.analysis().getStrengths()     : List.of(),
                result.analysis().getWeaknesses()    != null ? result.analysis().getWeaknesses()    : List.of(),
                result.analysis().getOpportunities() != null ? result.analysis().getOpportunities() : List.of(),
                result.analysis().getThreats()       != null ? result.analysis().getThreats()       : List.of()
        );
        for (List<String> quadrant : allSwot) {
            for (String bullet : quadrant) {
                if (bullet == null) continue;
                java.util.regex.Matcher m = namedTerm.matcher(bullet);
                while (m.find()) swotTerms.add(m.group(1));
            }
        }
        Set<String> alertTerms = new HashSet<>();
        for (Alert a : result.alerts()) {
            for (String text : new String[]{a.title(), a.body()}) {
                if (text == null) continue;
                java.util.regex.Matcher m = namedTerm.matcher(text);
                while (m.find()) alertTerms.add(m.group(1));
            }
        }
        for (String term : swotTerms) {
            if (!alertTerms.contains(term)) {
                log.warn("[Monitoring] SWOT/Alert gap — '{}' named in SWOT but absent from all alert bodies (company={})",
                        term, companyName);
            }
        }
    }

    private int addSnapshotAlerts(List<Alert> alerts, String ctx) {
        int added = 0;
        java.util.regex.Matcher loanMatcher = java.util.regex.Pattern
                .compile("total loans?:\\s*\\$?([\\d,]+(?:\\.[\\d]+)?)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(ctx);
        if (loanMatcher.find()) {
            String amt = loanMatcher.group(1);
            boolean exists = alerts.stream().anyMatch(a -> a.body() != null &&
                    (a.body().toLowerCase(Locale.ROOT).contains("leverage") || a.body().toLowerCase(Locale.ROOT).contains("loan")));
            if (!exists && !"0".equals(amt.replaceAll("[,\\s]", ""))) {
                alerts.add(new Alert("risk", "medium", "credit", "Portfolio leverage exposure",
                        "Outstanding loans of $" + amt + " create leverage exposure tracked against covenant thresholds.",
                        "Monitoring system, " + LocalDate.now(),
                        "Portfolio team to review leverage ratios before next IC meeting."));
                added++;
            }
        }
        return added;
    }

    // ── Rate limiter ──────────────────────────────────────────────────────────

    private <T> T callModel(String modelName, Supplier<T> call) {
        while (true) {
            long last = lastRequestTime.get();
            long now  = System.currentTimeMillis();
            long next = Math.max(now, last + RATE_LIMIT_MS);
            if (lastRequestTime.compareAndSet(last, next)) {
                long wait = next - now;
                if (wait > 0) {
                    log.info("[Monitoring] rate-limit: waiting {}ms before {} call", wait, modelName);
                    try { Thread.sleep(wait); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                break;
            }
        }
        log.info("[Monitoring] {} CALL — start", modelName);
        try { return call.get(); } finally { log.info("[Monitoring] {} CALL — done", modelName); }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private ArticleSignalDTO toDTO(ArticleSignal s) {
        return ArticleSignalDTO.builder()
                .entity(s.entity()).eventType(s.eventType()).sourceType(s.sourceType())
                .peRelevance(s.peRelevance()).dealSizeUsd(s.dealSizeUsd()).counterparty(s.counterparty())
                .extractedFigures(s.extractedFigures()).keySignal(s.keySignal()).build();
    }

    private String safeText(String v) { return v != null ? v : ""; }

    private List<ArticleSignal> attachArticleTitles(List<ArticleSignal> signals, List<ArticleResultDTO> articles) {
        List<ArticleSignal> result = new ArrayList<>(signals.size());
        for (int i = 0; i < signals.size(); i++) {
            ArticleSignal s = signals.get(i);
            String title = i < articles.size() ? safeText(articles.get(i).getTitle()) : "";
            result.add(new ArticleSignal(s.entity(), s.eventType(), s.sourceType(),
                    s.peRelevance(), s.dealSizeUsd(), s.counterparty(),
                    s.extractedFigures(), s.keySignal(), title));
        }
        return result;
    }
}
