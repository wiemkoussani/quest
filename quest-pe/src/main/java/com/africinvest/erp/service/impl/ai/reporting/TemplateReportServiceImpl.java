package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import com.africinvest.erp.agentic.model.fund.FundDetailsModelDTO;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.agentic.model.investor.InvestorMainModelDTO;
import com.africinvest.erp.agentic.model.investor.InvestorOverviewModelDTO;
import com.africinvest.erp.agentic.reporting.model.ChartPlacement;
import com.africinvest.erp.agentic.reporting.model.DataPoint;
import com.africinvest.erp.agentic.reporting.model.ExtractedEntities;
import com.africinvest.erp.agentic.reporting.model.GatheredData;
import com.africinvest.erp.agentic.reporting.model.TemplateMark;
import com.africinvest.erp.agentic.reporting.model.TemplateSlot;
import com.africinvest.erp.agentic.reporting.prompt.ReportingPrompt;
import com.africinvest.erp.agentic.tool.committeeTool.ICommitteeTool;
import com.africinvest.erp.agentic.tool.companyTool.ICompanyTool;
import com.africinvest.erp.agentic.tool.dealTool.IDealTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundTool;
import com.africinvest.erp.agentic.tool.fundTool.IFundSearchTool;
import com.africinvest.erp.agentic.tool.investorTool.InvestorTool;
import com.africinvest.erp.agentic.tool.portfolioTool.IPortfolioTool;
import com.africinvest.erp.dto.ai.reporting.ChartSeries;
import com.africinvest.erp.dto.ai.reporting.FillTemplateResponseDto;
import com.africinvest.erp.dto.ai.reporting.MarkTemplateResponseDto;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.company.CompanyAgentDto;
import com.africinvest.erp.dto.company.CompanyAgentFinancialHighlights;
import com.africinvest.erp.dto.company.CompanyAgentOwnerInfo;
import com.africinvest.erp.dto.company.CompanyAgentSectorInfo;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingInvestorVehicleDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.parameter.CountryRepository;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.erp.exception.custom.AiServiceException;
import com.africinvest.erp.service.ai.reporting.IEntityExtractorService;
import com.africinvest.erp.service.ai.reporting.IReportDataGatherService;
import com.africinvest.erp.service.ai.reporting.ITemplateRenderService;
import com.africinvest.erp.service.ai.reporting.ITemplateReportService;
import com.africinvest.erp.service.prompt.IPromptBuilderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Use case 2 — fill an uploaded template, in two round-trip steps.
 *
 * <p>Users always upload an <em>unmarked</em> template; the system is what marks it.
 * <ol>
 *   <li>{@link #markTemplate} detects the fill locations and proposes editable marks
 *       (named from each field's label) plus a preview with the marks shown in place.
 *       The user renames/removes marks in the UI.</li>
 *   <li>{@link #fillTemplate} takes the confirmed marks, generates real content per
 *       mark via the domain agents, and writes it back into each mark's location.</li>
 * </ol>
 * Generation and placement stay separate throughout: the model only ever supplies
 * the text for a mark; the parser owns where it goes (by structural location id).
 */
@Slf4j
@Service
public class TemplateReportServiceImpl implements ITemplateReportService {

    private static final int MAX_MARKER_NAME_LENGTH = 40;

    /** Marks per fill call — small batches keep the weak model returning JSON instead of prose. */
    private static final int FILL_BATCH_SIZE = 6;

    /** The section title captured in a slot's context (the parser quotes it). */
    private static final Pattern HEADING_PATTERN = Pattern.compile("\"([^\"]+)\"");

    /** First 4-digit year in a date string (e.g. "2014-03-01" -> "2014"). */
    private static final Pattern YEAR_PATTERN = Pattern.compile("\\b(19|20)\\d{2}\\b");

    private static final Set<String> VALID_TYPES = Set.of(
            TemplateSlot.TYPE_DATE, TemplateSlot.TYPE_VALUE, TemplateSlot.TYPE_CURRENCY,
            TemplateSlot.TYPE_PROSE, TemplateSlot.TYPE_LIST);

    private final ChatClient simpleChatClient;
    private final ChatClient formatterChatClient;
    private final IEntityExtractorService entityExtractor;
    private final IReportDataGatherService gatherService;
    private final ITemplateRenderService renderService;
    private final IPromptBuilderService promptBuilderService;
    private final ICompanyTool companyTool;
    private final IDealTool dealTool;
    private final IPortfolioTool portfolioTool;
    private final IFundTool fundTool;
    private final IFundSearchTool fundSearchTool;
    private final InvestorTool investorTool;
    private final ICommitteeTool committeeTool;
    private final IPortfolioService portfolioService;
    private final CompanyRepository companyRepository;
    private final CountryRepository countryRepository;
    private final DealRepository dealRepository;
    /** Optional — when absent, narrative matching degrades to the LLM key-selection fallback. */
    private final ObjectProvider<EmbeddingModel> embeddingModelProvider;
    /** Isolates the read-only gather from the request transaction (see gatherSnapshotIsolated). */
    private final TransactionTemplate gatherTransaction;

    public TemplateReportServiceImpl(
            @Qualifier("simpleChatClient") ChatClient simpleChatClient,
            @Qualifier("formatterChatClient") ChatClient formatterChatClient,
            IEntityExtractorService entityExtractor,
            IReportDataGatherService gatherService,
            ITemplateRenderService renderService,
            IPromptBuilderService promptBuilderService,
            ICompanyTool companyTool,
            IDealTool dealTool,
            IPortfolioTool portfolioTool,
            IFundTool fundTool,
            IFundSearchTool fundSearchTool,
            InvestorTool investorTool,
            ICommitteeTool committeeTool,
            IPortfolioService portfolioService,
            CompanyRepository companyRepository,
            CountryRepository countryRepository,
            DealRepository dealRepository,
            ObjectProvider<EmbeddingModel> embeddingModelProvider,
            PlatformTransactionManager transactionManager) {
        this.simpleChatClient = simpleChatClient;
        this.formatterChatClient = formatterChatClient;
        this.entityExtractor = entityExtractor;
        this.gatherService = gatherService;
        this.renderService = renderService;
        this.promptBuilderService = promptBuilderService;
        this.companyTool = companyTool;
        this.dealTool = dealTool;
        this.portfolioTool = portfolioTool;
        this.fundTool = fundTool;
        this.fundSearchTool = fundSearchTool;
        this.investorTool = investorTool;
        this.committeeTool = committeeTool;
        this.portfolioService = portfolioService;
        this.companyRepository = companyRepository;
        this.countryRepository = countryRepository;
        this.dealRepository = dealRepository;
        this.embeddingModelProvider = embeddingModelProvider;
        this.gatherTransaction = new TransactionTemplate(transactionManager);
        this.gatherTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    // -------------------------------------------------------------------------
    // Phase 1 — auto-mark an unmarked template
    // -------------------------------------------------------------------------

    @Override
    public MarkTemplateResponseDto markTemplate(MultipartFile file, String subject) {
        TemplateParser parser;
        try {
            parser = resolveParser(file.getOriginalFilename());
        } catch (AiServiceException e) {
            return MarkTemplateResponseDto.message(e.getMessage());
        }

        byte[] bytes = readBytes(file, "I couldn't read the uploaded file. Please try again.");

        List<TemplateSlot> slots = parser.discoverSlots(bytes);
        log.info("Discovered {} fill locations to mark in '{}'", slots.size(), file.getOriginalFilename());
        if (slots.isEmpty()) {
            return MarkTemplateResponseDto.message(
                    "I couldn't find any fill locations in that template (empty fields, table cells, or "
                            + "placeholders beneath labels). Please check the file and try again.");
        }

        // Code owns placement (the box ids). The model interprets the deck's own titles/labels
        // into marks (label + type + instruction). Falls back to lexical marks if the call fails.
        List<TemplateMark> marks = interpretMarks(slots, subject);
        if (marks.isEmpty()) {
            marks = fallbackMarks(slots);
        }

        // Faithful per-slide render so the UI shows the real document with the marks pinned in
        // place. Best-effort: an empty list makes the frontend fall back to the text outline.
        List<String> slideImages = renderService.renderPageImages(bytes, file.getOriginalFilename());
        return MarkTemplateResponseDto.marked(marks, slideImages);
    }

    /** Spots per interpret call — the weak model's JSON degrades beyond ~2k output tokens. */
    private static final int MARK_BATCH_SIZE = 20;

    /** Small {@code format=json} calls (batched): numbered fill spots (titles/labels) → marks. */
    private List<TemplateMark> interpretMarks(List<TemplateSlot> slots, String subject) {
        List<TemplateMark> marks = new ArrayList<>();
        for (int from = 0; from < slots.size(); from += MARK_BATCH_SIZE) {
            int to = Math.min(from + MARK_BATCH_SIZE, slots.size());
            StringBuilder user = new StringBuilder("REPORT SUBJECT: ")
                    .append(subject == null ? "" : subject.trim())
                    .append("\n\nFILL SPOTS:\n");
            for (int i = from; i < to; i++) {
                user.append(i + 1).append(". ").append(slots.get(i).context()).append('\n');
            }
            try {
                String raw = simpleChatClient.prompt()
                        .system(ReportingPrompt.SLOT_INTERPRET_SYSTEM_PROMPT)
                        .user(user.toString())
                        .call()
                        .content();
                // Accept only this batch's spot numbers — if the model renumbers from 1, the
                // marks would silently bind to the WRONG slots.
                marks.addAll(parseMarks(raw, slots, from + 1, to));
            } catch (Exception e) {
                log.warn("Mark interpret call failed for spots {}-{}: {}", from + 1, to, e.getMessage());
            }
        }
        return marks;
    }

    private List<TemplateMark> parseMarks(String raw, List<TemplateSlot> slots, int minSpot, int maxSpot) {
        List<TemplateMark> marks = new ArrayList<>();
        Map<String, Object> map;
        try {
            map = promptBuilderService.parseJsonToMap(promptBuilderService.extractJsonObject(raw));
        } catch (Exception e) {
            log.warn("Mark interpret JSON parse failed: {}", e.getMessage());
            return marks;
        }
        if (!(map.get("marks") instanceof List<?> list)) return marks;

        for (Object item : list) {
            if (!(item instanceof Map<?, ?> m)) continue;
            Integer spot = asInt(m.get("spot"));
            if (spot == null || spot < minSpot || spot > maxSpot) continue; // model owns labels, not ids
            TemplateSlot slot = slots.get(spot - 1);
            String label = str(m.get("label"), "Field");
            String type = normalizeType(str(m.get("type"), slot.type()));
            String instruction = str(m.get("instruction"), "");
            marks.add(new TemplateMark(slot.id(), groupFor(slot), label, type, instruction,
                    slot.capacityChars(), slot.box(), null, null));
        }
        return marks;
    }

    /** Deterministic safety net when the interpret call yields nothing. */
    private List<TemplateMark> fallbackMarks(List<TemplateSlot> slots) {
        List<TemplateMark> marks = new ArrayList<>();
        Set<String> used = new HashSet<>();
        for (TemplateSlot slot : slots) {
            List<String> names = deriveMarkerNames(slot.context());
            for (String base : names) {
                String name = uniqueName(base, used);
                String type = names.size() > 1 ? TemplateParser.guessType(name.replace('_', ' ')) : slot.type();
                String label = capitalize(name.replace('_', ' '));
                marks.add(new TemplateMark(slot.id(), groupFor(slot), label, type,
                        "the " + name.replace('_', ' '), slot.capacityChars(), slot.box(), null, null));
            }
        }
        return marks;
    }

    /** Groups a row under "Slide N · <section title>" using the heading captured in the context. */
    private String groupFor(TemplateSlot slot) {
        String base = slot.group() == null ? "" : slot.group();
        String ctx = slot.context() == null ? "" : slot.context();
        Matcher m = HEADING_PATTERN.matcher(ctx);
        if (m.find()) {
            String heading = m.group(1).trim();
            if (!heading.isBlank() && !heading.equalsIgnoreCase(base)) {
                return base.isBlank() ? heading : base + " · " + heading;
            }
        }
        return base.isBlank() ? "Marks" : base;
    }

    private String normalizeType(String t) {
        if (t == null) return TemplateSlot.TYPE_PROSE;
        String u = t.trim().toUpperCase();
        return VALID_TYPES.contains(u) ? u : TemplateSlot.TYPE_PROSE;
    }

    private Integer asInt(Object o) {
        if (o instanceof Number n) return n.intValue();
        if (o == null) return null;
        try {
            return Integer.valueOf(o.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String str(Object o, String fallback) {
        if (o == null) return fallback;
        String s = o.toString().trim();
        return s.isEmpty() ? fallback : s;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private List<String> deriveMarkerNames(String context) {
        String label = context == null ? "" : context;
        int dash = label.lastIndexOf("— ");
        if (dash >= 0) label = label.substring(dash + 2).trim();
        if (label.startsWith("table cell (")) {
            int close = label.lastIndexOf(')');
            label = label.substring("table cell (".length(), close > 0 ? close : label.length()).trim();
        }

        String lower = label.toLowerCase();
        if (lower.contains("company name")) return List.of("company_name");
        if (lower.contains("subtitle")) return List.of("subtitle");
        if (lower.contains("content area") || lower.equals("text box")) return List.of("content");

        List<String> names = new ArrayList<>();
        for (String part : label.split(":")) {
            String n = sanitize(part);
            if (!n.isBlank()) names.add(n);
        }
        if (names.isEmpty()) {
            String n = sanitize(label);
            names.add(n.isBlank() ? "field" : n);
        }
        return names;
    }

    private String sanitize(String raw) {
        String n = raw.toLowerCase().trim()
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        if (n.length() > MAX_MARKER_NAME_LENGTH) {
            n = n.substring(0, MAX_MARKER_NAME_LENGTH).replaceAll("_+$", "");
        }
        return n;
    }

    private String uniqueName(String base, Set<String> used) {
        String name = base;
        int i = 2;
        while (used.contains(name)) {
            name = base + "_" + i++;
        }
        used.add(name);
        return name;
    }

    // -------------------------------------------------------------------------
    // Phase 2 — fill the verified marked template
    // -------------------------------------------------------------------------

    @Override
    public FillTemplateResponseDto fillTemplate(MultipartFile file, String subject, List<TemplateMark> marks) {
        TemplateParser parser;
        try {
            parser = resolveParser(file.getOriginalFilename());
        } catch (AiServiceException e) {
            return FillTemplateResponseDto.message(e.getMessage());
        }

        byte[] bytes = readBytes(file, "I couldn't read the template. Please try again.");

        if (marks == null || marks.isEmpty()) {
            return FillTemplateResponseDto.message(
                    "There are no marks to fill. Please mark the template first, then submit.");
        }

        ExtractedEntities extracted = entityExtractor.extract(subject == null ? "" : subject);
        // The weak 4B classifier intermittently drops entities from an identical subject — it even
        // mislabels the request OUT_OF_SCOPE and returns empty arrays. With no fund the deal can't be
        // resolved (deal narratives, investment numbers, charts all collapse) and with no company the
        // snapshot is empty, so recover both deterministically from the subject text first — matching
        // real catalog names, never a guess. Fund first, since company recovery uses it.
        extracted = recoverFund(extracted, subject);
        extracted = recoverCompany(extracted, subject);

        // STAGE 1 — GROUNDING. Gather ONE snapshot PER extracted entity deterministically: the
        // domain tools run HERE, in code, never via the weak model. Each snapshot is keyed by the
        // data its entity actually HAS (not by this template's labels), so it generalises to any
        // template — and a fund+company template fills both halves in one run.
        // Structured chart datasets (e.g. shareholder → %) ride alongside the flat facts, built in the
        // same isolated gather; a CHART mark resolves to one of these, never to a model-written number.
        GatheredData gathered = gatherService.gather(extracted);
        Map<String, Map<String, String>> snapshots = gathered.snapshots();
        Map<String, List<DataPoint>> datasets = gathered.datasets();
        String primaryRole = snapshots.isEmpty() ? ROLE_COMPANY : snapshots.keySet().iterator().next();
        if (snapshots.size() > 1) {
            log.info("Gathered {} entity snapshots: {} (primary: {})",
                    snapshots.size(), snapshots.keySet(), primaryRole);
        }

        // Build resolution slots ONLY for boxes that need (re)computing. CHART marks resolve to a
        // dataset separately. A text mark carrying a cachedValue from a prior fill is reused verbatim
        // later and skipped here — so editing one box and re-filling regenerates only that box, not the
        // whole report. Identical computed marks still de-duplicate (resolve once, fan out).
        Set<String> usedKeys = new HashSet<>();
        Map<String, String> signatureToKey = new LinkedHashMap<>();
        Map<String, TemplateSlot> slotByKey = new LinkedHashMap<>();
        // The exact label per slot — labels can themselves contain " — " (e.g. "Total — Committed"),
        // so parsing them back out of the context string truncates them; carry them explicitly.
        Map<String, String> labelByKey = new LinkedHashMap<>();
        List<TemplateMark> chartMarks = new ArrayList<>();
        int reused = 0;
        for (TemplateMark mark : marks) {
            if (isChartMark(mark)) { chartMarks.add(mark); continue; }
            if (mark.location() == null || mark.location().isBlank()) continue;
            if (hasCachedValue(mark)) { reused++; continue; } // reused verbatim — no resolution/narration
            // The frontend round-trips mark text HTML-escaped ("Business &amp; Activity") — undo it
            // so labels match snapshot keys cleanly and read right in prompts and the unfilled list.
            String label = mark.label() == null || mark.label().isBlank() ? "field"
                    : unescapeHtml(mark.label());
            String instruction = mark.instruction() == null ? "" : unescapeHtml(mark.instruction().trim());
            String signature = signatureOf(label, mark.type(), instruction);
            if (!signatureToKey.containsKey(signature)) {
                String key = uniqueName(sanitize(label), usedKeys);
                String context = instruction.isBlank() ? label : label + " — " + instruction;
                int capacity = mark.capacityChars() > 0 ? mark.capacityChars() : 500;
                signatureToKey.put(signature, key);
                slotByKey.put(key, TemplateSlot.discovered(key, effectiveType(mark), mark.location(), context, capacity));
                labelByKey.put(key, label);
            }
        }

        List<TemplateSlot> slots = new ArrayList<>(slotByKey.values());

        // STAGE 2 — RESOLVE each distinct mark from the snapshot, label-agnostically:
        //   1. a deterministic match of the mark's label to a snapshot key → copy the value verbatim.
        //      This generalises the old hardcoded whitelist — it matches whatever keys gather produced.
        //   2. an atomic field (VALUE/CURRENCY/DATE) with no key match → blank. We never let the weak
        //      model free-write a number/date field: asked open-endedly it grabs the nearest value
        //      (e.g. it put a person's name into "Deal overseer").
        //   3. a narrative field with no key match → the model SELECTS which snapshot key answers it
        //      (or NONE); we copy that key's value verbatim. The model never writes the value, only
        //      picks a key, and we accept the pick ONLY if it names a real key — so an apology or
        //      invented text can never reach the slide. This bridges naming gaps (e.g. "Business &
        //      Activity" → the "Business description" key) without risking hallucination.
        int matched = 0, selected = 0, blanked = 0;
        boolean embeddingsOn = embeddingModelProvider.getIfAvailable() != null;
        log.info("Template-fill semantic matching: embeddings {}", embeddingsOn ? "ACTIVE (bge-m3)"
                : "INACTIVE — lexical fallback only (check the Ollama embedding model)");
        Map<String, String> valueByKey = new LinkedHashMap<>();
        // Which entity each mark resolved against — narration must use the same snapshot.
        Map<String, String> roleBySlot = new LinkedHashMap<>();
        for (TemplateSlot slot : slots) {
            String label = labelByKey.getOrDefault(slot.id(), labelOf(slot.context()));
            // Route the mark to the entity it is ABOUT, then resolve ONLY within that entity's
            // snapshot — a company field can never receive the fund's value, and vice versa.
            String role = routeMark(slot.context(), extracted, snapshots, primaryRole);
            roleBySlot.put(slot.id(), role);
            Map<String, String> snapshot = snapshots.getOrDefault(role, Map.of());
            String direct = resolveDirect(label, slot.type(), role, snapshots);
            if (direct != null) {
                valueByKey.put(slot.id(), direct);
                matched++;
            } else if (isAtomic(slot.type())) {
                valueByKey.put(slot.id(), "");
                blanked++;
            } else {
                // A narrative field: resolve within the routed entity's snapshot first (embedding rank
                // + word-share guard, or the weak-LLM key pick when embeddings are down, then a lexical
                // word-share net). Routing is only a heuristic — "the business and activity of X for
                // Fund Y" scores toward the fund on the word "Fund" — so when the routed snapshot has
                // nothing, fall back to the OTHER snapshots (primary first), the same cross-snapshot
                // reach resolveDirect has. The word-share guard keeps a company field from taking a
                // fund value, so this only rescues genuinely misrouted marks (e.g. "Business &
                // Activity" → the company's "Business description").
                String v = resolveNarrative(slot, label, snapshot, extracted, embeddingsOn);
                String hitRole = role;
                if (v.isBlank()) {
                    for (String alt : snapshotSearchOrder(role, primaryRole, snapshots.keySet())) {
                        v = resolveNarrative(slot, label, snapshots.get(alt), extracted, embeddingsOn);
                        if (!v.isBlank()) { hitRole = alt; break; }
                    }
                }
                valueByKey.put(slot.id(), v);
                if (v.isBlank()) {
                    blanked++;
                } else {
                    selected++;
                    roleBySlot.put(slot.id(), hitRole);   // narrate against the snapshot we actually used
                }
            }
            // Publishability guard: a real paragraph box must hold paragraph-sized prose. A
            // narrate-sized PROSE slot that resolved (even via an exact key match) to a bare token or
            // fragment — e.g. a deal's thesis field left as test text like "slouma" — is not report
            // content. Blank it so the section reads as unfilled rather than printing the fragment.
            // Short PROSE labels (Sector → "Services") are exempt: they legitimately hold a short value.
            // Name/title boxes are also exempt: a slide title / company-name box is often wide (large
            // capacity → narrate-sized) yet legitimately holds a short value like "Copie Conforme".
            String resolved = valueByKey.getOrDefault(slot.id(), "");
            if (isNarrateSizedProse(slot) && !resolved.isBlank()
                    && !NAME_LIKE_FIELD.matcher(label).find()
                    && resolved.trim().length() < MIN_PROSE_VALUE_CHARS) {
                log.info("Blanked non-paragraph value for prose section '{}' ({} chars: \"{}\")",
                        slot.id(), resolved.trim().length(), resolved.trim());
                valueByKey.put(slot.id(), "");
            }
        }
        log.info("Fill: {} matched directly, {} matched by fallback, {} left blank",
                matched, selected, blanked);

        // STAGE 3 — NARRATE paragraph sections. Atomic fields and name/title boxes keep the raw
        // value, but a real paragraph box (big PROSE) reads like a report, not a data dump: the
        // model rewrites the section's resolved facts (plus a little company context) into prose.
        // It writes style, not content — any number it adds that isn't in the facts rejects the
        // narration and the verbatim value stands, so this can never say more than the data does.
        int narrated = 0;
        for (TemplateSlot slot : slots) {
            String value = valueByKey.getOrDefault(slot.id(), "");
            String label = labelByKey.getOrDefault(slot.id(), labelOf(slot.context()));
            if (shouldNarrate(slot, label, value)) {
                Map<String, String> snapshot = snapshots.getOrDefault(
                        roleBySlot.getOrDefault(slot.id(), primaryRole), Map.of());
                valueByKey.put(slot.id(), narrateProse(slot, value, snapshot));
                narrated++;
            }
        }
        if (narrated > 0) {
            log.info("Narrated {} paragraph section(s)", narrated);
        }

        // Final value per mark, in INPUT order, so the response can echo each box's text back for the
        // frontend to cache. A cached mark reuses its text verbatim (no recompute); the rest are
        // formatted from the freshly resolved value against their own box capacity. Several marks at
        // one location are written as separate lines. Charts (redrawn each fill) get no cached text.
        String[] markValues = new String[marks.size()];
        Set<String> unfilledLabels = new LinkedHashSet<>();
        Map<String, List<String>> valuesByLocation = new LinkedHashMap<>();
        for (int i = 0; i < marks.size(); i++) {
            TemplateMark mark = marks.get(i);
            markValues[i] = "";
            if (isChartMark(mark) || mark.location() == null || mark.location().isBlank()) continue;
            String label = mark.label() == null || mark.label().isBlank() ? "field"
                    : unescapeHtml(mark.label());
            int capacity = mark.capacityChars() > 0 ? mark.capacityChars() : 500;
            String formatted;
            if (hasCachedValue(mark)) {
                formatted = mark.cachedValue();   // unchanged box → reuse verbatim, no work
            } else {
                String instruction = mark.instruction() == null ? "" : unescapeHtml(mark.instruction().trim());
                String key = signatureToKey.get(signatureOf(label, mark.type(), instruction));
                String raw = key == null ? "" : valueByKey.getOrDefault(key, "");
                formatted = SlotValueFormatter.format(effectiveType(mark), raw, capacity);
            }
            if (SlotValueFormatter.GAP_PLACEHOLDER.equals(formatted)) unfilledLabels.add(label);
            markValues[i] = formatted;
            valuesByLocation.computeIfAbsent(mark.location(), k -> new ArrayList<>()).add(formatted);
        }
        Map<String, String> contentByLocation = new LinkedHashMap<>();
        valuesByLocation.forEach((location, values) -> contentByLocation.put(location, String.join("\n", values)));
        if (reused > 0) {
            log.info("Reused {} unchanged box value(s) from the previous fill; recomputed the rest", reused);
        }

        // CHART marks: resolve each to a grounded dataset by the same guarded matching used for facts.
        // A matched dataset becomes a picture (and a preview series); no match leaves the section
        // blank ("—") and reported as unfilled — a hallucinated pie chart is worse than a blank one.
        List<ChartPlacement> chartPlacements = new ArrayList<>();
        List<ChartSeries> chartSeries = new ArrayList<>();
        for (TemplateMark mark : chartMarks) {
            if (mark.location() == null || mark.location().isBlank()) continue;
            String label = mark.label() == null || mark.label().isBlank() ? "chart" : unescapeHtml(mark.label());
            String instruction = mark.instruction() == null ? "" : unescapeHtml(mark.instruction().trim());
            // Neutralise entity names so the title's SUBJECT ("sector", "ownership") drives the match,
            // not the company/fund name (which would dominate the embedding similarity).
            String query = stripEntityNames(label + " " + instruction, extracted);
            List<DataPoint> data = resolveDataset(label, query, datasets);
            if (data == null || data.isEmpty()) {
                unfilledLabels.add(label);
                contentByLocation.putIfAbsent(mark.location(), SlotValueFormatter.GAP_PLACEHOLDER);
                continue;
            }
            String kind = normalizeChartKind(mark.chartKind());
            chartPlacements.add(new ChartPlacement(mark.location(), kind, mark.box(), data));
            chartSeries.add(new ChartSeries(mark.location(), kind,
                    data.stream().map(DataPoint::label).toList(),
                    data.stream().map(DataPoint::value).toList()));
        }
        if (!chartPlacements.isEmpty()) {
            log.info("Resolved {} chart(s) from grounded datasets", chartPlacements.size());
        }

        if (!unfilledLabels.isEmpty()) {
            log.info("Unfilled marks ({}): {}", unfilledLabels.size(), unfilledLabels);
        }

        byte[] filled = parser.writeBack(bytes, contentByLocation);
        filled = parser.writeCharts(filled, chartPlacements);
        // Faithful preview: render the ACTUAL filled deck to per-slide images (LibreOffice → PDF → PNG),
        // the same pipeline the mark step uses. The HTML reconstruction stays as a fallback for when
        // rendering is unavailable (empty list → frontend uses slidesHtml).
        List<String> slideImages = renderService.renderPageImages(filled, file.getOriginalFilename());
        String slidesHtml = parser.renderSlidesHtml(filled);
        return FillTemplateResponseDto.filled(filled, slidesHtml, slideImages,
                parser.outputContentType(), parser.outputExtension(),
                new ArrayList<>(unfilledLabels), chartSeries, java.util.Arrays.asList(markValues));
    }

    /** True when a mark carries a usable resolved value from a prior fill (reuse it; don't recompute). */
    private static boolean hasCachedValue(TemplateMark mark) {
        return mark.cachedValue() != null && !mark.cachedValue().isBlank();
    }

    // -------------------------------------------------------------------------
    // Phase 2 (chat edit) — natural-language edits to the already-filled report
    // -------------------------------------------------------------------------

    private static final String EDIT_SYSTEM_PROMPT = """
/no_think
You apply a user's edit request to the boxes of an already-filled report.

You are given the numbered BOXES (each with its current value) and the USER REQUEST. For every box the
request changes, output one edit:
- "box": the box NUMBER. Use ONLY numbers from the list; never invent one.
- "mode": "REPLACE" when the user dictates the exact text to put in the box (e.g. "set X to ...",
  "replace section Y with ..."). "REGENERATE" when the user asks to reword/shorten/expand it or to pull
  different or updated data.
- "text": for REPLACE, the exact text to place in the box. For REGENERATE, a short instruction saying
  what to do (e.g. "shorten to two sentences", "use the full business description").

Only include boxes the request clearly refers to. If nothing clearly matches, return an empty list.
Output ONLY JSON, no preamble:
{"edits":[{"box":3,"mode":"REGENERATE","text":"shorten to two sentences"}]}
""";

    /** One interpreted edit: which numbered box, how to change it, and the payload text/instruction. */
    private record EditOp(int box, String mode, String text) {}

    @Override
    public FillTemplateResponseDto editTemplate(MultipartFile file, String subject,
                                                List<TemplateMark> marks, String prompt) {
        try {
            resolveParser(file.getOriginalFilename());
        } catch (AiServiceException e) {
            return FillTemplateResponseDto.message(e.getMessage());
        }
        if (marks == null || marks.isEmpty()) {
            return FillTemplateResponseDto.message("Fill the template first, then ask me to change something.");
        }
        if (prompt == null || prompt.isBlank()) {
            return FillTemplateResponseDto.message("Tell me what to change, e.g. \"shorten the Investment thesis\".");
        }

        // The text boxes the user can edit, numbered as shown to the model.
        List<TemplateMark> editable = new ArrayList<>();
        for (TemplateMark m : marks) {
            if (!isChartMark(m) && m.location() != null && !m.location().isBlank()) editable.add(m);
        }
        List<EditOp> ops = interpretEdit(prompt, editable);
        if (ops.isEmpty()) {
            return FillTemplateResponseDto.message(
                    "I couldn't tell which section to change — try naming it, e.g. \"set Deal overseer to "
                            + "Jane Doe\" or \"shorten the Investment thesis\".");
        }

        // Apply each edit to its box: REPLACE overrides the text verbatim (reused as cached); REGENERATE
        // re-instructs the box and clears its cache so the fill re-resolves it from data.
        Map<Integer, TemplateMark> mutations = new HashMap<>();
        List<String> changed = new ArrayList<>();
        for (EditOp op : ops) {
            if (op.box() < 1 || op.box() > editable.size()) continue;
            TemplateMark t = editable.get(op.box() - 1);
            TemplateMark m = "REPLACE".equalsIgnoreCase(op.mode())
                    ? new TemplateMark(t.location(), t.group(), t.label(), t.type(), t.instruction(),
                            t.capacityChars(), t.box(), t.chartKind(), op.text())
                    : new TemplateMark(t.location(), t.group(), t.label(), t.type(), op.text(),
                            t.capacityChars(), t.box(), t.chartKind(), null);
            mutations.put(op.box() - 1, m);
            changed.add(unescapeHtml(t.label() == null ? "section" : t.label()));
        }
        if (mutations.isEmpty()) {
            return FillTemplateResponseDto.message("I couldn't apply that change. Please try rephrasing.");
        }

        // Rebuild the full marks list (same order), swapping in the mutated boxes. Untouched boxes keep
        // their cachedValue, so the re-fill regenerates ONLY what changed.
        List<TemplateMark> updated = new ArrayList<>(marks.size());
        int ei = 0;
        for (TemplateMark m : marks) {
            boolean isEditable = !isChartMark(m) && m.location() != null && !m.location().isBlank();
            updated.add(isEditable ? mutations.getOrDefault(ei++, m) : m);
        }
        log.info("Chat edit '{}' → {} box(es) changed: {}", prompt, mutations.size(), changed);

        FillTemplateResponseDto result = fillTemplate(file, subject, updated);
        if (!"FILLED".equals(result.kind())) return result;
        List<String> distinct = changed.stream().distinct().toList();
        return result.withReply("Updated " + String.join(", ", distinct) + ".");
    }

    /** Maps a chat edit request to per-box operations via one small JSON call; empty when nothing matches. */
    private List<EditOp> interpretEdit(String prompt, List<TemplateMark> editable) {
        List<EditOp> ops = new ArrayList<>();
        if (editable.isEmpty()) return ops;
        StringBuilder user = new StringBuilder("CURRENT REPORT BOXES:\n");
        for (int i = 0; i < editable.size(); i++) {
            String label = unescapeHtml(editable.get(i).label() == null ? "section" : editable.get(i).label());
            String val = editable.get(i).cachedValue();
            user.append(i + 1).append(". ").append(label);
            if (val != null && !val.isBlank()) {
                String v = val.length() > 120 ? val.substring(0, 120) + "…" : val;
                user.append(" = ").append(v.replace('\n', ' '));
            }
            user.append('\n');
        }
        user.append("\nUSER REQUEST: ").append(prompt).append('\n');
        try {
            String raw = simpleChatClient.prompt()
                    .system(EDIT_SYSTEM_PROMPT)
                    .user(user.toString())
                    .call()
                    .content();
            Map<String, Object> map = promptBuilderService.parseJsonToMap(promptBuilderService.extractJsonObject(raw));
            if (map.get("edits") instanceof List<?> list) {
                for (Object item : list) {
                    if (!(item instanceof Map<?, ?> m)) continue;
                    Integer box = asInt(m.get("box"));
                    String text = str(m.get("text"), "");
                    if (box == null || text.isBlank()) continue;
                    String mode = "REPLACE".equalsIgnoreCase(str(m.get("mode"), "")) ? "REPLACE" : "REGENERATE";
                    ops.add(new EditOp(box, mode, text));
                }
            }
        } catch (Exception e) {
            log.warn("Edit interpret call failed for '{}': {}", prompt, e.getMessage());
        }
        return ops;
    }

    /** True when the user flipped this mark to a chart in the confirm step. */
    private static boolean isChartMark(TemplateMark mark) {
        String k = mark.chartKind();
        return k != null && !k.isBlank()
                && !"NONE".equalsIgnoreCase(k.trim()) && !"TEXT".equalsIgnoreCase(k.trim());
    }

    /** Canonical chart kind — PIE or BAR; anything blank/unknown defaults to PIE. */
    private static String normalizeChartKind(String kind) {
        if (kind == null || kind.isBlank()) return "PIE";
        String k = kind.trim().toUpperCase();
        return k.equals("BAR") ? "BAR" : "PIE";
    }

    /** Min cosine similarity to accept a chart title → dataset match (datasets are few and distinct). */
    private static final double DATASET_EMBED_MIN_SIM = 0.50;

    /**
     * Matches a CHART section title to ONE grounded dataset, template-agnostically — the chart analogue
     * of how flat facts resolve. Exact/substring on the normalised name first (precise & cheap); then
     * the embedding ranker picks the closest dataset by MEANING, so "Ownership", "Cap table" or
     * "Geographic split" resolve to the right series without sharing a literal word. The model never
     * produces the numbers — code built every series; the title only selects which one. No confident
     * match → null (no chart, "—"): a wrong chart is worse than a blank section.
     */
    private List<DataPoint> resolveDataset(String label, String query, Map<String, List<DataPoint>> datasets) {
        if (datasets.isEmpty()) return null;
        String want = normKey(label);
        for (Map.Entry<String, List<DataPoint>> e : datasets.entrySet()) {
            String k = normKey(e.getKey());
            if (k.equals(want)
                    || (k.length() >= 5 && want.length() >= 5 && (k.contains(want) || want.contains(k)))) {
                return e.getValue();
            }
        }
        EmbeddingModel embedder = embeddingModelProvider.getIfAvailable();
        if (embedder != null) {
            try {
                List<String> names = new ArrayList<>(datasets.keySet());
                List<String> texts = new ArrayList<>(names.size() + 1);
                texts.add(query);
                texts.addAll(names);
                List<float[]> vectors = embedder.embed(texts);
                float[] q = vectors.get(0);
                double bestSim = -1;
                String best = null;
                for (int i = 0; i < names.size(); i++) {
                    double sim = cosine(q, vectors.get(i + 1));
                    if (sim > bestSim) {
                        bestSim = sim;
                        best = names.get(i);
                    }
                }
                if (best != null && bestSim >= DATASET_EMBED_MIN_SIM) {
                    log.info("Chart dataset match: field '{}' <- dataset '{}' (sim {})",
                            label, best, String.format("%.2f", bestSim));
                    return datasets.get(best);
                }
                // nothing close enough — fall through to the lexical word-share guard below
            } catch (Exception e) {
                log.warn("Chart dataset embedding match failed for '{}': {}", label, e.getMessage());
            }
        }
        // Lexical word-share fallback (embeddings absent, errored, or below threshold).
        for (Map.Entry<String, List<DataPoint>> e : datasets.entrySet()) {
            if (plausibleKeyPick(e.getKey(), query)) return e.getValue();
        }
        return null;
    }

    /** Stable content signature so identical marks collapse to one resolution slot. */
    private String signatureOf(String label, String type, String instruction) {
        return (label == null ? "" : label.trim().toLowerCase()) + ' '
                + (type == null ? "" : type.trim().toUpperCase()) + ' '
                + (instruction == null ? "" : instruction.trim().toLowerCase());
    }

    /**
     * Recovers the subject's company when the LLM extractor returned none. The 4B classifier is
     * unstable on identical input; with no company the deterministic fact resolver is skipped and
     * the fill collapses to the agent path (blank DEAL data, GENERAL hallucinations). We match the
     * subject text against real company names — the named fund's portfolio companies first (the
     * in-portfolio case), then a name search — so the recovered value is always a real entity,
     * never a guessed token.
     */
    private ExtractedEntities recoverCompany(ExtractedEntities extracted, String subject) {
        if (extracted == null || subject == null || subject.isBlank()) return extracted;
        if (extracted.companies() != null && !extracted.companies().isEmpty()) return extracted;

        String found = companyInSubject(firstFund(extracted), subject.toLowerCase());
        if (found == null) return extracted;
        log.info("Entity extractor returned no company; recovered '{}' from the subject deterministically", found);
        return extracted.withCompanies(List.of(found));
    }

    /**
     * Recovers the subject's fund when the LLM extractor returned none (same 4B instability as the
     * company case — it sometimes labels the request OUT_OF_SCOPE and returns empty arrays). Without
     * the fund the deal can't be resolved by convention, so deal narratives, investment numbers and
     * fund-scoped chart datasets all vanish. We match the subject text against the real fund-name
     * catalog (longest match wins, so a short name can't shadow a longer one), never a guess.
     */
    private ExtractedEntities recoverFund(ExtractedEntities extracted, String subject) {
        if (extracted == null || subject == null || subject.isBlank()) return extracted;
        if (extracted.funds() != null && !extracted.funds().isEmpty()) return extracted;

        String found = fundInSubject(subject.toLowerCase());
        if (found == null) return extracted;
        log.info("Entity extractor returned no fund; recovered '{}' from the subject deterministically", found);
        return extracted.withFunds(List.of(found));
    }

    /** The longest known fund name that occurs in the already-lowercased subject, or null. */
    private String fundInSubject(String lowerSubject) {
        String best = null;
        try {
            List<String> names = fundSearchTool.getFundNames();
            if (names != null) {
                for (String name : names) {
                    if (mentioned(name, lowerSubject) && (best == null || name.length() > best.length())) {
                        best = name.trim();
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Fund recovery via catalog failed: {}", e.toString());
        }
        return best;
    }

    /** The first known company name that appears in the subject — fund portfolio first, then name search. */
    private String companyInSubject(String fund, String lowerSubject) {
        if (fund != null && !fund.isBlank()) {
            try {
                var wrapper = fundTool.getFundPortfolio(fund);
                List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
                if (rows != null) {
                    for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                        if (mentioned(r.getCompanyName(), lowerSubject)) return r.getCompanyName().trim();
                    }
                }
            } catch (Exception e) {
                log.debug("Company recovery via fund portfolio failed for {}: {}", fund, e.toString());
            }
        }
        // Fallback: scan distinctive subject words against the company catalog.
        for (String token : lowerSubject.split("\\s+")) {
            String t = token.replaceAll("[^a-z0-9]", "");
            if (t.length() < 4) continue;
            String match = safeList(() -> companyTool.searchByName(t)).stream()
                    .map(CompanyAgentDto::getName)
                    .filter(n -> mentioned(n, lowerSubject))
                    .findFirst().orElse(null);
            if (match != null) return match.trim();
        }
        return null;
    }

    /** True when a (≥3-char) company name occurs in the already-lowercased subject. */
    private static boolean mentioned(String name, String lowerSubject) {
        if (name == null) return false;
        String n = name.trim().toLowerCase();
        return n.length() >= 3 && lowerSubject.contains(n);
    }

    // -------------------------------------------------------------------------
    // Shared helpers
    // -------------------------------------------------------------------------

    private TemplateParser resolveParser(String filename) {
        if (filename == null) {
            throw new AiServiceException("Could not determine the file type. Please upload a .pptx or .docx file.");
        }
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pptx")) return new PptxTemplateParser();
        if (lower.endsWith(".docx")) return new DocxTemplateParser();
        if (lower.endsWith(".pdf")) {
            throw new AiServiceException(
                    "PDF templates are not supported. Please upload the original .pptx or .docx source file.");
        }
        throw new AiServiceException("Unsupported file format. Please upload a .pptx or .docx template.");
    }

    private byte[] readBytes(MultipartFile file, String errorMessage) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            log.error("Failed to read uploaded template file", e);
            throw new AiServiceException(errorMessage, e);
        }
    }

    /**
     * Runs the snapshot gather in its OWN transaction. Some agent tools mark the active transaction
     * rollback-only when they fail internally (e.g. the fund-investors resolver NPE); the gather
     * only READS, so the rollback itself is harmless — but without isolation that mark poisons the
     * request-level transaction and the whole request dies at commit with UnexpectedRollbackException
     * AFTER the fill has succeeded. The gathered facts live in memory and survive the rollback;
     * a dirty commit is logged and swallowed.
     */
    private Map<String, Map<String, String>> gatherSnapshotsIsolated(
            ExtractedEntities extracted, Map<String, List<DataPoint>> datasets) {
        java.util.concurrent.atomic.AtomicReference<Map<String, Map<String, String>>> result =
                new java.util.concurrent.atomic.AtomicReference<>(new LinkedHashMap<>());
        try {
            gatherTransaction.executeWithoutResult(status -> result.set(gatherSnapshots(extracted, datasets)));
        } catch (Exception e) {
            log.warn("Snapshot gather transaction did not commit cleanly ({}) — keeping the in-memory facts",
                    e.toString());
        }
        return result.get();
    }

    /**
     * STAGE 1 grounding: builds a deterministic {@code {label: value}} snapshot of the entities in
     * scope by calling the domain services in code (never via the model). It is keyed by the data the
     * entity actually HAS — not by the template's labels — so STAGE 2 generalises across templates.
     * Only non-blank facts are kept.
     *
     * <p>Today it gathers the company plus its in-portfolio deal (profile, investment numbers, deal
     * narratives, value-creation actions). Other entity types (fund-only, portfolio, investor,
     * committee) plug in here as additional gather branches that add to the same map — the STAGE 2
     * resolver below does not change.
     */
    private Map<String, Map<String, String>> gatherSnapshots(
            ExtractedEntities extracted, Map<String, List<DataPoint>> datasets) {
        Map<String, Map<String, String>> byRole = new LinkedHashMap<>();
        if (extracted == null) return byRole;
        // Insertion order IS priority: the first role present is the subject's primary anchor
        // (the route fallback for marks with no entity signal) — company first, as before.
        if (notEmpty(extracted.companies())) {
            byRole.put(ROLE_COMPANY, gatherCompany(extracted.companies().get(0), extracted, datasets));
        }
        if (notEmpty(extracted.funds())) {
            byRole.put(ROLE_FUND, gatherFund(extracted.funds().get(0), datasets));
        }
        if (notEmpty(extracted.deals())) {
            byRole.put(ROLE_DEAL, gatherDeal(extracted.deals().get(0)));
        }
        if (notEmpty(extracted.investors())) {
            byRole.put(ROLE_INVESTOR, gatherInvestor(extracted.investors().get(0)));
        }
        if (notEmpty(extracted.committees())) {
            byRole.put(ROLE_COMMITTEE, gatherCommittee(extracted.committees().get(0)));
        }
        return byRole;
    }

    private static boolean notEmpty(List<String> names) {
        return names != null && !names.isEmpty();
    }

    // -------------------------------------------------------------------------
    // Mark → entity routing
    // -------------------------------------------------------------------------

    private static final String ROLE_COMPANY = "company";
    private static final String ROLE_FUND = "fund";
    private static final String ROLE_DEAL = "deal";
    private static final String ROLE_INVESTOR = "investor";
    private static final String ROLE_COMMITTEE = "committee";

    /** Generic words that tie a mark to an entity role even when no entity is named. */
    private static final Map<String, List<String>> ROLE_WORDS = Map.of(
            ROLE_COMPANY, List.of("company"),
            ROLE_FUND, List.of("fund"),
            ROLE_DEAL, List.of("deal", "transaction"),
            ROLE_INVESTOR, List.of("investor", "lp"),
            ROLE_COMMITTEE, List.of("committee"));

    /**
     * Routes a mark to the entity it is ABOUT, deterministically, by scoring whole-word mentions
     * in the mark's label and instruction. Role words ("fund", "company") count DOUBLE the entity
     * names: a generic role word says what the field is about, while a name is often a mere
     * qualifier ("the vintage year of the fund holding Copie Conforme" → fund 2, company 1).
     * Highest score wins; ties — including no signal at all — fall back to the subject's primary
     * anchor, which is exactly the old single-entity behaviour, so single-entity prompts are
     * unchanged. Verified 21/21 against the marks the marking model actually produces.
     */
    private String routeMark(String context, ExtractedEntities extracted,
                             Map<String, Map<String, String>> snapshots, String primaryRole) {
        if (snapshots.size() <= 1) return primaryRole;
        String text = context == null ? "" : context;
        String label = labelOf(text);
        String best = primaryRole;
        int bestScore = 0;
        for (String role : snapshots.keySet()) {
            int score = 0;
            for (String word : ROLE_WORDS.getOrDefault(role, List.of())) {
                score += 2 * countMentions(text, word);
            }
            for (String name : entityNames(extracted, role)) {
                if (name != null && !name.isBlank()) score += countMentions(text, name);
            }
            // Content signal: nudge toward the entity whose OWN keys answer the field's LABEL. The
            // label is the clean field name; the instruction carries "…for fund X" boilerplate that
            // biases every field toward the fund. Keying off the label routes "Business & Activity"
            // to the company that has a "Business description", not the fund whose generically-swept
            // "Description" blurb merely shares the instruction's word "description".
            if (labelAnswerable(label, snapshots.get(role))) score += 2;
            if (score > bestScore) {
                bestScore = score;
                best = role;
            }
        }
        return best;
    }

    /**
     * True when at least one of this entity's OWN keys lexically answers the field's LABEL — a
     * content-based routing signal that ignores the instruction's "…for fund X" boilerplate, so a
     * company-subject field ("Business & Activity") is not dragged onto the fund by its context clause.
     */
    private static boolean labelAnswerable(String label, Map<String, String> snapshot) {
        if (snapshot == null || label == null || label.isBlank()) return false;
        for (Map.Entry<String, String> e : snapshot.entrySet()) {
            if (e.getValue() == null || e.getValue().isBlank()) continue;
            if (plausibleKeyPick(e.getKey(), label)) return true;
        }
        return false;
    }

    /**
     * Direct lexical resolution across snapshots: the routed entity's snapshot is tried first; when
     * it has no valid match, a key found in EXACTLY ONE other snapshot is accepted too. The phrasing
     * signal that routing relies on varies run to run (the marking model writes "the hurdle rate for
     * <company>" one time and "...of the fund holding <company>" the next) — but a label that names
     * a fact only ONE gathered entity has is unambiguous by content. A label matching in several
     * snapshots stays with the routed role's (non-)match: never guess between entities.
     */
    private String resolveDirect(String label, String type, String routedRole,
                                 Map<String, Map<String, String>> snapshots) {
        String direct = validDirect(label, type, snapshots.getOrDefault(routedRole, Map.of()));
        if (direct != null) return direct;
        String found = null;
        int hits = 0;
        for (Map.Entry<String, Map<String, String>> entry : snapshots.entrySet()) {
            if (entry.getKey().equals(routedRole)) continue;
            String v = validDirect(label, type, entry.getValue());
            if (v != null) {
                hits++;
                found = v;
            }
        }
        return hits == 1 ? found : null;
    }

    /**
     * Resolves a narrative mark within ONE snapshot: embedding rank (or the weak-LLM key pick when
     * embeddings are down) then the lexical word-share net. Returns "" when nothing in this snapshot
     * answers the field. Used per-snapshot so a misrouted mark can be retried against the others.
     */
    private String resolveNarrative(TemplateSlot slot, String label, Map<String, String> snapshot,
                                    ExtractedEntities extracted, boolean embeddingsOn) {
        if (snapshot == null || snapshot.isEmpty()) return "";
        String v = embeddingsOn
                ? resolveByEmbedding(slot, label, stripEntityNames(slot.context(), extracted), snapshot)
                : resolveByKeySelection(slot, label, snapshot);
        if (v.isBlank()) v = lexicalKeyMatch(slot, label, snapshot);
        return v == null ? "" : v;
    }

    /** Snapshots to retry a narrative mark against when the routed one is empty — primary first, routed excluded. */
    private static List<String> snapshotSearchOrder(String routed, String primaryRole, Set<String> roles) {
        List<String> order = new ArrayList<>();
        if (!primaryRole.equals(routed) && roles.contains(primaryRole)) order.add(primaryRole);
        for (String r : roles) {
            if (!r.equals(routed) && !r.equals(primaryRole)) order.add(r);
        }
        return order;
    }

    /** A direct lexical match from one snapshot, with the atomic length sanity check applied. */
    private String validDirect(String label, String type, Map<String, String> snapshot) {
        String v = matchSnapshotKey(label, snapshot);
        if (v != null && isAtomic(type) && v.length() > MAX_ATOMIC_VALUE_CHARS) {
            // A paragraph can never be the value of a date/number/currency line — the match was
            // a naming collision (e.g. "Reporting Period" ⊂ "Reporting period comments").
            log.info("Rejected over-long match for atomic field '{}' ({} chars)", label, v.length());
            return null;
        }
        return v;
    }

    private static int countMentions(String text, String token) {
        Matcher m = Pattern.compile("(?i)\\b" + Pattern.quote(token) + "\\b").matcher(text);
        int n = 0;
        while (m.find()) n++;
        return n;
    }

    private static List<String> entityNames(ExtractedEntities extracted, String role) {
        if (extracted == null) return List.of();
        List<String> names = switch (role) {
            case ROLE_COMPANY -> extracted.companies();
            case ROLE_FUND -> extracted.funds();
            case ROLE_DEAL -> extracted.deals();
            case ROLE_INVESTOR -> extracted.investors();
            case ROLE_COMMITTEE -> extracted.committees();
            default -> null;
        };
        return names == null ? List.of() : names;
    }

    /** Dataset key for the shareholder → ownership-% series a chart mark resolves against. */
    private static final String DATASET_SHAREHOLDING = "Shareholding structure";

    /** Gathers a company's profile plus its in-portfolio deal facts. */
    private Map<String, String> gatherCompany(String requested, ExtractedEntities extracted,
                                              Map<String, List<DataPoint>> datasets) {
        Map<String, String> facts = new LinkedHashMap<>();

        String name = requested, country = null, year = null, sector = null, stage = null,
                employees = null, entrepreneurs = null, companyCurrency = null, website = null;
        CompanyAgentDto dto = null;
        try {
            dto = firstContent(companyTool.getCompanyDetails(requested));
            if (dto != null) {
                name = firstNonBlank(dto.getName(), requested);
                country = dto.getFullAddress() == null ? null : dto.getFullAddress().getCountry();
                year = yearOf(dto.getDateOfStartOfActivity());
                sector = sectorOf(dto);
                stage = humanizeEnum(firstNonBlank(dto.getDynamicStatus(), dto.getStatus()));
                employees = dto.getNumberOfEmployees() == null ? null : String.valueOf(dto.getNumberOfEmployees());
                entrepreneurs = ownersOf(dto);
                companyCurrency = dto.getCurrency();
                website = dto.getWebsite();
            }
        } catch (Exception e) {
            log.debug("getCompanyDetails failed for {}: {}", requested, e.toString());
        }

        // Financial highlights — common in company-profile templates (revenue, EBITDA, …). Amounts are
        // in the company's reporting currency; board seats is a plain count.
        CompanyAgentFinancialHighlights fin = null;
        try {
            fin = firstContent(companyTool.getCompanyFinancials(requested));
            if (fin != null) {
                put(facts, "Revenue", formatMoney(fin.getRevenue(), companyCurrency));
                put(facts, "Turnover", formatMoney(fin.getTurnover(), companyCurrency));
                put(facts, "EBITDA", formatMoney(fin.getEbitda(), companyCurrency));
                put(facts, "Net income", formatMoney(fin.getNetIncome(), companyCurrency));
                put(facts, "Total assets", formatMoney(fin.getTotalAssets(), companyCurrency));
                put(facts, "Net debt", formatMoney(fin.getNetDebt(), companyCurrency));
                put(facts, "Equity", formatMoney(fin.getEquity(), companyCurrency));
                put(facts, "Net equity", formatMoney(fin.getNetEquity(), companyCurrency));
                put(facts, "Number of board seats",
                        fin.getNumberOfBoardSeats() == null ? null : trimDecimal(fin.getNumberOfBoardSeats()));
            }
        } catch (Exception e) {
            log.debug("getCompanyFinancials failed for {}: {}", requested, e.toString());
        }

        // Authoritative in-portfolio numbers from the fund's portfolio row (deterministic, exact match).
        String totalInvestment = null, currency = null, business = null, yearInvested = null,
                investmentDate = null, percentOwnership = null;
        DealPortfolioWithPerformanceSimulationDto row = portfolioRow(firstFund(extracted), requested);
        if (row != null) {
            currency = currencyOf(row);
            totalInvestment = totalInvestmentOf(row, currency);
            business = stripHtml(firstNonBlank(row.getBusinessDescription(), row.getCompanyDescription()));
            if (blank(country) && row.getCountry() != null) {
                country = firstNonBlank(row.getCountry().getName(), row.getCountry().getCountry());
            }
            if (blank(sector)) sector = gicsName(row);
            if (row.getPortfolioSimulation() != null) {
                // "Year of investment" fields want the year; the full date stays available
                // under its own key for templates that ask for an investment date.
                yearInvested = epochYear(row.getPortfolioSimulation().getFirstInvestmentDate());
                investmentDate = epochDate(row.getPortfolioSimulation().getFirstInvestmentDate());
                percentOwnership = percentOf(row.getPortfolioSimulation().getHeld());
            }
        }

        // The agent DTO drops the address country (it maps the usually-null genericName),
        // so recover it from the company entity's address through our own repositories.
        if (blank(country)) country = companyCountry(name);
        // The portfolio row's business description is intermittent; fall back to the company entity's
        // own field directly (deterministic), so "Business & Activity" reliably has a key to match.
        if (blank(business)) business = companyBusinessDescription(name);

        String dealName = firstDealName(requested);
        // The in-portfolio name list misses pipeline deals; their deal (and its narratives) still
        // exists, named by the Company_Fund convention — so try that before giving up.
        if (dealName == null) dealName = dealNameByConvention(name, firstFund(extracted));
        // The convention needs the EXACT fund accent, but the weak model mangles it ("Alzà"→"Alzá"),
        // which silently drops every deal narrative. The portfolio row was matched accent-tolerantly,
        // so its deal id is authoritative — rebuild the canonical name from it.
        if (dealName == null && row != null && row.getId() != null) {
            dealName = canonicalDealName(row.getId());
        }
        // Chart dataset (deterministic): the company's shareholder → ownership-% breakdown.
        List<DataPoint> shareholding = gatherShareholding(name);
        if (!shareholding.isEmpty()) datasets.put(DATASET_SHAREHOLDING, shareholding);
        String[] actions = resolveActions(dealName);
        Map<String, String> dn = dealNarratives(dealName);   // thesis, I&P value add, comments, officers, …
        String overseer = dealOverseer(dealName);
        // Entrepreneurs box wants the people narrative (founder/officer bios), richer than owner names.
        String entrepreneursFact = firstNonBlank(dn.get("Officers and directors"), entrepreneurs);

        log.info("Gathered company snapshot for '{}': dealName={}, dealNarratives={}, overseer={}, percentOwnership={}",
                requested, dealName, dn.size(), overseer != null, percentOwnership);

        put(facts, "Company name", name);
        put(facts, "Year of investment", yearInvested);
        put(facts, "Investment date", investmentDate);
        put(facts, "Country of incorporation", country);
        // Plain alias so country-flavoured labels ("Country Allocation", "Country") still match.
        put(facts, "Country", country);
        put(facts, "Year founded", year);
        put(facts, "Sector", sector);
        put(facts, "Development stage", stage);
        put(facts, "Number of FT employees", employees);
        // Plain alias so headcount-flavoured labels ("No. of Employees", "Headcount" won't, but
        // any label containing "employees" will) still match this atomic fact.
        put(facts, "Employees", employees);
        put(facts, "Website", website);
        put(facts, "Percentage ownership", percentOwnership);
        put(facts, "Deal overseer", overseer);
        put(facts, "Total investment", totalInvestment);
        put(facts, "Investment currency", currency);
        put(facts, "Business description", business);
        put(facts, "Entrepreneurs", entrepreneursFact);
        put(facts, "Implemented actions", actions[0]);
        put(facts, "Actions in progress", actions[1]);
        // Deal free-text narratives (verbatim, HTML-stripped): investment thesis, I&P value add,
        // use of funds, identified risks, sought transaction, KPIs, officers, reporting period comments.
        facts.putAll(dn);
        // Generic sweep LAST: everything else these DTOs carry becomes a fact too, so coverage
        // is bounded by what the system tracks — the curated keys above keep their formatting.
        addBeanFacts(facts, dto);
        addBeanFacts(facts, fin);
        addBeanFacts(facts, row);
        return facts;
    }

    /**
     * Builds the company's shareholder → ownership-% dataset in code (never via the model), keeping
     * only named holders with a positive stake. Reads the company entity's shareholdings DIRECTLY via
     * our own repository rather than the portfolio tool: {@code getPortfolioDealShareholding} gates on
     * {@code isActivePortfolioDeal} (deal workflow status "In Portfolio"), which excludes pipeline
     * deals and anything without a lifecycle — so the chart would silently get nothing. The company's
     * {@code shareholdings} are the same {@code (shareholder, hold%)} rows, ungated. Empty list when
     * there are none, which is the grounding gate: no data → no chart.
     */
    private List<DataPoint> gatherShareholding(String companyName) {
        List<DataPoint> points = new ArrayList<>();
        if (blank(companyName)) return points;
        try {
            com.africinvest.erp.domain.company.Company company =
                    companyRepository.findByName(companyName.trim()).stream()
                            .filter(c -> c.getShareholdings() != null && !c.getShareholdings().isEmpty())
                            .findFirst().orElse(null);
            if (company != null) {
                for (com.africinvest.erp.domain.shareholding.Shareholding sh : company.getShareholdings()) {
                    String name = sh.getShareholder() == null ? null : sh.getShareholder().getName();
                    Double hold = sh.getHold();
                    if (name != null && !name.isBlank() && hold != null && hold > 0) {
                        points.add(new DataPoint(name.trim(), hold));
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Shareholding gather failed for {}: {}", companyName, e.toString());
        }
        log.info("Gathered {} shareholding data point(s) for company '{}'", points.size(), companyName);
        return points;
    }

    /**
     * Builds every chart series the fund's portfolio supports, in code: a breakdown by sector and by
     * geography (company counts), plus investment-by-company where amounts exist. These are named by
     * what they ARE (not by any template's wording), so a CHART section resolves to one by title via
     * the embedding matcher. Each is registered only when it has ≥2 points — a one-slice chart is noise.
     */
    private void buildPortfolioSeries(List<DealPortfolioWithPerformanceSimulationDto> rows,
                                      Map<String, List<DataPoint>> datasets) {
        if (rows == null || rows.isEmpty()) return;
        putSeries(datasets, "Sector allocation", countBy(rows, this::gicsName));
        putSeries(datasets, "Country allocation", countBy(rows,
                r -> r.getCountry() == null ? null : firstNonBlank(r.getCountry().getName(), r.getCountry().getCountry())));
        List<DataPoint> byCompany = new ArrayList<>();
        for (DealPortfolioWithPerformanceSimulationDto r : rows) {
            Double size = investmentSizeOf(r);
            if (r.getCompanyName() != null && !r.getCompanyName().isBlank() && size != null && size > 0) {
                byCompany.add(new DataPoint(r.getCompanyName().trim(), size));
            }
        }
        putSeries(datasets, "Investment by company", byCompany);
    }

    /** Groups rows by a key extractor and counts them → a (key, count) series; blank keys skipped. */
    private List<DataPoint> countBy(List<DealPortfolioWithPerformanceSimulationDto> rows,
                                    Function<DealPortfolioWithPerformanceSimulationDto, String> keyFn) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (DealPortfolioWithPerformanceSimulationDto r : rows) {
            String k = keyFn.apply(r);
            if (k == null || k.isBlank()) continue;
            counts.merge(k.trim(), 1, Integer::sum);
        }
        List<DataPoint> out = new ArrayList<>();
        counts.forEach((k, v) -> out.add(new DataPoint(k, v)));
        return out;
    }

    /** Registers a dataset only when it has enough points to be a meaningful chart (≥2). */
    private void putSeries(Map<String, List<DataPoint>> datasets, String name, List<DataPoint> series) {
        if (series != null && series.size() >= 2) datasets.put(name, series);
    }

    /** Raw first-investment amount of a portfolio row, or null when absent. */
    private Double investmentSizeOf(DealPortfolioWithPerformanceSimulationDto row) {
        if (row.getInvestmentEntities() == null || row.getInvestmentEntities().getFirstInvestment() == null) {
            return null;
        }
        return row.getInvestmentEntities().getFirstInvestment().getInvestmentSize();
    }

    /** Adds a fact to the snapshot only when it carries a real (non-blank) value. */
    private static void put(Map<String, String> facts, String label, String value) {
        if (value != null && !value.isBlank()) facts.put(label, value.trim());
    }

    // -------------------------------------------------------------------------
    // Generic fact sweep — the snapshot's coverage is bounded by what the system
    // TRACKS, not by a curated field list: every scalar a DTO carries becomes a
    // fact, keyed by its humanized field name. Curated facts are put FIRST and
    // win on collision, so their formatting (currency, dates) is preserved.
    // -------------------------------------------------------------------------

    /** Getter names that are technical plumbing, never report facts. */
    private static final Pattern TECHNICAL_FIELD = Pattern.compile(
            "(?i)^(id|class)$|Id$|^(audit|disabled|confidential|empty|active)");

    /** Sweeps every scalar getter of a DTO into the snapshot (nulls, blanks, technical skipped). */
    private void addBeanFacts(Map<String, String> facts, Object bean) {
        if (bean == null) return;
        for (java.lang.reflect.Method m : bean.getClass().getMethods()) {
            if (m.getParameterCount() != 0 || m.getDeclaringClass() == Object.class) continue;
            String name = m.getName();
            if (!name.startsWith("get") || name.length() <= 3) continue;
            String prop = name.substring(3);
            if (TECHNICAL_FIELD.matcher(prop).find()) continue;
            Object v;
            try {
                v = m.invoke(bean);
            } catch (Exception e) {
                continue;   // a getter that throws is not a fact
            }
            String text = scalarText(v);
            if (text == null || text.isBlank()) continue;
            String key = humanizeFieldName(prop);
            if (!hasKeyNorm(facts, key)) facts.put(key, text.trim());
        }
    }

    /** Renders a scalar getter value as fact text, or null when it isn't a scalar fact. */
    private String scalarText(Object v) {
        if (v instanceof String s) {
            String out = stripHtml(s);
            // UPPER_SNAKE strings are internal enum names — humanize, but spare codes like "EUR".
            if (out != null && out.matches("[A-Z0-9_]+") && (out.contains("_") || out.length() >= 6)) {
                out = humanizeEnum(out);
            }
            return out;
        }
        if (v instanceof Number n) {
            double d = n.doubleValue();
            return d == 0d ? null : trimDecimal(d);
        }
        if (v instanceof Enum<?> e) return humanizeEnum(e.name());
        if (v instanceof java.util.Date d) return fmtDate(d);
        if (v instanceof java.util.Collection<?> c) {
            List<String> items = c.stream()
                    .filter(o -> o instanceof String).map(o -> (String) o).toList();
            return items.isEmpty() ? null : joinCsv(items);
        }
        return null;   // nested objects/booleans are not flat facts
    }

    /** "numberOfEmployees" / "TotalDealSize" → "Number of employees" / "Total deal size". */
    private static String humanizeFieldName(String prop) {
        String spaced = prop
                .replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ")
                .replaceAll("(?<=[A-Z])(?=[A-Z][a-z])", " ")
                .toLowerCase();
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    /** True when the snapshot already holds this key under any normalization. */
    private static boolean hasKeyNorm(Map<String, String> facts, String key) {
        String want = normKey(key);
        return facts.keySet().stream().anyMatch(k -> normKey(k).equals(want));
    }

    /** Gathers a fund's profile (identity, legal, key terms) plus a portfolio summary. */
    private Map<String, String> gatherFund(String fund, Map<String, List<DataPoint>> datasets) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            var resp = fundTool.getFundDetails(fund);
            List<FundDetailsModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                FundDetailsModelDTO d = list.get(0);
                put(facts, "Fund name", firstNonBlank(d.getFundName(), fund));
                put(facts, "Fund type", d.getFundType());
                put(facts, "Fund status", d.getFundStatus());
                put(facts, "Currency", d.getCurrency());
                put(facts, "Inception date", fmtDate(d.getInceptionDate()));
                // PE-domain synonyms of fund facts (entity-derived, NOT template-derived): decks
                // and reports routinely use these names for the same facts.
                put(facts, "Vintage year", yearOfDate(d.getInceptionDate()));
                put(facts, "First closing date", fmtDate(d.getFirstClosingDate()));
                put(facts, "Fund term date", fmtDate(d.getFundTermDate()));
                put(facts, "Total commitment", formatMoney(d.getTotalCommitment(), d.getCurrency()));
                put(facts, "Fund size", formatMoney(d.getTotalCommitment(), d.getCurrency()));
                put(facts, "Region", joinCsv(d.getRegions()));
                put(facts, "Jurisdiction", d.getFundJuridiction());
                put(facts, "Domicile", d.getFundJuridiction());
                put(facts, "Legal form", firstNonBlank(d.getLegalForm(), d.getDescriptionLegalForm()));
                put(facts, "Legal structure", firstNonBlank(d.getLegalForm(), d.getDescriptionLegalForm()));
                put(facts, "Management company", joinCsv(d.getManagementCompanies()));
                put(facts, "Fund manager", joinCsv(d.getManagementCompanies()));
                put(facts, "Auditor", d.getAuditor());
                put(facts, "Administrator", d.getAdministrator());
                put(facts, "Hurdle rate", d.getHurdleRate());
                put(facts, "Carried interest", d.getCarriedInterestArrangement());
                addBeanFacts(facts, d);   // generic sweep: every other scalar this DTO carries
            }
        } catch (Exception e) {
            log.debug("getFundDetails failed for {}: {}", fund, e.toString());
        }
        // Portfolio summary — company names + count, for portfolio-style templates.
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows != null && !rows.isEmpty()) {
                List<String> names = rows.stream()
                        .map(DealPortfolioWithPerformanceSimulationDto::getCompanyName)
                        .filter(n -> n != null && !n.isBlank()).map(String::trim).distinct().toList();
                put(facts, "Number of portfolio companies", String.valueOf(names.size()));
                put(facts, "Portfolio companies", joinCsv(names));
                // Chart series the portfolio supports — built generically so any chartable section
                // (sector/geography/holding split) resolves to one by title, on any template.
                buildPortfolioSeries(rows, datasets);
            }
        } catch (Exception e) {
            log.debug("getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        // Investor (LP) summary — fund-scoped, for investor sections of a fund report.
        try {
            List<FundShareholdingInvestorVehicleDto> investors = fundTool.getFundInvestors(fund);
            if (investors != null && !investors.isEmpty()) {
                List<String> names = investors.stream()
                        .map(i -> i.getInvestorEntity() == null ? null : i.getInvestorEntity().getName())
                        .filter(n -> n != null && !n.isBlank()).map(String::trim).distinct().toList();
                put(facts, "Number of investors", String.valueOf(names.size()));
                put(facts, "Investors", joinCsv(names));
            }
        } catch (Exception e) {
            log.debug("getFundInvestors failed for {}: {}", fund, e.toString());
        }
        log.info("Gathered fund snapshot for '{}': {} facts", fund, facts.size());
        return facts;
    }

    /** Gathers a deal's profile (basics) plus its main-term narratives. */
    private Map<String, String> gatherDeal(String dealName) {
        Map<String, String> facts = new LinkedHashMap<>();
        // Recover the exact stored deal name if the model mangled its accent — every lookup below
        // matches by name and resolves exactly.
        dealName = canonicalizeDealName(dealName);
        try {
            var resp = dealTool.getDealDetails(dealName);
            List<DealDetailsModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                DealDetailsModelDTO d = list.get(0);
                put(facts, "Deal name", firstNonBlank(d.getName(), dealName));
                put(facts, "Company name", d.getCompany());
                put(facts, "Fund", d.getFund());
                put(facts, "Operation type", d.getOperationType());
                put(facts, "Investment type", d.getInvestmentType());
                put(facts, "Total deal size", formatMoney(d.getTotalDealSize(), d.getCurrency()));
                put(facts, "Currency", d.getCurrency());
                put(facts, "Deal status", d.getDealStatus());
                put(facts, "Office", d.getOffice());
                addBeanFacts(facts, d);   // generic sweep: every other scalar this DTO carries
            }
        } catch (Exception e) {
            log.debug("getDealDetails failed for {}: {}", dealName, e.toString());
        }
        // Narratives via the portfolio-style resolver (handles the Company_Fund name getDealDetails can't load).
        facts.putAll(dealNarratives(dealName));
        put(facts, "Deal overseer", dealOverseer(dealName));
        log.info("Gathered deal snapshot for '{}': {} facts", dealName, facts.size());
        return facts;
    }

    /** Gathers an investor (LP) profile plus its portfolio-performance overview. */
    private Map<String, String> gatherInvestor(String investorName) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            var resp = investorTool.getInvestorMain(investorName);
            List<InvestorMainModelDTO> list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty()) {
                InvestorMainModelDTO d = list.get(0);
                put(facts, "Investor name", firstNonBlank(d.getName(), investorName));
                put(facts, "Status", d.getStatus());
                put(facts, "Type", d.getInvestorType());
                put(facts, "Category", d.getInvestorCategory());
                put(facts, "AUM", formatMoney(d.getAum() == null ? null : d.getAum().doubleValue(), null));
                put(facts, "Establishment date", d.getEstablishmentDate());
                put(facts, "Website", d.getWebsite());
                put(facts, "Country", joinCsv(d.getCountries()));
                put(facts, "Placement agent", joinCsv(d.getPlacementAgent()));
                put(facts, "About", stripHtml(d.getAbout()));
                addBeanFacts(facts, d);   // generic sweep: every other scalar this DTO carries
            }
        } catch (Exception e) {
            log.debug("getInvestorMain failed for {}: {}", investorName, e.toString());
        }
        try {
            var resp = investorTool.getInvestorOverview(investorName);
            var list = resp == null ? null : resp.getContent();
            if (list != null && !list.isEmpty() && list.get(0) != null) {
                InvestorOverviewModelDTO o = list.get(0).getData();
                if (o != null) {
                    put(facts, "Committed", formatMoney(o.getCommitted(), null));
                    put(facts, "Paid-in", formatMoney(o.getPaidIn(), null));
                    put(facts, "Distributed", formatMoney(o.getDistributed(), null));
                    put(facts, "FMV", formatMoney(o.getFmvRemaining(), null));
                    put(facts, "Total invested", formatMoney(o.getTotalInvested(), null));
                    put(facts, "Realized proceeds", formatMoney(o.getRealizedProceeds(), null));
                    put(facts, "Gross multiple", multipleStr(o.getOverallGrossMultiple()));
                    put(facts, "Capital gain", formatMoney(o.getOverallCapitalGain(), null));
                    put(facts, "Number of companies",
                            o.getNbOfCompanies() == 0d ? null : trimDecimal(o.getNbOfCompanies()));
                    addBeanFacts(facts, o);   // generic sweep: every other scalar this DTO carries
                }
            }
        } catch (Exception e) {
            log.debug("getInvestorOverview failed for {}: {}", investorName, e.toString());
        }
        log.info("Gathered investor snapshot for '{}': {} facts", investorName, facts.size());
        return facts;
    }

    /**
     * Gathers a summary of committee meetings matching the named committee/type. Committee data is a
     * LIST of meetings, not a single profile, so this yields a count plus a short "type — date (deal)"
     * list — best-effort, since a committee isn't an entity with a flat profile.
     */
    private Map<String, String> gatherCommittee(String committee) {
        Map<String, String> facts = new LinkedHashMap<>();
        try {
            List<CommitteeMeetingMiniModelDTO> all = committeeTool.getAllCommitteeList();
            if (all != null && !all.isEmpty()) {
                String want = normKey(committee);
                List<CommitteeMeetingMiniModelDTO> matched = all.stream()
                        .filter(m -> want.isEmpty()
                                || normKey(m.getCommitteeType()).contains(want)
                                || normKey(m.getDealName()).contains(want)
                                || normKey(m.getFundName()).contains(want))
                        .toList();
                List<CommitteeMeetingMiniModelDTO> use = matched.isEmpty() ? all : matched;
                put(facts, "Committee", committee);
                put(facts, "Number of committee meetings", String.valueOf(use.size()));
                String lines = use.stream().limit(10)
                        .map(m -> {
                            String t = firstNonBlank(m.getCommitteeType(), "Meeting");
                            String d = m.getDate() == null || m.getDate().isBlank() ? "" : " — " + m.getDate();
                            String dl = m.getDealName() == null || m.getDealName().isBlank()
                                    ? "" : " (" + m.getDealName() + ")";
                            return t + d + dl;
                        })
                        .reduce((a, b) -> a + "\n" + b).orElse(null);
                put(facts, "Committee meetings", lines);
            }
        } catch (Exception e) {
            log.debug("getAllCommitteeList failed for {}: {}", committee, e.toString());
        }
        log.info("Gathered committee snapshot for '{}': {} facts", committee, facts.size());
        return facts;
    }

    /** Formats a multiple (e.g. 1.8 -> "1.8x"); null when zero. */
    private static String multipleStr(float m) {
        return m == 0f ? null : trimDecimal(m) + "x";
    }

    /** Formats a {@code java.util.Date} as dd/MM/yyyy, or null. */
    private static String fmtDate(java.util.Date d) {
        return d == null ? null : new java.text.SimpleDateFormat("dd/MM/yyyy").format(d);
    }

    /** The 4-digit year of a {@code java.util.Date}, or null. */
    private static String yearOfDate(java.util.Date d) {
        return d == null ? null : new java.text.SimpleDateFormat("yyyy").format(d);
    }

    /** Formats an amount with its currency (M/K-scaled), or null when zero/absent. */
    private String formatMoney(Double size, String currency) {
        if (size == null || size == 0d) return null;
        double a = Math.abs(size);
        String num = a >= 1_000_000 ? trimDecimal(size / 1_000_000) + "M"
                : a >= 1_000 ? trimDecimal(size / 1_000) + "K"
                : trimDecimal(size);
        return (currency != null && !currency.isBlank() ? currency + " " : "") + num;
    }

    /** Joins a collection of strings into a short, de-duplicated comma list (max 10), or null. */
    private static String joinCsv(java.util.Collection<String> items) {
        if (items == null) return null;
        return items.stream().filter(s -> s != null && !s.isBlank()).map(String::trim)
                .distinct().limit(10).reduce((a, b) -> a + ", " + b).orElse(null);
    }

    /** The field label — the slot context up to the " — instruction" tail. */
    private static String labelOf(String context) {
        if (context == null) return "";
        int i = context.indexOf(" — ");
        return (i >= 0 ? context.substring(0, i) : context).trim();
    }

    /**
     * Deterministic, label-agnostic match of a mark's label to a snapshot fact key. This is the
     * generalisation of the old hardcoded label whitelist: instead of {@code if label contains
     * "sector"}, it matches the label against WHATEVER keys the gather produced — so it works for any
     * template. Exact normalised match first, then a length-guarded substring match. Returns the
     * verbatim value, or null when there is no confident match (the mark then goes to the model).
     */
    private String matchSnapshotKey(String label, Map<String, String> snapshot) {
        String want = normKey(label);
        if (want.isEmpty()) return null;
        for (Map.Entry<String, String> e : snapshot.entrySet()) {
            if (normKey(e.getKey()).equals(want)) return e.getValue();
        }
        for (Map.Entry<String, String> e : snapshot.entrySet()) {
            String k = normKey(e.getKey());
            if (k.length() >= 5 && want.length() >= 5 && (k.contains(want) || want.contains(k))) {
                return e.getValue();
            }
        }
        return null;
    }

    /** Normalises a label/key for matching: HTML-entity-decoded, lower-cased, alphanumerics only. */
    private static String normKey(String s) {
        if (s == null) return "";
        return s.toLowerCase().replace("&amp;", "&").replaceAll("[^a-z0-9]", "");
    }

    /** Longest value an atomic field can hold — paragraphs in a date/number line are mismatches. */
    private static final int MAX_ATOMIC_VALUE_CHARS = 80;

    /** True for single-value field types — never free-written by the model (no fuzzy guessing). */
    private static boolean isAtomic(String type) {
        return TemplateSlot.TYPE_VALUE.equals(type)
                || TemplateSlot.TYPE_CURRENCY.equals(type)
                || TemplateSlot.TYPE_DATE.equals(type);
    }

    /**
     * The type a mark is actually resolved and formatted as. The weak marking model sometimes labels a
     * large paragraph box atomic (VALUE/CURRENCY/DATE) — e.g. an "I&P value add" or "Reporting period
     * comments" text box typed VALUE. An atomic field can hold at most {@link #MAX_ATOMIC_VALUE_CHARS},
     * so every real paragraph match is rejected and the box is left blank. A box big enough to be a
     * narrate-sized paragraph ({@link #NARRATE_MIN_CAPACITY}) is treated as PROSE regardless of the
     * declared atomic type; genuine atomic fields (date/number/currency) are always far smaller.
     */
    private static String effectiveType(TemplateMark mark) {
        if (isAtomic(mark.type()) && mark.capacityChars() >= NARRATE_MIN_CAPACITY) {
            return TemplateSlot.TYPE_PROSE;
        }
        return mark.type();
    }

    /** System prompt for Stage-2 fallback: pick the snapshot key that answers a field, or NONE. */
    private static final String KEY_SELECT_SYSTEM_PROMPT = """
/no_think
You match a report FIELD to the ONE data entry that answers it.

You are given a list of available data KEYS and one FIELD.
- Reply with the EXACT key text whose value is the answer for this field.
- Reply with NONE if no key holds the SAME information the field asks for. Do NOT guess a related,
  approximate, or merely similar key — when in doubt, reply NONE.
Output ONLY the key text, or NONE. No quotes, no explanation, no other words.
""";

    /**
     * STAGE 2 fallback for a narrative mark with no direct key match: the model SELECTS which snapshot
     * key answers the field (or NONE); we copy that key's value verbatim. The model never writes the
     * value — only names a key — and we accept the answer ONLY when it matches a real key, so an
     * apology or invented text can never reach the slide (it isn't a key → blank). This bridges naming
     * gaps (e.g. "Business & Activity" → the "Business description" key) with no hallucination risk.
     */
    private String resolveByKeySelection(TemplateSlot slot, String label, Map<String, String> snapshot) {
        if (snapshot.isEmpty()) return "";
        StringBuilder user = new StringBuilder("AVAILABLE KEYS:\n");
        snapshot.keySet().forEach(k -> user.append("  - ").append(k).append('\n'));
        user.append("\nFIELD: ").append(label)
                .append(" (").append(slot.type()).append(") — ").append(slot.context()).append('\n');
        String answer;
        try {
            answer = simpleChatClient.prompt()
                    .system(KEY_SELECT_SYSTEM_PROMPT)
                    .user(user.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Key-selection failed for '{}': {}", slot.id(), e.getMessage());
            return "";
        }
        String want = normKey(cleanScalar(answer));
        if (want.isEmpty() || want.equals("none")) return "";
        for (Map.Entry<String, String> e : snapshot.entrySet()) {
            if (normKey(e.getKey()).equals(want)) {
                // The weak model sometimes picks a real but semantically WRONG key (it has put
                // "Use of funds" into "Implemented actions"). A pick is only trusted when it
                // shares a content word with the field LABEL — naming-gap bridges do ("Business
                // description" / "Business & Activity"), wrong guesses don't → blank. The label,
                // not the full context, so instruction boilerplate can't manufacture an overlap.
                if (!plausibleKeyPick(e.getKey(), label)) {
                    log.info("Key-selection rejected implausible pick '{}' for field '{}'",
                            e.getKey(), label);
                    return "";
                }
                return e.getValue();
            }
        }
        return "";   // model named something that isn't a real key → no invention reaches the slide
    }

    /**
     * Deterministic word-share fallback used when the semantic step (embeddings or LLM) finds nothing
     * — including when bge-m3 is unavailable. Picks the snapshot key that shares a content word with
     * the field ({@link #plausibleKeyPick}, the same guard trusted for the model's picks), value
     * sanity-checked per type. No model, no hallucination: it only ever copies an existing value, and
     * only when there is a real lexical overlap (e.g. "Business & Activity" → "Business description").
     */
    private String lexicalKeyMatch(TemplateSlot slot, String label, Map<String, String> snapshot) {
        String best = null;
        int bestLen = -1;
        for (Map.Entry<String, String> e : snapshot.entrySet()) {
            String val = e.getValue();
            if (val == null || val.isBlank()) continue;
            if (!plausibleKeyPick(e.getKey(), label)) continue;
            if (isAtomic(slot.type()) && val.length() > MAX_ATOMIC_VALUE_CHARS) continue;
            if (TemplateSlot.TYPE_PROSE.equals(slot.type()) && val.length() < MIN_PROSE_VALUE_CHARS) continue;
            if (val.length() > bestLen) {   // prefer the most specific (longest) overlapping value
                best = val;
                bestLen = val.length();
            }
        }
        return best == null ? "" : best;
    }

    // -------------------------------------------------------------------------
    // Stage 3 — narrate paragraph sections
    // -------------------------------------------------------------------------

    /** Narrate only boxes that are real paragraphs — smaller boxes keep the raw value. */
    private static final int NARRATE_MIN_CAPACITY = 150;

    /** Fields that hold a bare name/title — never narrated, the value itself IS the content. */
    private static final Pattern NAME_LIKE_FIELD = Pattern.compile("(?i)\\b(title|name)\\b");

    /** Snapshot keys offered as weave-in context when narrating (e.g. "Founded in 2013, X …").
     *  Deliberately excludes lifecycle status ("Pipeline"/"In portfolio") — that belongs in its
     *  own field, not woven into report sentences. */
    private static final List<String> NARRATE_CONTEXT_KEYS = List.of(
            "Company name", "Sector", "Country", "Year founded", "Year of investment", "Fund name");

    private static final String NARRATE_SYSTEM_PROMPT = """
/no_think
You write one section of an investment report.

You are given the SECTION to write and FACTS. Rewrite the facts as polished,
professional report prose for that section.

STRICT RULES:
- Use ONLY the FACTS given. NEVER add numbers, dates, names, or claims that are
  not in the facts. Do not estimate, do not embellish with specifics.
- NEVER introduce a place, region, market, country, sector, strategy, technology,
  or qualifier that is not written in the FACTS or COMPANY CONTEXT. Do not generalise
  ("across various sectors", "key European regions", "complex regulatory environments")
  and do not name anything the facts do not name.
- Every sentence must restate facts. NO commentary, opinions, or interpretation —
  do not write what facts "underscore", "reflect", "demonstrate" or "highlight".
- SECTION DATA is the content of this section — keep ALL of its information.
  COMPANY CONTEXT may be woven in briefly where it helps a sentence flow.
- Never mention missing or unavailable data.
- Write the content DIRECTLY — never refer to the section, the report, the data or
  the facts themselves (no "the comments indicate", "the data shows").
- Write fluent sentences — typically 2 to 5 — and stay under the character LIMIT.
- Plain text only: no headings, no bullet marks, no quotes, no preamble.
""";

    /**
     * A mark is narrated only when it is a real paragraph box: PROSE, big enough to hold
     * sentences, not a name/title field, and with actual resolved facts to rewrite. Blank
     * stays blank — narrating nothing would force the model to invent.
     */
    private boolean shouldNarrate(TemplateSlot slot, String label, String value) {
        return TemplateSlot.TYPE_PROSE.equals(slot.type())
                && slot.capacityChars() >= NARRATE_MIN_CAPACITY
                && !value.isBlank()
                && !value.contains("\n")   // multi-line = a bullet list (ESG actions, etc.); keep the
                                           // bullets rather than flattening them into a run-on sentence
                && !NAME_LIKE_FIELD.matcher(label).find();
    }

    /** A narrate-sized PROSE slot is a true paragraph box (not a short label like "Sector"). */
    private static boolean isNarrateSizedProse(TemplateSlot slot) {
        return TemplateSlot.TYPE_PROSE.equals(slot.type())
                && slot.capacityChars() >= NARRATE_MIN_CAPACITY;
    }

    /**
     * Rewrites a section's resolved facts into report prose. The model adds STYLE only — the
     * grounding guard rejects any output whose numbers aren't all present in the prompt facts,
     * and any failure falls back to the verbatim value, so narration is never worse than today.
     */
    private String narrateProse(TemplateSlot slot, String value, Map<String, String> snapshot) {
        // Drive the SECTION off the clean TEMPLATE LABEL only — never the model-generated instruction.
        // That instruction is unreliable ("Reporting period comments" once came out as "Copie Conforme
        // as a fund manager…"), and feeding it here led the writer to hallucinate a false identity.
        // The label + the resolved FACTS are all the model needs to restate; the instruction can only mislead.
        StringBuilder user = new StringBuilder("SECTION: ").append(labelOf(slot.context())).append('\n')
                .append("LIMIT: ").append(slot.capacityChars()).append(" characters\n")
                .append("\nCOMPANY CONTEXT:\n");
        for (String key : NARRATE_CONTEXT_KEYS) {
            String v = snapshot.get(key);
            if (v != null && !v.isBlank()) {
                user.append("  - ").append(key).append(": ").append(v).append('\n');
            }
        }
        user.append("\nSECTION DATA:\n").append(value).append('\n');

        String out;
        try {
            out = simpleChatClient.prompt()
                    .system(NARRATE_SYSTEM_PROMPT)
                    .user(user.toString())
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Narration failed for '{}': {} — keeping the verbatim value", slot.id(), e.getMessage());
            return value;
        }

        String text = cleanScalar(out);
        if (text.isBlank()) return value;
        if (!groundedNumbers(text, user.toString())) {
            log.info("Narration rejected for '{}' — it contains numbers not present in the facts", slot.id());
            return value;
        }
        // Never let narration overflow its box. A narration longer than the box capacity gets cut
        // mid-word with an ellipsis on write-back (e.g. "…securing data…"), which never happens in a
        // hand-authored deck. The verbatim source is shorter and reads cleanly, so fall back to it
        // rather than print a truncated paragraph. (The box was sized for the SOURCE text.)
        if (slot.capacityChars() > 0 && text.length() > slot.capacityChars()) {
            log.info("Narration rejected for '{}' — output ({} chars) overflows the box ({} chars)",
                    slot.id(), text.length(), slot.capacityChars());
            return value;
        }
        // Narration rewrites the resolved facts into paragraph prose and may weave in the COMPANY
        // CONTEXT, so it legitimately runs LONGER than the source — but only so far. Given a big box,
        // the weak 4B model pads a one-sentence fact into invented framing (it turned "Corsica" into a
        // made-up "Coriclian region" and spun three sentences of filler). Budget = ~2x the facts plus a
        // flat allowance for woven context: real rewrites (even of short facts) fit, runaway padding —
        // the hallucination class — overflows and falls back to the verbatim value. The 120→200 floor
        // (vs. the original guard) is what lets a legitimately context-woven short fact survive, instead
        // of rejecting every narration. The numbers guard above still blocks any fabricated figure.
        if (text.length() > Math.max(2 * value.length(), value.length() + 200)) {
            log.info("Narration rejected for '{}' — output ({} chars) over budget for facts ({} chars)",
                    slot.id(), text.length(), value.length());
            return value;
        }
        return text;
    }

    /** True when every digit run in the narration already appears in the prompt facts. */
    private static boolean groundedNumbers(String text, String facts) {
        Matcher m = Pattern.compile("\\d+").matcher(text);
        while (m.find()) {
            if (!facts.contains(m.group())) return false;
        }
        return true;
    }

    /** Candidates below this cosine similarity are noise — not even worth guard-checking. */
    private static final double EMBED_MIN_SIMILARITY = 0.45;

    /** How many embedding-ranked candidates the guard walk considers. Wide enough that when a wrong
     *  key ranks first (semantic noise), the guard can skip it and still reach the right one. */
    private static final int EMBED_TOP_K = 6;

    /** A PROSE box needs narrative-sized text — a tiny scalar ranked into it is a mismatch. */
    private static final int MIN_PROSE_VALUE_CHARS = 25;

    /**
     * Embedding-ranked resolution for a narrative mark with no lexical match. All snapshot entries
     * are ranked by cosine similarity ("label — instruction" vs "key: value"), then the top
     * candidates are walked and the first that passes the deterministic word-share guard (and, for
     * PROSE, holds narrative-sized text) wins. Calibration on bge-m3 showed thresholds alone can't
     * separate right from wrong picks (sims overlap 0.5–0.8), but its RANKING is reliable — so
     * embeddings provide general semantic reach with no aliases or per-template code, while the
     * guard keeps wrong-key fills out. Deterministic: same template + data → same result.
     */
    private String resolveByEmbedding(TemplateSlot slot, String label, String query,
                                      Map<String, String> snapshot) {
        EmbeddingModel embedder = embeddingModelProvider.getIfAvailable();
        if (embedder == null || snapshot.isEmpty()) return "";
        try {
            // Bare key names against the entity-stripped field text: calibration showed values and
            // entity mentions pollute the similarity (the company name dominates every score).
            List<String> keys = new ArrayList<>(snapshot.keySet());
            List<String> texts = new ArrayList<>(keys.size() + 1);
            texts.add(query);
            texts.addAll(keys);
            List<float[]> vectors = embedder.embed(texts);
            float[] queryVector = vectors.get(0);
            record Scored(double sim, String key) {}
            List<Scored> ranked = new ArrayList<>();
            for (int i = 0; i < keys.size(); i++) {
                ranked.add(new Scored(cosine(queryVector, vectors.get(i + 1)), keys.get(i)));
            }
            ranked.sort((a, b) -> Double.compare(b.sim(), a.sim()));
            for (Scored candidate : ranked.subList(0, Math.min(EMBED_TOP_K, ranked.size()))) {
                if (candidate.sim() < EMBED_MIN_SIMILARITY) break;
                // Guard on the LABEL, not the full context: the instruction boilerplate
                // ("…responsible for investments by the Alzà fund") spuriously overlaps unrelated keys
                // ("Cross investment policy" via investments≈investment) and lets a data-less field
                // ("Deal overseer") take a wrong value. Ranking stays on context for reach.
                if (!plausibleKeyPick(candidate.key(), label)) continue;
                String value = snapshot.get(candidate.key());
                if (TemplateSlot.TYPE_PROSE.equals(slot.type()) && value.length() < MIN_PROSE_VALUE_CHARS) continue;
                log.info("Embedding match: field '{}' <- key '{}' (sim {})",
                        label, candidate.key(), String.format("%.2f", candidate.sim()));
                return value;
            }
        } catch (Exception e) {
            log.warn("Embedding match failed for '{}': {}", label, e.getMessage());
        }
        return "";
    }

    /**
     * Replaces the subject's entity names with neutral words, so embeddings compare FIELD semantics
     * rather than entity mentions — calibration showed the company name dominates every similarity.
     */
    private static String stripEntityNames(String text, ExtractedEntities extracted) {
        if (text == null || extracted == null) return text;
        String out = text;
        out = replaceNames(out, extracted.companies(), "the company");
        out = replaceNames(out, extracted.deals(), "the company");
        out = replaceNames(out, extracted.investors(), "the investor");
        out = replaceNames(out, extracted.funds(), "the fund");
        return out;
    }

    private static String replaceNames(String text, List<String> names, String replacement) {
        if (names == null) return text;
        String out = text;
        for (String name : names) {
            if (name == null || name.isBlank()) continue;
            out = Pattern.compile(Pattern.quote(name), Pattern.CASE_INSENSITIVE)
                    .matcher(out).replaceAll(replacement);
        }
        return out;
    }

    private static double cosine(float[] a, float[] b) {
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length && i < b.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        return na == 0 || nb == 0 ? 0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    /**
     * Words that carry no field meaning and must not count as overlap between key and field. Besides
     * grammatical glue, this drops the structural/entity-role words that the mark instructions always
     * carry as boilerplate ("…the X of <Company> for <Fund> Y"): without this, a key like "Use of
     * funds" spuriously matches ANY field via "funds"≈"fund" (from "for Fund …"), and "Company name"
     * matches anything mentioning the company. Real distinguishing words (sector, thesis, ownership,
     * description, strategy, …) are never in this set, so legitimate fuzzy matches still pass.
     */
    private static final Set<String> KEY_PICK_STOPWORDS = Set.of(
            "the", "of", "for", "and", "in", "on", "at", "a", "an", "to", "with", "by", "amp",
            "fund", "funds", "company", "companies", "deal", "deals", "slide", "title",
            "investor", "investors", "committee", "committees", "portfolio");

    /**
     * True when the picked snapshot key shares at least one content word with the field's
     * label/instruction (prefix-tolerant, so "action"/"actions" match). Deterministic guard on the
     * model's key pick: legitimate naming bridges overlap lexically, hallucinated picks don't.
     */
    private static boolean plausibleKeyPick(String key, String fieldContext) {
        Set<String> keyWords = contentWords(key);
        for (String fieldWord : contentWords(fieldContext)) {
            for (String keyWord : keyWords) {
                if (keyWord.equals(fieldWord)) return true;
                if (keyWord.length() >= 4 && fieldWord.length() >= 4
                        && (keyWord.startsWith(fieldWord) || fieldWord.startsWith(keyWord))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Lower-cased meaningful words of a label/context — entities decoded, stopwords dropped. */
    private static Set<String> contentWords(String s) {
        if (s == null) return Set.of();
        Set<String> words = new HashSet<>();
        for (String w : s.toLowerCase().replaceAll("&[a-z]+;", " ")
                .replaceAll("[^a-z0-9]+", " ").trim().split("\\s+")) {
            if (w.length() >= 3 && !KEY_PICK_STOPWORDS.contains(w)) words.add(w);
        }
        return words;
    }

    /** Undoes HTML escaping ({@code &amp;} → {@code &} last, so double-escapes can't re-form). */
    private static String unescapeHtml(String s) {
        if (s == null || s.indexOf('&') < 0) return s;
        return s.replace("&lt;", "<").replace("&gt;", ">")
                .replace("&quot;", "\"").replace("&#39;", "'").replace("&apos;", "'")
                .replace("&nbsp;", " ").replace("&amp;", "&");
    }

    /** Strips code fences and wrapping quotes the model sometimes adds around a bare value. */
    private static String cleanScalar(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("```")) {
            s = s.replaceAll("^```[a-zA-Z]*", "").replaceAll("```$", "").trim();
        }
        if (s.length() >= 2 && ((s.startsWith("\"") && s.endsWith("\""))
                || (s.startsWith("'") && s.endsWith("'")))) {
            s = s.substring(1, s.length() - 1).trim();
        }
        return s;
    }

    /** Splits the deal's value-creation plans into [implemented, in-progress] short lists. */
    private String[] resolveActions(String dealName) {
        if (dealName == null) return new String[]{null, null};
        try {
            List<ESGActionPlanDto> plans = portfolioService.getPortfolioDealValueCreationPlan(dealName, null);
            if (plans == null || plans.isEmpty()) return new String[]{null, null};
            List<String> done = new ArrayList<>();
            List<String> wip = new ArrayList<>();
            for (ESGActionPlanDto p : plans) {
                String label = stripHtml(firstNonBlank(p.getDeliverable(), p.getCorrectiveAction()));
                if (label == null || label.isBlank()) continue;
                (p.getRealEndDate() != null ? done : wip).add(label);   // ended ⇒ implemented
            }
            return new String[]{joinList(done), joinList(wip)};
        } catch (Exception e) {
            log.debug("Action plans failed for {}: {}", dealName, e.toString());
            return new String[]{null, null};
        }
    }

    /**
     * Reads the in-portfolio deal's narrative + people fields as a {@code {label: value}} map, all
     * HTML-stripped. Uses {@code resolvePortfolioDealByName}, which matches the portfolio-style
     * {@code Company_Fund} name by {@code Deal.getDealName()} — the lookup {@code getDealDetails}
     * can't do. These are the real free-text fields analysts author in Quest, so verbatim placement
     * reproduces their prose (e.g. a paragraph investment thesis). Empty map when the deal isn't found.
     */
    private Map<String, String> dealNarratives(String dealName) {
        Map<String, String> n = new LinkedHashMap<>();
        if (dealName == null) return n;
        try {
            Deal deal = portfolioService.resolvePortfolioDealByName(dealName);
            if (deal == null) {
                log.info("Deal narratives: resolvePortfolioDealByName('{}') found no deal — blanks mean lookup miss",
                        dealName);
                return n;
            }
            put(n, "Investment thesis", stripHtml(deal.getInvestmentThesis()));
            put(n, "I&P value add", stripHtml(deal.getImpactThesis()));
            put(n, "Use of funds", stripHtml(deal.getUseOfFunds()));
            put(n, "Identified risks", stripHtml(deal.getIdentifiedRisk()));
            put(n, "Sought transaction", stripHtml(deal.getSoughtTransaction()));
            put(n, "KPIs", stripHtml(deal.getKpis()));
            put(n, "Officers and directors", stripHtml(deal.getOfficersAndDirectorsInfo()));
            put(n, "Reporting period comments", stripHtml(deal.getComments()));
        } catch (Exception e) {
            log.debug("Deal narrative resolution failed for {}: {}", dealName, e.toString());
        }
        return n;
    }

    /** Deal overseer(s) = the deal's investment-team members joined by name; null if none. */
    private String dealOverseer(String dealName) {
        if (dealName == null) return null;
        try {
            List<TeamMemberModelDTO> team = portfolioService.getPortfolioDealTeam(dealName);
            if (team == null || team.isEmpty()) return null;
            List<String> leads = team.stream().filter(TeamMemberModelDTO::isInvestmentTeamMember)
                    .map(TemplateReportServiceImpl::memberName)
                    .filter(s -> s != null && !s.isBlank()).distinct().toList();
            if (leads.isEmpty()) {
                leads = team.stream().map(TemplateReportServiceImpl::memberName)
                        .filter(s -> s != null && !s.isBlank()).distinct().toList();
            }
            return joinCsv(leads);
        } catch (Exception e) {
            log.debug("Deal team failed for {}: {}", dealName, e.toString());
            return null;
        }
    }

    /**
     * Country name from the company's address. The agent DTO can't supply it — its address mapping
     * reads {@code Location.genericName}, which is null for most countries — and the agent layer is
     * off-limits, so this loads the company entity itself (address and its country are eager) and
     * takes the name from the {@code Country} subclass, falling back to a by-id repository load
     * should the location come back as a base-class proxy.
     */
    private String companyCountry(String companyName) {
        if (blank(companyName)) return null;
        try {
            var location = companyRepository.findByName(companyName.trim()).stream()
                    .filter(c -> c.getFullAddress() != null && c.getFullAddress().getCountry() != null)
                    .map(c -> c.getFullAddress().getCountry())
                    .findFirst().orElse(null);
            if (location == null) return null;
            if (location instanceof com.africinvest.erp.domain.parameter.Country c && !blank(c.getName())) {
                return c.getName();
            }
            if (!blank(location.getGenericName())) return location.getGenericName();
            if (location.getId() == null) return null;
            return countryRepository.findById(location.getId())
                    .map(com.africinvest.erp.domain.parameter.Country::getName)
                    .filter(n -> !n.isBlank())
                    .orElse(null);
        } catch (Exception e) {
            log.debug("Company country lookup failed for {}: {}", companyName, e.toString());
            return null;
        }
    }

    /**
     * The company's own business description, read directly from the entity. The portfolio row and the
     * agent DTO supply this only intermittently, so reading it here makes the "Business description"
     * fact (and thus a "Business & Activity" section) deterministic for any company that has one.
     */
    private String companyBusinessDescription(String companyName) {
        if (blank(companyName)) return null;
        try {
            return companyRepository.findByName(companyName.trim()).stream()
                    .map(c -> stripHtml(c.getBusinessDescription()))
                    .filter(s -> s != null && !s.isBlank())
                    .findFirst().orElse(null);
        } catch (Exception e) {
            log.debug("Company business-description lookup failed for {}: {}", companyName, e.toString());
            return null;
        }
    }

    /** "IN_PORTFOLIO" → "In portfolio"; text that isn't an UPPER_SNAKE enum passes through. */
    private static String humanizeEnum(String s) {
        if (s == null || s.isBlank() || !s.matches("[A-Z0-9_]+")) return s;
        String words = s.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(words.charAt(0)) + words.substring(1);
    }

    private static String memberName(TeamMemberModelDTO m) {
        return ((m.getFirstname() == null ? "" : m.getFirstname()) + " "
                + (m.getLastname() == null ? "" : m.getLastname())).trim();
    }

    /** A stored percentage value (0–100) formatted as e.g. "45%" / "21.1%"; null when zero/absent. */
    private static String percentOf(float held) {
        if (held == 0f) return null;
        return trimDecimal(held) + "%";
    }

    /** First element of a wrapped list response, or null when the response is absent/empty. */
    private static <T> T firstContent(ExplainableModelResponse<List<T>> resp) {
        if (resp == null || resp.getContent() == null || resp.getContent().isEmpty()) return null;
        return resp.getContent().get(0);
    }

    /**
     * The portfolio deal name for the company (e.g. {@code Agrid_IPAE}), or null. Portfolio deal
     * short-names embed the company (typically as the leading token before {@code _}); we prefer an
     * exact head match, then fall back to any name containing the company.
     */
    private String firstDealName(String company) {
        if (company == null || company.isBlank()) return null;
        ExplainableModelResponse<List<String>> resp = portfolioTool.getPortfolioDealNames();
        List<String> names = resp == null ? null : resp.getContent();
        if (names == null || names.isEmpty()) return null;

        // normKey folds out diacritics (à/á/â → dropped), so the model mangling the fund/company
        // accent can't make this miss.
        String target = normKey(company);
        List<String> candidates = names.stream()
                .filter(n -> n != null && !n.isBlank())
                .toList();

        return candidates.stream()
                .filter(n -> normKey(n.split("[_\\s]", 2)[0]).equals(target))
                .findFirst()
                .or(() -> candidates.stream()
                        .filter(n -> normKey(n).contains(target))
                        .findFirst())
                .orElse(null);
    }

    /**
     * Maps a (possibly accent-mangled) deal name the model produced back to the EXACT stored name, by
     * matching accent-folded against the in-portfolio deal-name list. General hardening for the
     * direct-deal subject path: the weak model normalizes diacritics ("Suminà"→"Suminá"), and the
     * downstream resolvers ({@code getDealDetails}, {@code resolvePortfolioDealByName}) match exactly.
     * Falls back to the input unchanged when the deal isn't in the list (e.g. a pipeline deal), so it
     * never fabricates a name.
     */
    private String canonicalizeDealName(String modelName) {
        if (blank(modelName)) return modelName;
        try {
            ExplainableModelResponse<List<String>> resp = portfolioTool.getPortfolioDealNames();
            List<String> names = resp == null ? null : resp.getContent();
            if (names != null) {
                String want = normKey(modelName);
                if (!want.isEmpty()) {
                    for (String n : names) {
                        if (n != null && normKey(n).equals(want)) return n;
                    }
                    for (String n : names) {
                        if (n != null && normKey(n).contains(want)) return n;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Deal-name canonicalization failed for {}: {}", modelName, e.toString());
        }
        return modelName;
    }

    /**
     * Deal-name fallback for companies whose deal is NOT in the in-portfolio name list (e.g. a
     * pipeline deal). Deal names follow the {@code Company_Fund} convention ({@code getDealName()}
     * is company name + fund short name), so try that and the bare company name — a candidate is
     * kept only when the deal resolver actually finds it, so this never fabricates a deal.
     */
    private String dealNameByConvention(String company, String fund) {
        if (blank(company)) return null;
        List<String> candidates = new ArrayList<>();
        if (!blank(fund)) candidates.add(company.trim() + "_" + fund.trim());
        candidates.add(company.trim());
        for (String candidate : candidates) {
            try {
                if (portfolioService.resolvePortfolioDealByName(candidate) != null) {
                    log.info("Deal name resolved by convention: '{}'", candidate);
                    return candidate;
                }
            } catch (Exception e) {
                log.debug("Deal-name fallback failed for {}: {}", candidate, e.toString());
            }
        }
        return null;
    }

    /**
     * Authoritative portfolio deal name rebuilt from the deal id. The {@code Company_Fund} convention
     * needs the fund's exact accent, but the weak model mangles diacritics ("Alzà"→"Alzá"), which makes
     * {@code resolvePortfolioDealByName} miss and silently drops every deal narrative. The portfolio row
     * was matched accent-tolerantly, so its id is reliable; {@link Deal#getDealName()} regenerates the
     * exact name from the DB, which then resolves cleanly for narratives, actions and the overseer.
     */
    private String canonicalDealName(Long dealId) {
        if (dealId == null) return null;
        try {
            return dealRepository.findById(dealId)
                    .map(Deal::getDealName)
                    .filter(s -> s != null && !s.isBlank())
                    .orElse(null);
        } catch (Exception e) {
            log.debug("Canonical deal name lookup failed for id {}: {}", dealId, e.toString());
            return null;
        }
    }

    private static String joinList(List<String> items) {
        if (items.isEmpty()) return null;
        return items.stream().limit(6).reduce((a, b) -> a + "\n" + b).orElse(null);
    }

    /** The fund's portfolio row for the named company — picked deterministically by exact name. */
    private DealPortfolioWithPerformanceSimulationDto portfolioRow(String fund, String company) {
        if (fund == null || fund.isBlank() || company == null || company.isBlank()) return null;
        String target = company.trim().toLowerCase();
        try {
            var wrapper = fundTool.getFundPortfolio(fund);
            List<DealPortfolioWithPerformanceSimulationDto> rows = wrapper == null ? null : wrapper.getList();
            if (rows == null) return null;
            for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                if (r.getCompanyName() != null && r.getCompanyName().trim().equalsIgnoreCase(target)) return r;
            }
            for (DealPortfolioWithPerformanceSimulationDto r : rows) {
                if (r.getCompanyName() != null && r.getCompanyName().toLowerCase().contains(target)) return r;
            }
        } catch (Exception e) {
            log.debug("getFundPortfolio failed for {}: {}", fund, e.toString());
        }
        return null;
    }

    private String firstFund(ExtractedEntities extracted) {
        List<String> funds = extracted == null ? null : extracted.funds();
        return funds == null || funds.isEmpty() ? null : funds.get(0);
    }

    private String currencyOf(DealPortfolioWithPerformanceSimulationDto row) {
        if (row.getLocalCurrency() != null && row.getLocalCurrency().getName() != null) {
            return row.getLocalCurrency().getName();
        }
        if (row.getForeignCurrency() != null && row.getForeignCurrency().getName() != null) {
            return row.getForeignCurrency().getName();
        }
        return null;
    }

    private String totalInvestmentOf(DealPortfolioWithPerformanceSimulationDto row, String currency) {
        if (row.getInvestmentEntities() == null || row.getInvestmentEntities().getFirstInvestment() == null) {
            return null;
        }
        // Exact grouped figure (e.g. "EUR 1,401,145") — matches how these decks state the investment,
        // rather than an M/K-rounded value.
        return formatExact(row.getInvestmentEntities().getFirstInvestment().getInvestmentSize(), currency);
    }

    /** Exact grouped amount with currency, e.g. "EUR 1,401,145"; null when zero/absent. */
    private static String formatExact(Double amount, String currency) {
        if (amount == null || amount == 0d) return null;
        String num = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(Math.round(amount));
        return (currency != null && !currency.isBlank() ? currency + " " : "") + num;
    }

    /** Epoch-millis → dd/MM/yyyy (UTC), or null — the full investment date these decks display. */
    private static String epochDate(Long epochMillis) {
        if (epochMillis == null) return null;
        return java.time.Instant.ofEpochMilli(epochMillis).atZone(java.time.ZoneOffset.UTC)
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String gicsName(DealPortfolioWithPerformanceSimulationDto row) {
        var list = row.getCompanySectors() != null ? row.getCompanySectors() : row.getSectors();
        if (list == null) return null;
        return list.stream().filter(Objects::nonNull)
                .map(g -> g.getName()).filter(s -> s != null && !s.isBlank())
                .findFirst().orElse(null);
    }

    private static String trimDecimal(double v) {
        String s = String.format(java.util.Locale.US, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    private static String stripHtml(String s) {
        if (s == null) return null;
        String out = s.replaceAll("<[^>]+>", " ").replaceAll("&[a-zA-Z]+;", " ").replaceAll("\\s+", " ").trim();
        return out.isEmpty() ? null : out;
    }

    /** Comma-joined company owner names (the "entrepreneurs"), or null when none. */
    private String ownersOf(CompanyAgentDto dto) {
        if (dto.getCompanyOwners() == null) return null;
        String joined = dto.getCompanyOwners().stream()
                .map(CompanyAgentOwnerInfo::getName)
                .filter(s -> s != null && !s.isBlank())
                .map(String::trim)
                .distinct()
                .reduce((a, b) -> a + ", " + b).orElse(null);
        return joined == null || joined.isBlank() ? null : joined;
    }

    /** Character count of a value (0 for null) — for self-explaining diagnostic logs. */
    private static int len(String s) {
        return s == null ? 0 : s.length();
    }

    private String sectorOf(CompanyAgentDto dto) {
        if (dto.getCompanySector() == null) return null;
        return dto.getCompanySector().stream()
                .map(CompanyAgentSectorInfo::getName)
                .filter(s -> s != null && !s.isBlank())
                .findFirst().orElse(null);
    }

    private String yearOf(String dateOfStart) {
        if (dateOfStart == null) return null;
        Matcher m = YEAR_PATTERN.matcher(dateOfStart);
        return m.find() ? m.group() : null;
    }

    /** Epoch-millis → 4-digit year string (UTC), or null. */
    private static String epochYear(Long epochMillis) {
        if (epochMillis == null) return null;
        return String.valueOf(java.time.Instant.ofEpochMilli(epochMillis)
                .atZone(java.time.ZoneOffset.UTC).getYear());
    }

    private static String firstNonBlank(String a, String b) {
        return a != null && !a.isBlank() ? a : b;
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    private static <T> List<T> safeList(Supplier<List<T>> supplier) {
        try {
            List<T> result = supplier.get();
            return result != null ? result : List.of();
        } catch (Exception e) {
            log.debug("Catalog fetch failed: {}", e.toString());
            return List.of();
        }
    }
}
