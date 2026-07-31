package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.ChartPlacement;
import com.africinvest.erp.agentic.reporting.model.MarkBox;
import com.africinvest.erp.agentic.reporting.model.TemplateSlot;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.sl.usermodel.Placeholder;
import org.apache.poi.sl.usermodel.PictureData;
import org.apache.poi.sl.usermodel.TextShape;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFGroupShape;
import org.apache.poi.xslf.usermodel.XSLFPictureData;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTable;
import org.apache.poi.xslf.usermodel.XSLFTableCell;
import org.apache.poi.xslf.usermodel.XSLFTableRow;
import org.apache.poi.xslf.usermodel.XSLFTextBox;
import org.apache.poi.xslf.usermodel.XSLFTextParagraph;
import org.apache.poi.xslf.usermodel.XSLFTextRun;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xslf.usermodel.XSLFTheme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.geom.Rectangle2D;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PowerPoint (.pptx) slot discovery and deterministic write-back.
 *
 * <p>Designed decks pair <em>label</em> boxes (non-empty text) with empty
 * <em>value</em> boxes, and scatter decorative auto-shapes (chevrons, ellipses)
 * around the layout. Treating every empty shape as fillable captures that
 * decoration and loses the field labels, so discovery instead works by geometry:
 * an empty box becomes a slot when a label box sits directly above or to its left
 * (its context is that label's text), or when the box is itself a placeholder /
 * text box. Orphan empty auto-shapes — decoration — are skipped.
 *
 * <p>Slot id schemes (all parsed back in {@link #writeBack}):
 * <ul>
 *   <li>{@code marker:NAME} — an explicit {@code {{NAME}}} placeholder.</li>
 *   <li>{@code slide[i]/shape[j]} — an empty value box.</li>
 *   <li>{@code slide[i]/shape[j]/cell[r,c]} — an empty table cell.</li>
 * </ul>
 * Shape indices come from {@code slide.getShapes()} order, stable for a given
 * byte stream, so discovery and write-back addresses line up across runs.
 */
@Slf4j
class PptxTemplateParser implements TemplateParser {

    /** Max gap (in points) between a value box and a candidate label to consider them associated. */
    private static final double ABOVE_GAP_PT = 54;   // ~0.75"
    private static final double LEFT_GAP_PT = 90;    // ~1.25"
    private static final double OVERLAP_FRACTION = 0.25;

    /**
     * Every value we write in gets ONE uniform look — fixed size, plain black, the deck's own
     * body font — instead of inheriting whatever run/placeholder happened to be in the box (an
     * empty title placeholder would otherwise hand us its 40pt default: the "too big" symptom).
     * PowerPoint's shrink-to-fit then scales anything that overflows DOWN to fit the box exactly.
     */
    private static final double FILL_FONT_PT = 14;
    private static final Color FILL_COLOR = Color.BLACK;
    private static final String DEFAULT_FILL_FONT = "Calibri";

    private record Node(int index, XSLFTextShape shape, String text, Rectangle2D anchor) {
        boolean empty() {
            return text == null || text.isBlank();
        }
    }

    @Override
    public List<TemplateSlot> discoverSlots(byte[] bytes) {
        List<TemplateSlot> markerSlots = new ArrayList<>();
        List<TemplateSlot> structuralSlots = new ArrayList<>();
        try (XMLSlideShow pptx = new XMLSlideShow(new ByteArrayInputStream(bytes))) {
            List<XSLFSlide> slides = pptx.getSlides();
            Dimension page = pptx.getPageSize();

            // Tier 1 — explicit markers. Deterministic; the reliable, preferred path.
            for (int i = 0; i < slides.size(); i++) {
                collectMarkerSlots(markerSlots, slides.get(i), i, page);
            }
            if (!markerSlots.isEmpty()) return markerSlots;

            // Tier 2 — structural fallback for unmarked decks (best-effort).
            for (int i = 0; i < slides.size(); i++) {
                discoverSlide(structuralSlots, slides.get(i), i, page);
            }
        } catch (Exception e) {
            log.warn("Failed to discover slots in PPTX", e);
        }
        return structuralSlots;
    }

    private void collectMarkerSlots(List<TemplateSlot> slots, XSLFSlide slide, int slideIdx, Dimension page) {
        String group = "Slide " + (slideIdx + 1);
        List<XSLFShape> shapes = slide.getShapes();
        String heading = slideHeadingOf(shapes);
        for (XSLFShape shape : shapes) {
            if (shape instanceof XSLFTextShape textShape) {
                addMarkerSlots(slots, textShape.getText(), group, heading,
                        box(slideIdx, safeAnchor(textShape), page));
            } else if (shape instanceof XSLFTable table) {
                MarkBox tableBox = box(slideIdx, shapeAnchor(table), page);
                for (XSLFTableRow row : table.getRows()) {
                    for (XSLFTableCell cell : row.getCells()) {
                        addMarkerSlots(slots, cell.getText(), group, heading, tableBox);
                    }
                }
            }
        }
    }

    private void addMarkerSlots(List<TemplateSlot> slots, String text, String group, String heading, MarkBox box) {
        List<String> markers = markersIn(text);
        if (markers.isEmpty()) return;
        String labelCtx = text.replaceAll("\\{\\{.*?}}", "").trim();
        for (String name : markers) {
            String label = labelCtx.isBlank() ? humanize(name) : labelCtx;
            slots.add(TemplateSlot.discovered("marker:" + name,
                    TemplateParser.guessType(name + " " + labelCtx), group, context(group, heading, label),
                    500, box));
        }
    }

    private void discoverSlide(List<TemplateSlot> slots, XSLFSlide slide, int slideIdx, Dimension page) {
        String group = "Slide " + (slideIdx + 1);
        List<XSLFShape> shapes = slide.getShapes();

        List<Node> textNodes = new ArrayList<>();
        List<Node> groupLabels = new ArrayList<>();
        for (int j = 0; j < shapes.size(); j++) {
            XSLFShape shape = shapes.get(j);
            if (shape instanceof XSLFTable table) {
                discoverTableSlots(slots, table, slideIdx, j, group, "", page);
            } else if (shape instanceof XSLFTextShape textShape) {
                Rectangle2D anchor = safeAnchor(textShape);
                textNodes.add(new Node(j, textShape, textShape.getText(), anchor));
            } else if (shape instanceof XSLFGroupShape grp) {
                // Designed decks wrap a section heading (e.g. "Business & Activity") with its rule
                // line in a group. The group is the label for the empty content box that sits just
                // below it; surface it so those narrative sections aren't skipped. We use the
                // group's own slide-space anchor (its children stay in group-local coordinates, so
                // no transform is needed here) and its concatenated text as the label.
                String gtext = groupText(grp);
                if (!gtext.isBlank()) {
                    groupLabels.add(new Node(j, null, gtext, shapeAnchor(grp)));
                }
            }
        }

        List<Node> labels = textNodes.stream().filter(n -> !n.empty()).toList();
        // Group section-headings are label candidates for matching empty boxes, but never colon
        // "Field:" columns (Pass 1) nor slide-heading candidates — they have no backing text shape.
        List<Node> matchLabels = new ArrayList<>(labels);
        matchLabels.addAll(groupLabels);
        String heading = slideHeading(labels);

        // Pass 1 — label columns. A box whose lines are dangling "Field:" labels is split
        // deterministically into one inline slot per label line (slide[i]/shape[j]/para[k]); the
        // value is later written right after that label's colon, in the SAME box, so each value
        // sits on its own label's row. The parser owns this split — the model never invents the
        // per-field breakdown, and we only split where the structure is explicit.
        Set<Integer> consumedLabelShapes = new HashSet<>();
        for (Node node : labels) {
            List<Integer> labelParas = labelParagraphIndices(node.shape());
            if (labelParas.isEmpty()) continue;
            List<XSLFTextParagraph> paras = node.shape().getTextParagraphs();
            MarkBox nodeBox = box(slideIdx, node.anchor(), page);
            for (int k : labelParas) {
                String labelText = clean(paras.get(k).getText());
                slots.add(TemplateSlot.discovered(
                        "slide[" + slideIdx + "]/shape[" + node.index() + "]/para[" + k + "]",
                        TemplateParser.guessType(labelText), group, context(group, heading, labelText),
                        lineCapacity(node.shape(), node.anchor(), labelText), nodeBox));
            }
            consumedLabelShapes.add(node.index());
        }

        // Pass 2 — empty value boxes / placeholders (whole-box fill, the original behaviour). Skip
        // an empty box whose nearest label is a Pass-1 column: those fields are filled inline, so
        // the separate blank box would only double them. Unknown layouts fall back here unchanged.
        Set<Integer> valueBoxLabels = new HashSet<>();
        for (Node node : textNodes) {
            if (!node.empty()) continue;

            Node label = nearestLabel(node, matchLabels);
            if (label != null && consumedLabelShapes.contains(label.index())) {
                continue; // inline column already covers these fields
            }
            String labelText = label != null ? clean(label.text()) : placeholderRole(node.shape());
            if (label == null && labelText == null) {
                continue; // orphan decorative shape — not fillable
            }
            if (label != null) valueBoxLabels.add(label.index());
            slots.add(TemplateSlot.discovered("slide[" + slideIdx + "]/shape[" + node.index() + "]",
                    TemplateParser.guessType(labelText), group, context(group, heading, labelText),
                    capacityChars(node.shape(), node.anchor()), box(slideIdx, node.anchor(), page)));
        }

        // Pass 3 — section headings over empty canvas. A title-like box (standalone OR a section
        // heading wrapped in a group, e.g. "Shareholding structure") with no value box and no content
        // beneath it is invisible to Passes 1–2 because empty space isn't a shape. Synthesize a slot
        // anchored to that empty region so the user can opt the section in — it defaults to PROSE
        // (narrate the data) and can be flipped to a chart in the confirm step. The region's point
        // geometry is encoded in the slot id so write-back can create a box there without a backing
        // shape. matchLabels carries both standalone labels and group section-headings.
        Set<Integer> regionLabels = new HashSet<>();
        for (Node h : matchLabels) {
            if (consumedLabelShapes.contains(h.index()) || valueBoxLabels.contains(h.index())) continue;
            if (!regionLabels.add(h.index())) continue;   // a group + its inner box can share an index
            if (!isSectionHeadingCandidate(h)) continue;
            Rectangle2D region = emptyRegionBelow(h, shapes, page);
            if (region == null) continue;
            String labelText = firstLine(h.text());
            slots.add(TemplateSlot.discovered(regionId(slideIdx, region),
                    TemplateSlot.TYPE_PROSE, group, context(group, heading, labelText),
                    capacityForRegion(region), box(slideIdx, region, page)));
        }
    }

    /** Minimum empty height (points) below a heading to treat the area as a fillable section. */
    private static final double MIN_REGION_HEIGHT_PT = 96;   // ~1.3"
    /** Gap left between the heading and the top of its region. */
    private static final double REGION_TOP_GAP_PT = 8;

    /**
     * A non-empty box that reads like a section title (not chrome, not a colon label). Accepts a
     * group section-heading (no backing shape) as well as a standalone text box.
     */
    private boolean isSectionHeadingCandidate(Node h) {
        if (h.anchor() == null) return false;
        if (h.shape() != null && isChrome(h.shape())) return false;
        String first = firstLine(h.text());
        return !first.isBlank() && first.length() <= 80 && !first.endsWith(":");
    }

    /**
     * The empty rectangle directly under a heading: from just below the heading down to the nearest
     * shape that horizontally overlaps it (or the slide bottom). Returns null when that gap is too
     * short to hold a section — i.e. the heading already has content close beneath it. Width is the
     * heading's span, widened to at least half the slide so a chart/paragraph has room.
     */
    private Rectangle2D emptyRegionBelow(Node h, List<XSLFShape> shapes, Dimension page) {
        if (page == null || page.getWidth() <= 0 || page.getHeight() <= 0) return null;
        Rectangle2D hb = h.anchor();
        double top = hb.getMaxY() + REGION_TOP_GAP_PT;
        double bottom = page.getHeight();
        for (XSLFShape s : shapes) {
            Rectangle2D a = shapeAnchor(s);
            if (a == null || a == hb) continue;
            if (a.getMinY() < hb.getMaxY()) continue;                  // not below the heading
            if (horizontalOverlap(hb, a) < OVERLAP_FRACTION) continue; // not in the heading's column
            bottom = Math.min(bottom, a.getMinY());
        }
        if (bottom - top < MIN_REGION_HEIGHT_PT) return null;

        double pageW = page.getWidth();
        double width = Math.max(hb.getWidth(), pageW * 0.5);
        double cx = hb.getCenterX();
        double x = Math.max(0, Math.min(cx - width / 2, pageW - width));
        double height = Math.min(bottom - top, page.getHeight() * 0.6);
        return new Rectangle2D.Double(x, top, width, height);
    }

    /** Encodes a region's point geometry into its slot id, e.g. {@code slide[1]/region[64,180,448,260]}. */
    private String regionId(int slideIdx, Rectangle2D r) {
        return "slide[" + slideIdx + "]/region[" + (long) Math.round(r.getX()) + ","
                + (long) Math.round(r.getY()) + "," + (long) Math.round(r.getWidth()) + ","
                + (long) Math.round(r.getHeight()) + "]";
    }

    /** Rough character capacity for a synthesized region, from its area (for PROSE narration length). */
    private int capacityForRegion(Rectangle2D r) {
        double charsPerLine = Math.max(1, r.getWidth() / (14 * 0.55));
        double lines = Math.max(1, r.getHeight() / (14 * 1.3));
        return Math.max(120, Math.min(2000, (int) Math.round(charsPerLine * lines)));
    }

    /**
     * Paragraph indices that are empty "Field:" labels — short lines ending in a colon with no
     * value after them. This is the deterministic signal for a fillable inline field, and it
     * deliberately ignores already-filled lines ("Sector: Agriculture"), headings, and prose.
     */
    private List<Integer> labelParagraphIndices(XSLFTextShape shape) {
        List<Integer> idxs = new ArrayList<>();
        List<XSLFTextParagraph> paras = shape.getTextParagraphs();
        for (int k = 0; k < paras.size(); k++) {
            String text = paras.get(k).getText();
            if (text == null) continue;
            String trimmed = text.trim();
            if (trimmed.length() >= 1 && trimmed.length() <= 60 && trimmed.endsWith(":")) {
                idxs.add(k);
            }
        }
        return idxs;
    }

    /** Char capacity for a value appended inline after a label on one line (width minus the label). */
    private int lineCapacity(XSLFTextShape shape, Rectangle2D anchor, String label) {
        if (anchor == null) return 120;
        double fontSize = firstFontSize(shape);
        if (fontSize <= 0) fontSize = 12;
        double charsPerLine = Math.max(1, anchor.getWidth() / (fontSize * 0.55));
        int labelLen = label == null ? 0 : label.length();
        return Math.max(10, Math.min(300, (int) Math.round(charsPerLine) - labelLen));
    }

    private String slideHeadingOf(List<XSLFShape> shapes) {
        List<Node> labels = new ArrayList<>();
        for (int j = 0; j < shapes.size(); j++) {
            if (shapes.get(j) instanceof XSLFTextShape ts && ts.getText() != null && !ts.getText().isBlank()) {
                labels.add(new Node(j, ts, ts.getText(), safeAnchor(ts)));
            }
        }
        return slideHeading(labels);
    }

    private String humanize(String markerName) {
        return markerName.replace('_', ' ').replace('-', ' ').trim();
    }

    /** Concatenated visible text of a group's (possibly nested) text shapes — its section heading. */
    private String groupText(XSLFGroupShape group) {
        StringBuilder sb = new StringBuilder();
        for (XSLFShape child : group.getShapes()) {
            String t = null;
            if (child instanceof XSLFTextShape ts) {
                t = ts.getText();
            } else if (child instanceof XSLFGroupShape nested) {
                t = groupText(nested);
            }
            if (t != null && !t.isBlank()) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(t.trim());
            }
        }
        return sb.toString();
    }

    @Override
    public byte[] writeBack(byte[] bytes, Map<String, String> contentBySlotId) {
        Map<String, String> markerValues = new LinkedHashMap<>();
        contentBySlotId.forEach((id, value) -> {
            if (id.startsWith("marker:")) markerValues.put(id.substring("marker:".length()), value);
        });

        try (XMLSlideShow pptx = new XMLSlideShow(new ByteArrayInputStream(bytes));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            List<XSLFSlide> slides = pptx.getSlides();
            String fillFont = resolveFillFont(pptx);
            for (int i = 0; i < slides.size(); i++) {
                List<XSLFShape> shapes = slides.get(i).getShapes();
                for (int j = 0; j < shapes.size(); j++) {
                    XSLFShape shape = shapes.get(j);
                    if (shape instanceof XSLFTable table) {
                        writeTableCells(table, contentBySlotId, i, j, fillFont);
                        continue;
                    }
                    if (!(shape instanceof XSLFTextShape textShape)) continue;

                    String structuralId = "slide[" + i + "]/shape[" + j + "]";
                    if (contentBySlotId.containsKey(structuralId)) {
                        setText(textShape, contentBySlotId.get(structuralId), fillFont);
                    }
                    writeInlineParagraphs(textShape, contentBySlotId, i, j, fillFont);
                    if (!markerValues.isEmpty()) {
                        replaceMarkers(textShape, markerValues);
                    }
                }
                // Synthesized section regions have no backing shape — create a text box for each
                // PROSE region on this slide from the point geometry encoded in its id.
                createRegionBoxes(slides.get(i), i, contentBySlotId, fillFont);
            }
            pptx.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to write back into PPTX", e);
            throw new RuntimeException("PPTX write-back failed: " + e.getMessage(), e);
        }
    }

    /** Slot id of a synthesized region: {@code slide[i]/region[x,y,w,h]} in points. */
    private static final Pattern REGION_PATTERN =
            Pattern.compile("slide\\[(\\d+)]/region\\[(-?\\d+),(-?\\d+),(\\d+),(\\d+)]");
    /** Slot id of an empty value box: {@code slide[i]/shape[j]}. */
    private static final Pattern SHAPE_PATTERN = Pattern.compile("slide\\[(\\d+)]/shape\\[(\\d+)]");

    /** Creates a fresh text box for every PROSE region id targeting this slide and fills it. */
    private void createRegionBoxes(XSLFSlide slide, int slideIdx, Map<String, String> content, String fillFont) {
        for (Map.Entry<String, String> e : content.entrySet()) {
            Matcher m = REGION_PATTERN.matcher(e.getKey());
            if (!m.matches() || Integer.parseInt(m.group(1)) != slideIdx) continue;
            Rectangle2D anchor = new Rectangle2D.Double(
                    Double.parseDouble(m.group(2)), Double.parseDouble(m.group(3)),
                    Double.parseDouble(m.group(4)), Double.parseDouble(m.group(5)));
            XSLFTextBox box = slide.createTextBox();
            box.setAnchor(anchor);
            setText(box, e.getValue(), fillFont);
        }
    }

    @Override
    public byte[] writeCharts(byte[] bytes, List<ChartPlacement> charts) {
        if (charts == null || charts.isEmpty()) return bytes;
        try (XMLSlideShow pptx = new XMLSlideShow(new ByteArrayInputStream(bytes));
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            List<XSLFSlide> slides = pptx.getSlides();
            for (ChartPlacement chart : charts) {
                if (chart.data() == null || chart.data().isEmpty()) continue;
                int slideIdx = chartSlideIndex(chart.location());
                Rectangle2D anchor = chartAnchor(chart.location(), slides);
                if (slideIdx < 0 || slideIdx >= slides.size() || anchor == null) {
                    log.warn("Skipping chart for unresolved location '{}'", chart.location());
                    continue;
                }
                int pxW = (int) Math.min(1600, Math.max(220, anchor.getWidth() * 2));
                int pxH = (int) Math.min(1200, Math.max(160, anchor.getHeight() * 2));
                byte[] png = ChartImage.renderPng(chart.chartKind(), chart.data(), pxW, pxH);
                if (png.length == 0) continue;
                XSLFPictureData pd = pptx.addPicture(png, PictureData.PictureType.PNG);
                XSLFPictureShape pic = slides.get(slideIdx).createPicture(pd);
                pic.setAnchor(anchor);
            }
            pptx.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to draw charts into PPTX", e);
            return bytes;   // never lose the text-filled document because a chart failed
        }
    }

    /** Slide index of a chart location ({@code slide[i]/region[..]} or {@code slide[i]/shape[j]}). */
    private int chartSlideIndex(String location) {
        if (location == null) return -1;
        Matcher r = REGION_PATTERN.matcher(location);
        if (r.matches()) return Integer.parseInt(r.group(1));
        Matcher s = SHAPE_PATTERN.matcher(location);
        return s.matches() ? Integer.parseInt(s.group(1)) : -1;
    }

    /** On-slide rectangle for a chart: parsed from a region id, or the anchor of a referenced shape. */
    private Rectangle2D chartAnchor(String location, List<XSLFSlide> slides) {
        if (location == null) return null;
        Matcher r = REGION_PATTERN.matcher(location);
        if (r.matches()) {
            return new Rectangle2D.Double(Double.parseDouble(r.group(2)), Double.parseDouble(r.group(3)),
                    Double.parseDouble(r.group(4)), Double.parseDouble(r.group(5)));
        }
        Matcher s = SHAPE_PATTERN.matcher(location);
        if (!s.matches()) return null;
        int i = Integer.parseInt(s.group(1));
        int j = Integer.parseInt(s.group(2));
        if (i < 0 || i >= slides.size()) return null;
        List<XSLFShape> shapes = slides.get(i).getShapes();
        return j >= 0 && j < shapes.size() ? shapeAnchor(shapes.get(j)) : null;
    }

    private static final int SLIDE_WIDTH_PX = 960;

    @Override
    public String renderSlidesHtml(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        try (XMLSlideShow pptx = new XMLSlideShow(new ByteArrayInputStream(bytes))) {
            Dimension page = pptx.getPageSize();
            double pw = page.getWidth() > 0 ? page.getWidth() : 960;
            double ph = page.getHeight() > 0 ? page.getHeight() : 540;
            double scale = SLIDE_WIDTH_PX / pw;
            long slideH = Math.round(ph * scale);

            List<XSLFSlide> slides = pptx.getSlides();
            for (int i = 0; i < slides.size(); i++) {
                sb.append("<div class=\"qs-slide\" style=\"position:relative;width:")
                        .append(SLIDE_WIDTH_PX).append("px;height:").append(slideH)
                        .append("px;background:#fff;margin:0 auto 18px;box-shadow:0 1px 8px rgba(0,0,0,.18);overflow:hidden;\">");
                List<XSLFShape> shapes = slides.get(i).getShapes();
                for (int j = 0; j < shapes.size(); j++) {
                    XSLFShape shape = shapes.get(j);
                    Rectangle2D anchor = shapeAnchor(shape);
                    if (anchor == null) continue;
                    if (shape instanceof XSLFTable table) {
                        renderTableHtml(sb, table, anchor, scale);
                    } else if (shape instanceof XSLFPictureShape pic) {
                        renderPictureHtml(sb, pic, anchor, scale);
                    } else if (shape instanceof XSLFTextShape ts) {
                        renderTextShapeHtml(sb, ts, anchor, scale);
                    }
                }
                sb.append("</div>");
            }
        } catch (Exception e) {
            log.warn("Failed to render PPTX slides", e);
            return "<p style=\"padding:24px;color:#888\">Preview unavailable.</p>";
        }
        return sb.toString();
    }

    private void renderTextShapeHtml(StringBuilder sb, XSLFTextShape ts, Rectangle2D a, double scale) {
        String text = ts.getText();
        if (text == null || text.isBlank()) return;
        double fontPx = firstFontSize(ts) * scale;
        sb.append("<div style=\"").append(boxStyle(a, scale)).append("font-size:").append(round1(fontPx))
                .append("px;line-height:1.15;color:#222;overflow:hidden;\">")
                .append(escape(text).replace("\n", "<br>")).append("</div>");
    }

    /** Renders a picture (logo, or a filled-in chart image) as an inline base64 img at its box. */
    private void renderPictureHtml(StringBuilder sb, XSLFPictureShape pic, Rectangle2D a, double scale) {
        try {
            XSLFPictureData pd = pic.getPictureData();
            if (pd == null || pd.getData() == null) return;
            String mime = pd.getContentType() == null || pd.getContentType().isBlank()
                    ? "image/png" : pd.getContentType();
            String b64 = java.util.Base64.getEncoder().encodeToString(pd.getData());
            sb.append("<img style=\"").append(boxStyle(a, scale))
                    .append("object-fit:contain;\" src=\"data:").append(mime).append(";base64,")
                    .append(b64).append("\" alt=\"\" />");
        } catch (Exception ignored) {
            // a picture we can't read is simply omitted from the preview
        }
    }

    private void renderTableHtml(StringBuilder sb, XSLFTable table, Rectangle2D a, double scale) {
        sb.append("<table style=\"").append(boxStyle(a, scale))
                .append("border-collapse:collapse;font-size:").append(round1(12 * scale)).append("px;\">");
        List<XSLFTableRow> rows = table.getRows();
        for (XSLFTableRow row : rows) {
            sb.append("<tr>");
            for (XSLFTableCell cell : row.getCells()) {
                sb.append("<td style=\"border:1px solid #ccc;padding:2px 4px;vertical-align:top;\">");
                String t = cell.getText();
                sb.append(t == null ? "" : escape(t).replace("\n", "<br>"));
                sb.append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</table>");
    }

    private String boxStyle(Rectangle2D a, double scale) {
        return "position:absolute;left:" + round1(a.getMinX() * scale) + "px;top:" + round1(a.getMinY() * scale)
                + "px;width:" + round1(a.getWidth() * scale) + "px;height:" + round1(a.getHeight() * scale) + "px;";
    }

    private double firstFontSize(XSLFTextShape ts) {
        try {
            for (XSLFTextParagraph p : ts.getTextParagraphs()) {
                for (XSLFTextRun run : p.getTextRuns()) {
                    Double sz = run.getFontSize();
                    if (sz != null && sz > 0) return sz;
                }
            }
        } catch (Exception ignored) {
            // fall through to default
        }
        return 14;
    }

    private Rectangle2D shapeAnchor(XSLFShape shape) {
        try {
            return shape.getAnchor();
        } catch (Exception e) {
            return null;
        }
    }

    private String round1(double v) {
        return String.valueOf(Math.round(v * 10) / 10.0);
    }

    @Override
    public String outputExtension() {
        return "pptx";
    }

    @Override
    public String outputContentType() {
        return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
    }

    // -------------------------------------------------------------------------
    // Discovery helpers
    // -------------------------------------------------------------------------

    private void discoverTableSlots(List<TemplateSlot> slots, XSLFTable table,
                                    int slideIdx, int shapeIdx, String group, String heading, Dimension page) {
        List<XSLFTableRow> rows = table.getRows();
        if (rows.isEmpty()) return;
        List<String> headerRow = rowTexts(rows.get(0));

        for (int r = 0; r < rows.size(); r++) {
            List<XSLFTableCell> cells = rows.get(r).getCells();
            String rowLabel = cells.isEmpty() ? "" : cells.get(0).getText();
            for (int c = 0; c < cells.size(); c++) {
                String cellText = cells.get(c).getText();
                if (cellText != null && !cellText.isBlank()) continue;
                if (r == 0 && c == 0) continue;

                String colHeader = c < headerRow.size() ? headerRow.get(c) : "";
                // Build a clean field name from the row label and/or column header. Joining with
                // " — " only when BOTH are present avoids a dangling "— Implemented actions" (the
                // header-only case), and we drop the "table cell (...)" wrapper that otherwise
                // leaked into the user-facing mark label.
                String row = rowLabel == null ? "" : rowLabel.trim();
                String col = (!colHeader.isBlank() && r > 0) ? colHeader.trim() : "";
                String label = !row.isBlank() && !col.isBlank() ? row + " — " + col
                        : !col.isBlank() ? col
                        : !row.isBlank() ? row
                        : "table cell";
                String ctx = context(group, heading, label);
                slots.add(TemplateSlot.discovered(
                        "slide[" + slideIdx + "]/shape[" + shapeIdx + "]/cell[" + r + "," + c + "]",
                        TemplateParser.guessType(label), group, ctx, 200,
                        cellBox(table, r, c, slideIdx, page)));
            }
        }
    }

    /**
     * The on-slide box of one table cell, summed from the table anchor + column widths + row
     * heights. Falls back to the whole-table box if cell geometry is unavailable.
     */
    private MarkBox cellBox(XSLFTable table, int row, int col, int slideIdx, Dimension page) {
        Rectangle2D tableAnchor = shapeAnchor(table);
        if (tableAnchor == null) return null;
        try {
            double x = tableAnchor.getMinX();
            for (int c = 0; c < col; c++) x += table.getColumnWidth(c);
            double y = tableAnchor.getMinY();
            List<XSLFTableRow> rows = table.getRows();
            for (int r = 0; r < row && r < rows.size(); r++) y += rows.get(r).getHeight();
            double w = table.getColumnWidth(col);
            double h = row < rows.size() ? rows.get(row).getHeight() : tableAnchor.getHeight();
            return box(slideIdx, new Rectangle2D.Double(x, y, w, h), page);
        } catch (Exception e) {
            return box(slideIdx, tableAnchor, page);
        }
    }

    /** Normalizes a shape anchor (points) to a slide-fraction box (0–1) for the review overlay. */
    private MarkBox box(int slideIdx, Rectangle2D anchor, Dimension page) {
        if (anchor == null || page == null || page.getWidth() <= 0 || page.getHeight() <= 0) return null;
        double pw = page.getWidth();
        double ph = page.getHeight();
        return new MarkBox(slideIdx,
                clamp01(anchor.getMinX() / pw), clamp01(anchor.getMinY() / ph),
                clamp01(anchor.getWidth() / pw), clamp01(anchor.getHeight() / ph));
    }

    private static double clamp01(double v) {
        return v < 0 ? 0 : Math.min(v, 1);
    }

    private List<String> rowTexts(XSLFTableRow row) {
        List<String> texts = new ArrayList<>();
        for (XSLFTableCell cell : row.getCells()) {
            texts.add(cell.getText() == null ? "" : cell.getText().trim());
        }
        return texts;
    }

    /** Finds the label box directly above (preferred) or to the left of an empty value box. */
    private Node nearestLabel(Node value, List<Node> labels) {
        if (value.anchor() == null) return null;
        Rectangle2D v = value.anchor();
        Node best = null;
        double bestGap = Double.MAX_VALUE;

        for (Node label : labels) {
            if (label.anchor() == null || label.index() == value.index()) continue;
            Rectangle2D l = label.anchor();

            double aboveGap = v.getMinY() - l.getMaxY();
            if (aboveGap >= -3 && aboveGap <= ABOVE_GAP_PT
                    && horizontalOverlap(l, v) >= OVERLAP_FRACTION && aboveGap < bestGap) {
                best = label;
                bestGap = aboveGap;
                continue;
            }
            double leftGap = v.getMinX() - l.getMaxX();
            double leftScore = leftGap + ABOVE_GAP_PT; // penalise left vs above so above wins ties
            if (leftGap >= -3 && leftGap <= LEFT_GAP_PT
                    && verticalOverlap(l, v) >= OVERLAP_FRACTION && leftScore < bestGap) {
                best = label;
                bestGap = leftScore;
            }
        }
        return best;
    }

    private double horizontalOverlap(Rectangle2D a, Rectangle2D b) {
        double overlap = Math.min(a.getMaxX(), b.getMaxX()) - Math.max(a.getMinX(), b.getMinX());
        double ref = Math.min(a.getWidth(), b.getWidth());
        return ref <= 0 ? 0 : Math.max(0, overlap) / ref;
    }

    private double verticalOverlap(Rectangle2D a, Rectangle2D b) {
        double overlap = Math.min(a.getMaxY(), b.getMaxY()) - Math.max(a.getMinY(), b.getMinY());
        double ref = Math.min(a.getHeight(), b.getHeight());
        return ref <= 0 ? 0 : Math.max(0, overlap) / ref;
    }

    /** Context fallback for a label-less empty box: only placeholders/text boxes are fillable. */
    private String placeholderRole(XSLFTextShape shape) {
        if (shape.getPlaceholder() != null) {
            return switch (shape.getPlaceholder()) {
                case TITLE, CENTERED_TITLE -> "slide title / company name";
                case SUBTITLE -> "subtitle";
                default -> "content area";
            };
        }
        if (shape instanceof XSLFTextBox) return "text box";
        return null; // decorative auto-shape — caller skips it
    }

    /**
     * The slide's section title — the topmost real heading. Deliberately rejects deck chrome that
     * is non-empty but is NOT a heading: footer / slide-number / date placeholders (e.g. the
     * "Quarterly Report - …LP" footer, which otherwise gets injected into every spot's context and
     * misleads the marking model into reporting on the fund LP instead of the subject company), and
     * dangling "Field:" colon-labels (e.g. "Year of investment :", which would poison the
     * deterministic field matcher at fill time). When nothing qualifies, the slide has no heading.
     */
    private String slideHeading(List<Node> labels) {
        Node top = null;
        for (Node label : labels) {
            if (label.anchor() == null || isChrome(label.shape())) continue;
            String first = firstLine(label.text());
            if (first.isBlank() || first.length() > 80 || first.endsWith(":")) continue;
            if (top == null || label.anchor().getMinY() < top.anchor().getMinY()) top = label;
        }
        return top == null ? "" : firstLine(top.text());
    }

    /** True for footer / slide-number / date placeholders — deck chrome, never a section heading. */
    private boolean isChrome(XSLFTextShape shape) {
        if (shape == null) return false;
        Placeholder ph = shape.getPlaceholder();
        return ph == Placeholder.FOOTER || ph == Placeholder.SLIDE_NUMBER || ph == Placeholder.DATETIME;
    }

    private Rectangle2D safeAnchor(XSLFTextShape shape) {
        try {
            return shape.getAnchor();
        } catch (Exception e) {
            return null;
        }
    }

    private List<String> markersIn(String text) {
        List<String> names = new ArrayList<>();
        if (text == null) return names;
        Matcher m = MARKER_PATTERN.matcher(text);
        while (m.find()) names.add(m.group(1));
        return names;
    }

    private String context(String group, String heading, String label) {
        StringBuilder sb = new StringBuilder(group);
        if (heading != null && !heading.isBlank()) sb.append(" \"").append(heading.trim()).append('"');
        if (label != null && !label.isBlank() && !label.equalsIgnoreCase(heading == null ? "" : heading.trim())) {
            sb.append(" — ").append(label.trim());
        }
        return sb.toString();
    }

    // -------------------------------------------------------------------------
    // Write-back helpers
    // -------------------------------------------------------------------------

    /**
     * Writes inline values for {@code slide[i]/shape[j]/para[k]} ids: appends each value after that
     * paragraph's existing "Field:" label, in the same line/box, so the value lands on the label's
     * row. Only the appended value run gets the uniform fill style; the label run keeps its design.
     * Shrink-to-fit is enabled once so a long column scales to the box.
     */
    private void writeInlineParagraphs(XSLFTextShape shape, Map<String, String> content,
                                       int slideIdx, int shapeIdx, String fillFont) {
        List<XSLFTextParagraph> paras = shape.getTextParagraphs();
        boolean wrote = false;
        for (int k = 0; k < paras.size(); k++) {
            String id = "slide[" + slideIdx + "]/shape[" + shapeIdx + "]/para[" + k + "]";
            if (!content.containsKey(id)) continue;
            String value = content.get(id);
            if (value == null) value = "";
            XSLFTextParagraph para = paras.get(k);
            String existing = para.getText() == null ? "" : para.getText();
            String sep = existing.isBlank() || existing.endsWith(" ") ? "" : " ";
            XSLFTextRun valueRun = para.addNewTextRun();
            valueRun.setText(sep + value);
            styleRun(valueRun, fillFont);
            wrote = true;
        }
        if (wrote) shrinkToFit(shape);
    }

    private void writeTableCells(XSLFTable table, Map<String, String> content,
                                 int slideIdx, int shapeIdx, String fillFont) {
        List<XSLFTableRow> rows = table.getRows();
        for (int r = 0; r < rows.size(); r++) {
            List<XSLFTableCell> cells = rows.get(r).getCells();
            for (int c = 0; c < cells.size(); c++) {
                String id = "slide[" + slideIdx + "]/shape[" + shapeIdx + "]/cell[" + r + "," + c + "]";
                if (content.containsKey(id)) setText(cells.get(c), content.get(id), fillFont);
            }
        }
    }

    /**
     * Writes text into a shape/cell, appending after a dangling "Label:". Every run we touch is
     * forced to the uniform fill style (one font, one size, plain black) — we never inherit the
     * box's existing/placeholder formatting, which is what made filled text appear in mismatched
     * sizes and colours. The shape is then set to shrink-to-fit so the value scales to the box.
     */
    private void setText(XSLFTextShape shape, String value, String fillFont) {
        if (value == null) value = "";
        String existing = shape.getText() == null ? "" : shape.getText();
        String out = existing.trim().endsWith(":") ? existing.trim() + " " + value : value;
        // -1 keeps trailing empties so "\n\n" -> ["","",""] (length 3) rather than [] (length 0).
        String[] lines = out.isEmpty() ? new String[]{""} : out.split("\\r?\\n", -1);

        // Take (or create) one run we fully control for the first line. Creating our own run for an
        // empty placeholder is what avoids inheriting its large default size (the "too big" bug).
        XSLFTextRun firstRun = firstRun(shape);
        if (firstRun == null) {
            List<XSLFTextParagraph> paras = shape.getTextParagraphs();
            XSLFTextParagraph para = paras.isEmpty() ? shape.addNewTextParagraph() : paras.get(0);
            firstRun = para.addNewTextRun();
        }
        firstRun.setText(lines[0]);
        styleRun(firstRun, fillFont);

        // Blank any other pre-existing run so stale template text/format never lingers beside ours.
        for (XSLFTextParagraph para : shape.getTextParagraphs()) {
            for (XSLFTextRun run : para.getTextRuns()) {
                if (run != firstRun) run.setText("");
            }
        }

        for (int k = 1; k < lines.length; k++) {
            XSLFTextRun newRun = shape.addNewTextParagraph().addNewTextRun();
            newRun.setText(lines[k]);
            styleRun(newRun, fillFont);
        }

        shrinkToFit(shape);
    }

    private XSLFTextRun firstRun(XSLFTextShape shape) {
        for (XSLFTextParagraph para : shape.getTextParagraphs()) {
            if (!para.getTextRuns().isEmpty()) return para.getTextRuns().get(0);
        }
        return null;
    }

    /** Forces the uniform fill look on one run: deck body font, fixed size, plain black, no bold/italic. */
    private void styleRun(XSLFTextRun run, String fillFont) {
        try {
            run.setFontFamily(fillFont);
            run.setFontSize(FILL_FONT_PT);
            run.setFontColor(FILL_COLOR);
            run.setBold(false);
            run.setItalic(false);
        } catch (Exception ignored) {}
    }

    /**
     * Switches the shape to "shrink text on overflow" (normAutofit) and lets PowerPoint compute the
     * exact scale on open. This both fits long values to the box and stops resize-to-fit shapes from
     * growing into their neighbours. Table cells may not support it — guarded.
     */
    private void shrinkToFit(XSLFTextShape shape) {
        try {
            shape.setTextAutofit(TextShape.TextAutofit.NORMAL);
        } catch (Exception ignored) {}
    }

    /** The deck's own body font, so filled text matches the design; falls back to a safe default. */
    private String resolveFillFont(XMLSlideShow pptx) {
        try {
            for (XSLFSlide slide : pptx.getSlides()) {
                XSLFTheme theme = slide.getTheme();
                if (theme == null) continue;
                String font = theme.getMinorFont();
                if (font != null && !font.isBlank() && !font.startsWith("+")) {
                    return font;
                }
            }
        } catch (Exception ignored) {
            // fall through to default
        }
        return DEFAULT_FILL_FONT;
    }

    /** Estimates the character capacity of a shape from its geometry and font size. */
    private int capacityChars(XSLFTextShape shape, Rectangle2D anchor) {
        if (anchor == null) return 500;
        double fontSize = firstFontSize(shape);
        if (fontSize <= 0) fontSize = 12;
        double charsPerLine = Math.max(1, anchor.getWidth() / (fontSize * 0.55));
        double lines = Math.max(1, anchor.getHeight() / (fontSize * 1.3));
        return Math.max(20, Math.min(2000, (int) Math.round(charsPerLine * lines)));
    }

    private void replaceMarkers(XSLFTextShape shape, Map<String, String> markerValues) {
        for (XSLFTextParagraph para : shape.getTextParagraphs()) {
            List<XSLFTextRun> runs = para.getTextRuns();
            if (runs.isEmpty()) continue;
            String fullText = runs.stream()
                    .map(r -> r.getRawText() == null ? "" : r.getRawText())
                    .reduce("", String::concat);
            String replaced = fullText;
            for (Map.Entry<String, String> e : markerValues.entrySet()) {
                replaced = replaced.replace("{{" + e.getKey() + "}}", e.getValue() == null ? "" : e.getValue());
            }
            if (replaced.equals(fullText)) continue;
            runs.get(0).setText(replaced);
            for (int i = 1; i < runs.size(); i++) runs.get(i).setText("");
        }
    }

    // -------------------------------------------------------------------------
    // Preview / text helpers
    // -------------------------------------------------------------------------

    private String firstLine(String text) {
        String[] parts = text.trim().split("\\r?\\n", 2);
        return parts[0].trim();
    }

    private String clean(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim();
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
