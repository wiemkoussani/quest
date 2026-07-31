package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.TemplateSlot;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * Word (.docx) slot discovery and deterministic write-back.
 *
 * <p>Slot id schemes (all parsed back in {@link #writeBack}):
 * <ul>
 *   <li>{@code marker:NAME} — an explicit {@code {{NAME}}} placeholder.</li>
 *   <li>{@code body/para[k]} — a blank paragraph directly under a heading or a
 *       dangling "Label:" paragraph (k = index in {@code doc.getParagraphs()}).</li>
 *   <li>{@code table[t]/row[r]/cell[c]} — an empty table cell.</li>
 * </ul>
 */
@Slf4j
class DocxTemplateParser implements TemplateParser {

    @Override
    public List<TemplateSlot> discoverSlots(byte[] bytes) {
        List<TemplateSlot> markerSlots = new ArrayList<>();
        List<TemplateSlot> structuralSlots = new ArrayList<>();
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            // Tier 1 — explicit markers. Deterministic; the reliable, preferred path.
            collectMarkers(markerSlots, doc);
            if (!markerSlots.isEmpty()) return markerSlots;

            // Tier 2 — structural fallback for unmarked documents (best-effort).
            discoverStructural(structuralSlots, doc);
        } catch (Exception e) {
            log.warn("Failed to discover slots in DOCX", e);
        }
        return structuralSlots;
    }

    private void collectMarkers(List<TemplateSlot> slots, XWPFDocument doc) {
        String lastHeading = "";
        for (XWPFParagraph para : doc.getParagraphs()) {
            String text = para.getText() == null ? "" : para.getText();
            if (!text.isBlank() && isHeading(para) && markersIn(text).isEmpty()) {
                lastHeading = text.trim();
            }
            addMarkerSlots(slots, text, lastHeading);
        }
        for (XWPFTable table : doc.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    addMarkerSlots(slots, cell.getText(), lastHeading);
                }
            }
        }
    }

    private void addMarkerSlots(List<TemplateSlot> slots, String text, String lastHeading) {
        List<String> markers = markersIn(text);
        if (markers.isEmpty()) return;
        String labelCtx = text.replaceAll("\\{\\{.*?}}", "").trim();
        for (String name : markers) {
            String label = labelCtx.isBlank() ? humanize(name) : labelCtx;
            slots.add(TemplateSlot.discovered("marker:" + name,
                    TemplateParser.guessType(name + " " + labelCtx), heading(lastHeading), context(lastHeading, label)));
        }
    }

    private void discoverStructural(List<TemplateSlot> slots, XWPFDocument doc) {
        String lastHeading = "";
        String lastLabel = "";
        boolean expectingSlot = false;
        int paraIdx = -1;
        int tableIdx = -1;

        // Walk body elements IN ORDER so each table inherits the heading it sits under, and a
        // heading whose content is a table doesn't leak a phantom prose slot below the table.
        for (org.apache.poi.xwpf.usermodel.IBodyElement element : doc.getBodyElements()) {
            if (element instanceof XWPFTable table) {
                tableIdx++;
                expectingSlot = false;
                discoverTableSlots(slots, table, tableIdx, lastHeading);
                continue;
            }
            if (!(element instanceof XWPFParagraph para)) continue;
            paraIdx++;
            String trimmed = (para.getText() == null ? "" : para.getText()).trim();

            if (trimmed.isBlank()) {
                if (expectingSlot) {
                    String label = lastLabel.isBlank() ? lastHeading : lastLabel;
                    slots.add(TemplateSlot.discovered("body/para[" + paraIdx + "]",
                            TemplateParser.guessType(label), heading(lastHeading), context(lastHeading, label), 500));
                    expectingSlot = false;
                }
                continue;
            }

            if (isHeading(para)) {
                lastHeading = trimmed;
                lastLabel = "";
                expectingSlot = true;
            } else if (trimmed.endsWith(":") && trimmed.length() <= 60) {
                lastLabel = trimmed;
                expectingSlot = true;
            } else {
                lastLabel = trimmed;
                expectingSlot = false;
            }
        }
    }

    private String humanize(String markerName) {
        return markerName.replace('_', ' ').replace('-', ' ').trim();
    }

    @Override
    public byte[] writeBack(byte[] bytes, Map<String, String> contentBySlotId) {
        Map<String, String> markerValues = new LinkedHashMap<>();
        contentBySlotId.forEach((id, value) -> {
            if (id.startsWith("marker:")) markerValues.put(id.substring("marker:".length()), value);
        });

        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            List<XWPFParagraph> paragraphs = doc.getParagraphs();
            for (int k = 0; k < paragraphs.size(); k++) {
                XWPFParagraph para = paragraphs.get(k);
                String id = "body/para[" + k + "]";
                if (contentBySlotId.containsKey(id)) {
                    setParagraphText(para, contentBySlotId.get(id));
                }
                if (!markerValues.isEmpty()) {
                    replaceMarkers(para, markerValues);
                }
            }

            List<XWPFTable> tables = doc.getTables();
            for (int t = 0; t < tables.size(); t++) {
                List<XWPFTableRow> rows = tables.get(t).getRows();
                for (int r = 0; r < rows.size(); r++) {
                    List<XWPFTableCell> cells = rows.get(r).getTableCells();
                    for (int c = 0; c < cells.size(); c++) {
                        XWPFTableCell cell = cells.get(c);
                        String id = "table[" + t + "]/row[" + r + "]/cell[" + c + "]";
                        if (contentBySlotId.containsKey(id) && !cell.getParagraphs().isEmpty()) {
                            setParagraphText(cell.getParagraphs().get(0), contentBySlotId.get(id));
                        }
                        if (!markerValues.isEmpty()) {
                            for (XWPFParagraph p : cell.getParagraphs()) replaceMarkers(p, markerValues);
                        }
                    }
                }
            }

            doc.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to write back into DOCX", e);
            throw new RuntimeException("DOCX write-back failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String renderSlidesHtml(byte[] bytes) {
        StringBuilder sb = new StringBuilder(
                "<div class=\"qs-page\" style=\"width:820px;margin:0 auto 18px;padding:48px 56px;"
                        + "background:#fff;box-shadow:0 1px 8px rgba(0,0,0,.18);box-sizing:border-box;\">");
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(bytes))) {
            for (XWPFParagraph para : doc.getParagraphs()) {
                String text = para.getText();
                if (text == null || text.isBlank()) continue;
                String tag = isHeading(para) ? "h3" : "p";
                sb.append('<').append(tag).append(" style=\"margin:8px 0;\">")
                        .append(escape(text.trim())).append("</").append(tag).append('>');
            }

            for (XWPFTable table : doc.getTables()) {
                sb.append("<table style=\"border-collapse:collapse;width:100%;margin:10px 0;font-size:13px;\">");
                for (XWPFTableRow row : table.getRows()) {
                    sb.append("<tr>");
                    for (XWPFTableCell cell : row.getTableCells()) {
                        sb.append("<td style=\"border:1px solid #ccc;padding:4px 8px;vertical-align:top;\">");
                        String ct = cell.getText();
                        sb.append(ct == null ? "" : escape(ct.trim()));
                        sb.append("</td>");
                    }
                    sb.append("</tr>");
                }
                sb.append("</table>");
            }
        } catch (Exception e) {
            log.warn("Failed to render DOCX slides", e);
            return "<p style=\"padding:24px;color:#888\">Preview unavailable.</p>";
        }
        return sb.append("</div>").toString();
    }

    @Override
    public String outputExtension() {
        return "docx";
    }

    @Override
    public String outputContentType() {
        return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    }

    // -------------------------------------------------------------------------
    // Discovery helpers
    // -------------------------------------------------------------------------

    private void discoverTableSlots(List<TemplateSlot> slots, XWPFTable table, int tableIdx, String heading) {
        List<XWPFTableRow> rows = table.getRows();
        if (rows.isEmpty()) return;
        List<String> headerRow = new ArrayList<>();
        for (XWPFTableCell cell : rows.get(0).getTableCells()) {
            headerRow.add(cell.getText() == null ? "" : cell.getText().trim());
        }

        for (int r = 0; r < rows.size(); r++) {
            List<XWPFTableCell> cells = rows.get(r).getTableCells();
            String rowLabel = cells.isEmpty() ? "" : cells.get(0).getText();
            for (int c = 0; c < cells.size(); c++) {
                String cellText = cells.get(c).getText();
                String t = cellText == null ? "" : cellText.trim();
                // A cell is a fill spot when empty OR a bracketed blank by template convention
                // ("[___]", "[$ ___M]"). Bracketed LABELS ("[Competitor 1]", "[High / Med / Low]")
                // are template guidance, not blanks — overwriting them would destroy information.
                if (!t.isBlank() && !PLACEHOLDER_CELL.matcher(t).matches()) continue;
                if (r == 0 && c == 0) continue;

                String colHeader = c < headerRow.size() ? headerRow.get(c) : "";
                String label = rowLabel == null ? "" : rowLabel.trim().replaceAll("^\\[|\\]$", "");
                if (!colHeader.isBlank() && r > 0) label = (label + " — " + colHeader).trim();
                slots.add(TemplateSlot.discovered(
                        "table[" + tableIdx + "]/row[" + r + "]/cell[" + c + "]",
                        TemplateParser.guessType(label), heading(heading),
                        context(heading, "table cell (" + label + ")"), 200));
            }
        }
    }

    /** A whole-cell bracketed blank: at least two underscores inside brackets. */
    private static final java.util.regex.Pattern PLACEHOLDER_CELL =
            java.util.regex.Pattern.compile("^\\[[^\\[\\]]*_{2,}[^\\[\\]]*\\]$");

    private boolean isHeading(XWPFParagraph para) {
        String style = para.getStyle();
        if (style != null) {
            String s = style.toLowerCase();
            // Word names heading styles in the document's language: Heading1 (EN), Titre1 (FR),
            // Ttulo1 (ES/PT), berschrift1 (DE) — match the common ones, not just English.
            if (s.startsWith("heading") || s.startsWith("titre") || s.startsWith("ttulo")
                    || s.startsWith("title") || s.contains("berschrift")) {
                return true;
            }
        }
        // Style-agnostic fallback: a short numbered-section line ("3.2 Business Description").
        String text = para.getText() == null ? "" : para.getText().trim();
        return !text.isBlank() && text.length() <= 80 && text.matches("\\d+(\\.\\d+)*\\.?\\s+.+");
    }

    private List<String> markersIn(String text) {
        List<String> names = new ArrayList<>();
        if (text == null) return names;
        Matcher m = MARKER_PATTERN.matcher(text);
        while (m.find()) names.add(m.group(1));
        return names;
    }

    private String heading(String heading) {
        return heading == null || heading.isBlank() ? "Document" : heading.trim();
    }

    private String context(String heading, String label) {
        StringBuilder sb = new StringBuilder();
        if (heading != null && !heading.isBlank()) sb.append("Under heading \"").append(heading.trim()).append('"');
        if (label != null && !label.isBlank() && !label.equalsIgnoreCase(heading == null ? "" : heading.trim())) {
            if (sb.length() > 0) sb.append(" — ");
            sb.append(label.trim());
        }
        return sb.length() == 0 ? "Document body" : sb.toString();
    }

    // -------------------------------------------------------------------------
    // Write-back helpers
    // -------------------------------------------------------------------------

    private void setParagraphText(XWPFParagraph para, String value) {
        if (value == null) value = "";
        String existing = para.getText() == null ? "" : para.getText();
        String out = existing.trim().endsWith(":") ? existing.trim() + " " + value : value;

        List<XWPFRun> runs = para.getRuns();
        if (runs.isEmpty()) {
            XWPFRun run = para.createRun();
            run.setText(out, 0);
            return;
        }
        runs.get(0).setText(out, 0);
        for (int i = 1; i < runs.size(); i++) runs.get(i).setText("", 0);
    }

    private void replaceMarkers(XWPFParagraph para, Map<String, String> markerValues) {
        List<XWPFRun> runs = para.getRuns();
        if (runs.isEmpty()) return;
        String fullText = runs.stream()
                .map(r -> r.getText(0) == null ? "" : r.getText(0))
                .reduce("", String::concat);
        String replaced = fullText;
        for (Map.Entry<String, String> e : markerValues.entrySet()) {
            replaced = replaced.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
        }
        if (replaced.equals(fullText)) return;
        runs.get(0).setText(replaced, 0);
        for (int i = 1; i < runs.size(); i++) runs.get(i).setText("", 0);
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
