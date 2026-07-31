package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.tool.companyTool.ICompanyTool;
import com.africinvest.erp.agentic.tool.dealTool.IDealSearchTool;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundSearchTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundTool;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.agentic.reporting.archetype.PeReportArchetype;
import com.africinvest.erp.agentic.reporting.descriptor.ReportingAgentCatalog;
import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.model.OutlineDto;
import com.africinvest.erp.agentic.reporting.model.OutlineResponse;
import com.africinvest.erp.agentic.reporting.model.ReportSection;
import com.africinvest.erp.agentic.reporting.prompt.ReportingPrompt;

import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.africinvest.erp.service.ai.reporting.IEntityExtractorService;
import com.africinvest.erp.service.ai.reporting.IReportDataGatherService;
import com.africinvest.erp.service.ai.reporting.IReportingOutlineService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

@Slf4j
@Service
public class ReportingOutlineServiceImpl implements IReportingOutlineService {

    private static final int MIN_SECTIONS     = 3;
    private static final int MAX_SECTIONS     = 15;
    private static final int MIN_FOCUS_LENGTH = 20;
    private static final int MAX_SUBSECTIONS  = 8;
    /** Outline retries when the weak model emits unusable (unparseable / invalid) output. */
    private static final int OUTLINE_MAX_ATTEMPTS = 3;

    private final ChatClient simpleChatClient;
    private final IPromptBuilderService promptBuilderService;
    private final ReportingAgentCatalog catalog;
    private final IEntityExtractorService entityExtractor;
    private final IFundTool fundTool;
    private final IFundSearchTool fundSearchTool;
    private final IDealTool dealTool;
    private final IDealSearchTool dealSearchTool;
    private final ICompanyTool companyTool;
    private final IReportDataGatherService gatherService;
    private final ObjectMapper objectMapper;
    /** Isolates catalog reads from the request transaction (see {@link #buildCatalogContext}). */
    private final TransactionTemplate catalogTransaction;

    public ReportingOutlineServiceImpl(@Qualifier("reportingOutlineChatClient") ChatClient simpleChatClient,
                                       IPromptBuilderService promptBuilderService,
                                       ReportingAgentCatalog catalog,
                                       IEntityExtractorService entityExtractor,
                                       IFundTool fundTool,
                                       IFundSearchTool fundSearchTool,
                                       IDealTool dealTool,
                                       IDealSearchTool dealSearchTool,
                                       ICompanyTool companyTool,
                                       IReportDataGatherService gatherService,
                                       ObjectMapper objectMapper,
                                       PlatformTransactionManager transactionManager) {
        this.simpleChatClient = simpleChatClient;
        this.promptBuilderService = promptBuilderService;
        this.catalog = catalog;
        this.entityExtractor = entityExtractor;
        this.fundTool = fundTool;
        this.fundSearchTool = fundSearchTool;
        this.dealTool = dealTool;
        this.dealSearchTool = dealSearchTool;
        this.companyTool = companyTool;
        this.gatherService = gatherService;
        this.objectMapper = objectMapper;
        this.catalogTransaction = new TransactionTemplate(transactionManager);
        this.catalogTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /**
     * Re-serializes the model's JSON through the tree model so a DUPLICATED key (a known weak-model
     * slip: two "subsections" arrays in one section object) collapses to its last value instead of
     * failing the whole record binding — which would discard an otherwise-valid outline and burn a
     * full retry. Returns the input unchanged when it isn't tree-parseable; the binder then reports
     * the real error.
     */
    private String dedupeJsonKeys(String json) {
        try {
            return objectMapper.readTree(json).toString();
        } catch (Exception e) {
            return json;
        }
    }

    /**
     * Splits section objects the model MERGED by dropping the "},{" separator between them — one
     * object then carries several complete title/agentName/focus/subsections runs as repeated keys.
     * Such JSON still parses, so no retry fires, and last-wins dedupe would silently discard every
     * merged section but the final one (a 7-section outline shrank to 4 this way). Inside the
     * sections array, a REPEATED "title" field at a section object's top level closes the current
     * object and opens a new one, recovering all merged sections. A genuinely duplicated non-title
     * key within one section is left for {@link #dedupeJsonKeys} to collapse. Returns the input
     * unchanged when it isn't parseable at all — the binder then reports the real error and the
     * retry loop takes over.
     */
    private String splitMergedSections(String json) {
        try {
            com.fasterxml.jackson.core.JsonFactory factory = objectMapper.getFactory();
            java.io.StringWriter out = new java.io.StringWriter();
            try (com.fasterxml.jackson.core.JsonParser p = factory.createParser(json);
                 com.fasterxml.jackson.core.JsonGenerator g = factory.createGenerator(out)) {
                int depth = 0;
                int sectionsArrayDepth = -1;
                boolean nextArrayIsSections = false;
                Set<String> sectionFields = new java.util.HashSet<>();
                for (com.fasterxml.jackson.core.JsonToken t = p.nextToken(); t != null; t = p.nextToken()) {
                    switch (t) {
                        case START_OBJECT -> {
                            depth++;
                            if (sectionsArrayDepth > 0 && depth == sectionsArrayDepth + 1) sectionFields.clear();
                            nextArrayIsSections = false;
                            g.writeStartObject();
                        }
                        case END_OBJECT -> {
                            depth--;
                            g.writeEndObject();
                        }
                        case START_ARRAY -> {
                            depth++;
                            if (nextArrayIsSections) sectionsArrayDepth = depth;
                            nextArrayIsSections = false;
                            g.writeStartArray();
                        }
                        case END_ARRAY -> {
                            if (depth == sectionsArrayDepth) sectionsArrayDepth = -1;
                            depth--;
                            g.writeEndArray();
                        }
                        case FIELD_NAME -> {
                            String name = p.currentName();
                            nextArrayIsSections = depth == 1 && "sections".equals(name);
                            if (sectionsArrayDepth > 0 && depth == sectionsArrayDepth + 1
                                    && !sectionFields.add(name) && "title".equals(name)) {
                                g.writeEndObject();
                                g.writeStartObject();
                                sectionFields.clear();
                                sectionFields.add(name);
                            }
                            g.writeFieldName(name);
                        }
                        default -> {
                            nextArrayIsSections = false;
                            g.copyCurrentEvent(p);
                        }
                    }
                }
            }
            return out.toString();
        } catch (Exception e) {
            return json;
        }
    }

    @Override
    public OutlineResponse generateOutline(String subject) {
        if (subject == null || subject.isBlank()) {
            return OutlineResponse.message(
                    "Please tell me what kind of report you'd like — for example "
                            + "\"annual report for Fund Alpha\" or \"Q1 review of African deals\".",
                    List.of());
        }

        // Step 1 — classify intent and extract named entities (one LLM call)
        ExtractedEntities extracted = entityExtractor.extract(subject);
        if (!extracted.isReport()) {
            String reply = (extracted.reply() != null && !extracted.reply().isBlank())
                    ? extracted.reply()
                    : "I'm Quest's reporting assistant — I generate report outlines on "
                            + "funds, deals, companies and other Quest data. What would "
                            + "you like a report on?";
            return OutlineResponse.message(reply, List.of());
        }

        // Step 2 — fetch entity catalogs from the system (Java, deterministic, no LLM)
        String catalogContext = buildCatalogContext(extracted);

        // Step 2b — resolve the closest PE report form; its canonical structure is the
        // planner's starting scaffold (scaffold + adapt, never a rigid template).
        PeReportArchetype archetype = PeReportArchetype.resolve(extracted.reportType(), subject);
        log.info("Outline report form resolved to: {} (reportType={})", archetype, extracted.reportType());

        // Step 2c — availability-adjust the scaffold IN CODE. The probe's structured signals strip
        // every metric and breakdown the entity's data cannot back from the scaffold text, so the
        // prompt only ever describes fillable topics and carries no unavailability vocabulary at all.
        Set<String> bannedTerms = Set.of();
        try {
            bannedTerms = bannedTerms(gatherService.probeAvailability(extracted));
        } catch (Exception e) {
            log.debug("Availability probe failed — scaffold left unpruned: {}", e.toString());
        }
        String reportForm = pruneOutlineFormText(archetype.formatForOutlinePrompt(), bannedTerms);
        if (!bannedTerms.isEmpty()) {
            log.info("Outline scaffold pruned in code; banned terms: {}", bannedTerms);
        }

        // Step 3 — LLM resolves entities from context, probes data via @Tool, generates outline
        String systemPrompt = String.format(
                ReportingPrompt.OUTLINE_SYSTEM_PROMPT,
                catalog.formatForOutlinePrompt(),
                catalog.agentNamesCsv(),
                catalogContext,
                reportForm
        );

        // The weak model occasionally emits a structurally-unusable outline (a section missing its
        // title, etc.). Each call is stochastic, so we retry a few times; parseOutlineResponse returns
        // null on unusable output and a real response (OUTLINE or a legitimate MESSAGE) otherwise.
        OutlineResponse response = null;
        for (int attempt = 1; attempt <= OUTLINE_MAX_ATTEMPTS && response == null; attempt++) {
            String rawResponse;
            try {
                rawResponse = simpleChatClient.prompt()
                        .system(systemPrompt)
                        .user(subject.trim())
                        .call()
                        .content();
            } catch (Exception e) {
                log.error("Outline LLM call failed (attempt {})", attempt, e);
                throw new AiServiceException("Failed to call the AI model for outline generation.", e);
            }
            if (rawResponse == null || rawResponse.isBlank()) {
                log.warn("Outline attempt {}/{} returned blank output — retrying", attempt, OUTLINE_MAX_ATTEMPTS);
                continue;
            }
            response = parseOutlineResponse(rawResponse);
            if (response == null) {
                log.warn("Outline attempt {}/{} produced unusable output — retrying", attempt, OUTLINE_MAX_ATTEMPTS);
            }
        }

        if (response == null) {
            return OutlineResponse.message(
                    "I had trouble structuring that request into an outline. Try rephrasing — "
                            + "naming a specific fund, deal, company or topic usually helps.",
                    List.of());
        }
        if (OutlineResponse.Kind.OUTLINE.equals(response.kind())) {
            response = scrubUnavailabilityNarration(response);
            response = applyRoutingCorrections(response, extracted);
            response = stampSubject(response, subject);
        }
        return response;
    }

    /**
     * Stamps the STABLE user subject onto the outline. Report generation grounds its data on this
     * subject, not on the model-written title — which can drift to the wrong entity (e.g. a fund's
     * management company instead of the fund), silently re-pointing the whole report at it.
     */
    private static OutlineResponse stampSubject(OutlineResponse response, String subject) {
        OutlineDto o = response.outline();
        if (o == null) return response;
        return OutlineResponse.outline(new OutlineDto(subject, o.title(), o.sections()));
    }

    /**
     * Metric / breakdown vocabulary the entity's data cannot back, derived from the probe's
     * structured signals. Keys are matched by prefix against the topics the probe emits; only
     * fund topics are mapped today because the probe is fund-rich (unmapped topics ban nothing).
     * These term lists belong to the PROBE topics — engine-level concepts, never template fields.
     */
    private static Set<String> bannedTerms(Map<String, String> availability) {
        Set<String> banned = new LinkedHashSet<>();
        if (availability == null) return banned;
        availability.forEach((topic, status) -> {
            boolean notAvailable = status != null && status.startsWith("NOT AVAILABLE");
            boolean partial = status != null && status.startsWith("PARTIAL");
            if (topic.startsWith("Fund return metrics") && notAvailable) {
                banned.addAll(List.of("IRR", "cost multiple", "MOIC", "FMV", "fair market value",
                        "capital gain", "NAV", "net asset value", "valuation", "valuations"));
            } else if (topic.startsWith("Derived return multiples")) {
                if (notAvailable) banned.addAll(List.of("TVPI", "DPI", "RVPI"));
                else if (partial) banned.addAll(List.of("TVPI", "RVPI"));
            } else if (topic.startsWith("Capital activity") && notAvailable) {
                banned.addAll(List.of("capital call", "capital calls", "distributions",
                        "drawdown", "drawdowns", "capital activity"));
            } else if (topic.startsWith("Portfolio composition")) {
                if (notAvailable) {
                    banned.addAll(List.of("portfolio composition", "sector", "sectors",
                            "geographic", "geography", "diversification"));
                } else if (status.contains("no sector or geographic")) {
                    banned.addAll(List.of("sector", "sectors", "geographic", "geography"));
                } else if (status.contains("no geographic data")) {
                    banned.addAll(List.of("geographic", "geography"));
                } else if (status.contains("no sector data")) {
                    banned.addAll(List.of("sector", "sectors"));
                }
            } else if (topic.startsWith("Per-company performance") && notAvailable) {
                banned.addAll(List.of("top performer", "top performers", "best-performing",
                        "deal maturity", "key contributors", "per-company performance"));
            }
        });
        return banned;
    }

    /**
     * Strips banned terms from the report-form prompt text. Scaffold bullet descriptions are
     * comma lists of metrics — a segment naming a banned term is dropped, and a bullet whose
     * whole description empties out is dropped (its every listed item is unbacked). The REPORT
     * FORM label is slash-tidied the same way so a title like "IRR / TVPI / DPI / RVPI Report"
     * shrinks to the backed part instead of advertising metrics the report will not contain.
     */
    private static String pruneOutlineFormText(String text, Set<String> banned) {
        if (banned.isEmpty() || text == null) return text;
        StringBuilder out = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            int dash = line.indexOf(" — ");
            if (line.trim().startsWith("-") && dash > 0) {
                String head = line.substring(0, dash);
                List<String> kept = new java.util.ArrayList<>();
                for (String part : line.substring(dash + 3).split(",")) {
                    String t = part.trim();
                    if (!t.isEmpty() && !containsBannedTerm(t, banned)) kept.add(t);
                }
                if (kept.isEmpty()) continue;   // nothing backed in this bullet — drop it whole
                out.append(head).append(" — ").append(String.join(", ", kept)).append('\n');
            } else if (line.startsWith("REPORT FORM:")) {
                out.append("REPORT FORM: ")
                        .append(pruneFormLabel(line.substring("REPORT FORM:".length()).trim(), banned))
                        .append('\n');
            } else {
                out.append(line).append('\n');
            }
        }
        return out.toString();
    }

    private static String pruneFormLabel(String label, Set<String> banned) {
        String stripped = label;
        for (String term : banned) {
            stripped = stripped.replaceAll("(?i)\\b" + java.util.regex.Pattern.quote(term) + "\\b", "");
        }
        List<String> kept = new java.util.ArrayList<>();
        for (String part : stripped.split("/")) {
            String t = part.trim();
            if (!t.isEmpty()) kept.add(t);
        }
        String tidied = String.join(" / ", kept)
                .replaceAll("\\s*/\\s*(Report|Statement|Memo|Tracker|Plan|Filing|Analysis|Summary|Dashboard|Notice|Audit)$", " $1")
                .trim();
        return tidied.isEmpty() ? label : tidied;
    }

    private static boolean containsBannedTerm(String s, Set<String> banned) {
        for (String term : banned) {
            if (java.util.regex.Pattern.compile("(?i)\\b" + java.util.regex.Pattern.quote(term) + "\\b")
                    .matcher(s).find()) {
                return true;
            }
        }
        return false;
    }

    /** Text that is ABOUT data being missing rather than about the data itself. The weak model
     *  paraphrases freely ("valuation gap", "limitations in valuation data"), so this names the
     *  concept in every observed disguise, not just the word "unavailable". */
    private static final java.util.regex.Pattern UNAVAILABILITY_TALK = java.util.regex.Pattern.compile(
            "(?i)\\b(unavailab\\w*|availability|missing|lack\\s+of|absence\\s+of|"
                    + "un(?:recorded|reported|tracked|disclosed)|"
                    + "not\\s+(?:currently\\s+|yet\\s+)?(?:available|recorded|reported|found|tracked|provided|disclosed)|"
                    + "no\\s+(?:\\w+\\s+){0,3}(?:data|records?|metrics?|figures?)|"
                    + "prevent\\w+\\s+(?:the\\s+)?(?:calculat|comput|deriv)\\w*|"
                    + "cannot\\s+be\\s+(?:calculat|comput|deriv|determin)\\w*|"
                    + "without\\s+(?:\\w+\\s+){0,4}(?:breakdowns?|data|details?|figures?)|"
                    + "(?:valuation|data|information|reporting|metrics?)\\s+gaps?|limitation\\w*)\\b");

    /** Clause openers that subordinate unavailability talk to an otherwise-valid instruction. Only
     *  ever applied inside a sentence that already matched {@link #UNAVAILABILITY_TALK}, so loose
     *  openers like a bare "noting" cannot cut healthy sentences. */
    private static final java.util.regex.Pattern UNAVAILABILITY_CLAUSE = java.util.regex.Pattern.compile(
            "(?i)[;,]?\\s*(?:and\\s+|but\\s+|while\\s+)?(?:not(?:e|ing)\\b(?:\\s+that)?|highlight\\w*|"
                    + "explicitly\\s+stat\\w+|stat(?:e|ing)\\s+(?:that\\s+)?the\\s+unavailability|"
                    + "despite|due\\s+to|whereas|although|acknowledg\\w+|mention\\w*|"
                    + "without\\b|prevent\\w+\\b)\\b");

    private static boolean isAboutUnavailability(String s) {
        if (s == null) return false;
        return UNAVAILABILITY_TALK.matcher(s).find()
                || s.trim().toLowerCase().startsWith("no ");
    }

    /**
     * Enforces STEP 3's "silently DROP" deterministically. The DATA AVAILABILITY block tells the
     * planner which topics to prune, but the weak model regularly keeps the section and rewrites its
     * focus as "state the unavailability of X" — which the section writers then dutifully obey,
     * filling the report with missing-data narration in the exec summary, section prose and titles.
     * Sections/subsections that are ABOUT missing data are dropped; focus sentences and trailing
     * clauses that instruct the writer to declare unavailability are stripped. Sections whose topic
     * genuinely has no facts still degrade honestly downstream (the generator's notAvailable path).
     */
    private OutlineResponse scrubUnavailabilityNarration(OutlineResponse response) {
        OutlineDto outline = response.outline();
        if (outline == null || outline.sections() == null || outline.sections().isEmpty()) return response;

        boolean changed = false;
        List<ReportSection> kept = new java.util.ArrayList<>();
        for (ReportSection s : outline.sections()) {
            if (isAboutUnavailability(s.title())) {
                log.info("Outline scrub: dropped section about missing data: '{}'", s.title());
                changed = true;
                continue;
            }
            String focus = scrubFocus(s.focus());
            List<String> subsections = s.subsections();
            if (subsections != null && subsections.stream().anyMatch(ReportingOutlineServiceImpl::isAboutUnavailability)) {
                subsections = subsections.stream()
                        .filter(sub -> !isAboutUnavailability(sub))
                        .collect(java.util.stream.Collectors.toList());
                changed = true;
            }
            if (!Objects.equals(focus, s.focus())) changed = true;
            kept.add(new ReportSection(s.title(), s.agentName(), focus, subsections));
        }

        if (!changed) return response;
        if (kept.isEmpty()) return response; // never scrub the outline out of existence
        return OutlineResponse.outline(new OutlineDto(outline.subject(), outline.title(), kept));
    }

    /**
     * Removes unavailability talk from a focus, sentence by sentence. A sentence whose unavailability
     * talk sits in a trailing subordinate clause ("…, noting that return metrics are unavailable")
     * keeps its head; a sentence that IS the unavailability instruction is dropped whole. An emptied
     * focus gets a neutral instruction so the section still validates and generates.
     */
    private static String scrubFocus(String focus) {
        if (focus == null || !UNAVAILABILITY_TALK.matcher(focus).find()) return focus;
        StringBuilder out = new StringBuilder();
        for (String sentence : focus.split("(?<=[.!?])\\s+")) {
            if (!UNAVAILABILITY_TALK.matcher(sentence).find()) {
                if (out.length() > 0) out.append(' ');
                out.append(sentence);
                continue;
            }
            java.util.regex.Matcher clause = UNAVAILABILITY_CLAUSE.matcher(sentence);
            if (clause.find()) {
                // A cut at e.g. "noting" can leave a dangling adverb from the excised clause
                // ("…figures; explicitly noting that…" → "…figures; explicitly") — trim it.
                String head = sentence.substring(0, clause.start()).trim()
                        .replaceAll("(?i)[;,:]?\\s*\\b(?:explicitly|specifically|clearly|also|and|but|while)\\s*$", "")
                        .trim();
                if (head.length() >= MIN_FOCUS_LENGTH && !UNAVAILABILITY_TALK.matcher(head).find()) {
                    if (out.length() > 0) out.append(' ');
                    out.append(head.endsWith(".") ? head : head + ".");
                }
            }
        }
        String scrubbed = out.toString().trim();
        return scrubbed.isEmpty() ? "Present the data available for this section's topic." : scrubbed;
    }

    private OutlineResponse applyRoutingCorrections(OutlineResponse response, ExtractedEntities extracted) {
        boolean singleFundReport = extracted.funds() != null && extracted.funds().size() == 1
                && (extracted.deals() == null || extracted.deals().isEmpty())
                && (extracted.companies() == null || extracted.companies().isEmpty());

        if (!singleFundReport) return response;

        OutlineDto outline = response.outline();
        boolean[] changed = {false};
        List<ReportSection> corrected = outline.sections().stream()
                .map(s -> {
                    if ("FUNDRAISING".equals(s.agentName())) {
                        changed[0] = true;
                        return new ReportSection(s.title(), "FUND", s.focus(), s.subsections());
                    }
                    if ("COMMITTEE".equals(s.agentName()) && focusMentionsFundData(s.focus())) {
                        changed[0] = true;
                        return new ReportSection(s.title(), "FUND", s.focus(), s.subsections());
                    }
                    return s;
                })
                .collect(java.util.stream.Collectors.toList());

        if (changed[0]) {
            log.debug("Remapped FUNDRAISING/COMMITTEE section(s) to FUND for single-fund report");
            return OutlineResponse.outline(new OutlineDto(outline.title(), corrected));
        }
        return response;
    }

    private static boolean focusMentionsFundData(String focus) {
        if (focus == null) return false;
        String lower = focus.toLowerCase();
        return lower.contains("notice") || lower.contains("alert");
    }

    @Override
    public OutlineResponse editOutline(String prompt, OutlineDto currentOutline) {
        if (prompt == null || prompt.isBlank()) {
            return OutlineResponse.message(
                    "Please describe what changes you'd like to make — for example "
                            + "\"remove the performance metrics section\" or \"swap sections 2 and 3\".",
                    List.of());
        }

        if (currentOutline == null || currentOutline.sections() == null || currentOutline.sections().isEmpty()) {
            return OutlineResponse.message(
                    "No outline to edit. Let's start with a new report first.",
                    List.of());
        }

        String currentOutlineStr = formatCurrentOutlineForContext(currentOutline);
        String systemPrompt = String.format(
                ReportingPrompt.OUTLINE_EDIT_SYSTEM_PROMPT,
                catalog.formatForOutlinePrompt(),
                catalog.agentNamesCsv(),
                currentOutlineStr
        );

        String rawResponse;
        try {
            rawResponse = simpleChatClient.prompt()
                    .system(systemPrompt)
                    .user(prompt.trim())
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Outline edit LLM call failed", e);
            throw new AiServiceException("Failed to call the AI model for outline editing.", e);
        }

        if (rawResponse == null || rawResponse.isBlank()) {
            return OutlineResponse.message(
                    "I couldn't process that edit request. Could you rephrase what changes "
                            + "you'd like to make?",
                    List.of());
        }

        OutlineDto editedOutline;
        try {
            String json = promptBuilderService.extractJsonObject(rawResponse);
            editedOutline = promptBuilderService.parseJsonToEntity(dedupeJsonKeys(splitMergedSections(json)), OutlineDto.class);
        } catch (Exception e) {
            log.warn("Outline edit JSON parse failed. Raw response: {}", rawResponse, e);
            return OutlineResponse.message(
                    "I had trouble applying that change to the outline. Try rephrasing — "
                            + "for example \"remove the second section\" or \"swap sections 1 and 2\".",
                    List.of());
        }

        String validationError = validate(editedOutline);
        if (validationError != null) {
            log.warn("Edited outline validation failed: {}", validationError);
            return OutlineResponse.message(
                    "That edit didn't result in a valid outline (" + validationError
                            + "). Try a different change.",
                    List.of());
        }

        // Preserve the original grounding subject across edits — the edited outline is parsed from the
        // model's JSON (which carries only title + sections), so re-attach the subject from the current
        // outline so generation keeps grounding on the same entity.
        return OutlineResponse.outline(
                new OutlineDto(currentOutline.subject(), editedOutline.title(), editedOutline.sections()));
    }

    // -------------------------------------------------------------------------
    // Catalog context builder — Java fetches entity name lists from DB directly
    // and injects them as grounding context into the outline system prompt.
    // -------------------------------------------------------------------------

    /**
     * Builds the catalog context in its OWN transaction. The HTTP request runs inside a single
     * transaction opened at filter level; a catalog tool that fails internally (e.g. the deal-name
     * query for a caller with no session user) marks that shared transaction rollback-only even
     * though {@code safeList} swallows the exception — and the commit failure at filter exit is then
     * appended as a second JSON object to the already-written 200 response, corrupting it for the
     * frontend. Isolating the reads means a tool failure can only poison THIS transaction, whose
     * rollback is harmless: the catalog strings live in memory and survive it.
     */
    private String buildCatalogContext(ExtractedEntities extracted) {
        java.util.concurrent.atomic.AtomicReference<String> ref =
                new java.util.concurrent.atomic.AtomicReference<>("No catalog data available from the system.");
        try {
            catalogTransaction.executeWithoutResult(status -> ref.set(buildCatalogContextInTx(extracted)));
        } catch (Exception e) {
            log.warn("Catalog gather did not commit cleanly ({}) — keeping the in-memory catalog", e.toString());
        }
        return ref.get();
    }

    private String buildCatalogContextInTx(ExtractedEntities extracted) {
        StringBuilder sb = new StringBuilder();

        // --- Entity name catalogs (always injected) ---

        List<String> fundNames = safeList(fundSearchTool::getFundNames);
        if (!fundNames.isEmpty()) {
            sb.append("FUNDS:\n");
            fundNames.forEach(n -> sb.append("  - ").append(n).append("\n"));
        }

        List<String> dealNames = safeList(dealSearchTool::getAllDealNames);
        if (!dealNames.isEmpty()) {
            sb.append("\nDEALS:\n");
            dealNames.forEach(n -> sb.append("  - ").append(n).append("\n"));
        }

        // Company names — only when the user mentioned specific companies
        List<String> mentionedCompanies = extracted.companies();
        List<String> resolvedCompanyNames = new java.util.ArrayList<>();
        if (mentionedCompanies != null && !mentionedCompanies.isEmpty()) {
            Set<String> found = new LinkedHashSet<>();
            for (String c : mentionedCompanies) {
                safeList(() -> companyTool.searchByName(c)).stream()
                        .map(CompanyAgentDto::getName)
                        .filter(Objects::nonNull)
                        .forEach(found::add);
            }
            resolvedCompanyNames.addAll(found);
            if (!found.isEmpty()) {
                sb.append("\nCOMPANIES:\n");
                found.forEach(n -> sb.append("  - ").append(n).append("\n"));
            }
        }

        List<String> regions = safeList(fundSearchTool::getAvailableCountries);
        if (!regions.isEmpty()) {
            sb.append("\nREGIONS:\n");
            regions.forEach(n -> sb.append("  - ").append(n).append("\n"));
        }

        // NOTE: the data-availability probe is deliberately NOT shown to the model. Telling a weak
        // model what is missing and asking it to stay silent about it leaks into every outline
        // ("Note that TVPI may be partial…", invented "reasoning" fields). Instead the probe's
        // structured signals prune the report-form scaffold IN CODE before the prompt is built
        // (see generateOutline) — the model cannot narrate a concept it never sees.

        return sb.length() > 0 ? sb.toString() : "No catalog data available from the system.";
    }

    private static String findInCatalog(String extracted, List<String> catalog) {
        if (extracted == null || catalog == null) return null;
        String lower = extracted.toLowerCase();
        return catalog.stream()
                .filter(c -> c.toLowerCase().contains(lower) || lower.contains(c.toLowerCase()))
                .findFirst()
                .orElse(null);
    }

    // -------------------------------------------------------------------------
    // Outline response parser — handles both OUTLINE and MESSAGE kind responses
    // -------------------------------------------------------------------------

    /**
     * Parses one outline response. Returns a valid OUTLINE, a legitimate model MESSAGE (e.g. entity not
     * found), or {@code null} when the weak model produced unusable output (bad JSON, unparseable, or a
     * structurally-invalid outline such as a section missing its title). A null signals the caller to
     * RETRY — the model is stochastic, so a fresh attempt almost always yields a complete object — and
     * is deliberately distinct from a legitimate MESSAGE, which must NOT be retried.
     */
    private OutlineResponse parseOutlineResponse(String rawResponse) {
        String json;
        try {
            json = promptBuilderService.extractJsonObject(rawResponse);
        } catch (Exception e) {
            log.warn("Could not extract JSON from outline response: {}", rawResponse, e);
            return null;
        }

        Map<String, Object> map;
        try {
            map = promptBuilderService.parseJsonToMap(json);
        } catch (Exception e) {
            log.warn("Could not parse outline JSON to map: {}", json, e);
            return null;
        }

        String kind = (String) map.get("kind");
        if ("MESSAGE".equals(kind)) {
            String message = (String) map.getOrDefault("message",
                    "I couldn't find the requested entities in the system. Please check the names and try again.");
            @SuppressWarnings("unchecked")
            List<String> suggestions = (List<String>) map.getOrDefault("suggestions", List.of());
            return OutlineResponse.message(message, suggestions);
        }

        OutlineDto outline;
        try {
            outline = promptBuilderService.parseJsonToEntity(dedupeJsonKeys(splitMergedSections(json)), OutlineDto.class);
        } catch (Exception e) {
            log.warn("Outline entity parse failed: {}", json, e);
            return null;
        }

        String validationError = validate(outline);
        if (validationError != null) {
            log.warn("Outline validation failed: {}", validationError);
            return null;
        }

        return OutlineResponse.outline(outline);
    }

    // -------------------------------------------------------------------------
    // Shared helpers
    // -------------------------------------------------------------------------

    private static <T> List<T> safeList(Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result != null ? result : List.of();
        } catch (Exception e) {
            log.debug("Catalog fetch failed: {}", e.toString());
            return List.of();
        }
    }

    private String formatCurrentOutlineForContext(OutlineDto currentOutline) {
        StringBuilder sb = new StringBuilder("Current outline to edit:\n\nTitle: ")
                .append(currentOutline.title()).append("\n\nSections:\n");

        List<ReportSection> sections = currentOutline.sections();
        for (int i = 0; i < sections.size(); i++) {
            ReportSection s = sections.get(i);
            sb.append((i + 1)).append(". ").append(s.title())
                    .append(" (Agent: ").append(s.agentName()).append(")\n");
            if (s.subsections() != null && !s.subsections().isEmpty()) {
                for (String sub : s.subsections()) {
                    sb.append("   - ").append(sub).append("\n");
                }
            }
        }

        return sb.toString();
    }

    private String validate(OutlineDto outline) {
        if (outline == null || outline.sections() == null || outline.sections().isEmpty()) {
            return "empty outline";
        }
        int size = outline.sections().size();
        if (size < MIN_SECTIONS || size > MAX_SECTIONS) {
            return "section count out of bounds: " + size;
        }
        Set<String> validAgents = catalog.agentNames();
        for (ReportSection s : outline.sections()) {
            if (s.title() == null || s.title().isBlank()) return "missing section title";
            if (s.agentName() == null || !validAgents.contains(s.agentName())) {
                return "invalid agent: " + s.agentName();
            }
            if (s.focus() == null || s.focus().length() < MIN_FOCUS_LENGTH) {
                return "missing or too-short focus on '" + s.title() + "'";
            }
            if (s.subsections() != null && s.subsections().size() > MAX_SUBSECTIONS) {
                return "too many subsections on '" + s.title() + "'";
            }
        }
        if (outline.title() == null || outline.title().isBlank()) {
            return "missing outline title";
        }
        return null;
    }
}
