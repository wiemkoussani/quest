package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.service.ai.reporting.IReportExportService;
import com.itextpdf.html2pdf.HtmlConverter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.sl.usermodel.PictureData;
import org.apache.poi.sl.usermodel.ShapeType;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.sl.usermodel.TextShape;
import org.apache.poi.sl.usermodel.VerticalAlignment;
import org.apache.poi.xslf.usermodel.*;
import org.apache.poi.xwpf.usermodel.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Slf4j
@Service
public class ReportExportServiceImpl implements IReportExportService {

    @Override
    public byte[] exportToPdf(String html, String filename) {
        log.info("Exporting report to PDF: {}", filename);

        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            HtmlConverter.convertToPdf(html, os);
            log.info("PDF export completed successfully");
            return os.toByteArray();
        } catch (Exception e) {
            log.error("PDF export failed", e);
            throw new RuntimeException("PDF export failed: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] exportToWord(String html, String filename) {
        log.info("Exporting report to Word: {}", filename);

        try (ByteArrayOutputStream wordStream = new ByteArrayOutputStream()) {
            XWPFDocument document = new XWPFDocument();

            // Parse HTML
            org.jsoup.nodes.Document doc = Jsoup.parse(html);

            // Extract and add title
            Elements titleElements = doc.select("h1");
            if (!titleElements.isEmpty()) {
                XWPFParagraph titlePara = document.createParagraph();
                XWPFRun titleRun = titlePara.createRun();
                titleRun.setText(titleElements.first().text());
                titleRun.setFontSize(18);
                titleRun.setBold(true);
            }

            // Extract and add date
            Elements dateElements = doc.select(".report-date");
            if (!dateElements.isEmpty()) {
                XWPFParagraph datePara = document.createParagraph();
                XWPFRun dateRun = datePara.createRun();
                dateRun.setText(dateElements.first().text());
                dateRun.setFontSize(10);
            }

            // Extract and add table of contents
            Elements tocElements = doc.select(".table-of-contents");
            if (!tocElements.isEmpty()) {
                XWPFParagraph tocHeader = document.createParagraph();
                XWPFRun tocHeaderRun = tocHeader.createRun();
                tocHeaderRun.setText("Table of Contents");
                tocHeaderRun.setBold(true);

                Elements tocItems = tocElements.select("li");
                for (Element item : tocItems) {
                    XWPFParagraph tocItem = document.createParagraph();
                    tocItem.setIndentationLeft(200);
                    XWPFRun tocItemRun = tocItem.createRun();
                    tocItemRun.setText(item.text());
                }
            }

            // Extract and add sections
            Elements sections = doc.select(".section");
            for (Element section : sections) {
                Elements sectionTitle = section.select("h2");
                if (!sectionTitle.isEmpty()) {
                    XWPFParagraph sectionTitlePara = document.createParagraph();
                    XWPFRun sectionTitleRun = sectionTitlePara.createRun();
                    sectionTitleRun.setText(sectionTitle.first().text());
                    sectionTitleRun.setFontSize(14);
                    sectionTitleRun.setBold(true);
                }

                Elements content = section.select(".section-content");
                if (!content.isEmpty()) {
                    Elements paragraphs = content.select("p");
                    for (Element p : paragraphs) {
                        if (!p.text().trim().isEmpty()) {
                            XWPFParagraph para = document.createParagraph();
                            XWPFRun run = para.createRun();
                            run.setText(p.text());
                        }
                    }
                }
            }

            document.write(wordStream);
            document.close();
            log.info("Word export completed successfully");
            return wordStream.toByteArray();

        } catch (Exception e) {
            log.error("Word export failed", e);
            throw new RuntimeException("Word export failed: " + e.getMessage());
        }
    }

    // ── PPTX export ──────────────────────────────────────────────────────────
    // The deck mirrors the HTML report: theme colors and fonts are read from the report's own
    // embedded CSS (the export API receives only the HTML), tables become real slide tables,
    // chart <img>s are re-embedded as pictures, and content that outgrows a slide flows onto a
    // continuation slide instead of overflowing the frame.

    private static final int SLIDE_W = 960, SLIDE_H = 540;      // 16:9, in points
    private static final double MARGIN = 42, CONTENT_W = SLIDE_W - 2 * MARGIN;
    private static final double CONTENT_TOP = 88, CONTENT_BOTTOM = SLIDE_H - 24;
    private static final double PROSE_CHARS_PER_LINE = 105, PROSE_LINE_H = 18;
    private static final double TABLE_ROW_H = 24, TABLE_HEADER_H = 26;

    private static final java.util.regex.Pattern CSS_GRADIENT = java.util.regex.Pattern.compile(
            "linear-gradient\\(135deg,\\s*(#[0-9a-fA-F]{6})\\s*0%,\\s*(#[0-9a-fA-F]{6})\\s*100%");
    private static final java.util.regex.Pattern CSS_BODY_FONT = java.util.regex.Pattern.compile(
            "body\\s*\\{[^}]*font-family:\\s*([^;}]+)", java.util.regex.Pattern.DOTALL);

    /** Mutable render cursor: the slide being filled and the next free vertical position on it. */
    private static final class Cursor {
        XSLFSlide slide;
        double y;
    }

    @Override
    public byte[] exportToPptx(String html, String filename) {
        log.info("Exporting report to PPTX: {}", filename);

        try (XMLSlideShow pptx = new XMLSlideShow();
             ByteArrayOutputStream os = new ByteArrayOutputStream()) {

            pptx.setPageSize(new Dimension(SLIDE_W, SLIDE_H));

            Document doc = Jsoup.parse(html);
            Color primary = cssGradientColor(html, 1, new Color(0x1F, 0x4E, 0x79));
            Color accent = cssGradientColor(html, 2, new Color(0x2E, 0x86, 0xC1));
            String bodyFont = cssBodyFont(html);
            Color bodyText = new Color(0x33, 0x33, 0x33);

            String reportTitle = doc.select("h1").text();
            String reportDate = doc.select(".report-date").text();
            Elements sections = doc.select(".section");

            buildTitleSlide(pptx, reportTitle, reportDate, primary, accent, bodyFont);
            buildContentsSlide(pptx, sections, primary, accent, bodyFont, bodyText);

            for (Element section : sections) {
                String sectionTitle = section.select("h2").text();
                Cursor cur = new Cursor();
                startSectionSlide(pptx, cur, sectionTitle, primary, accent, bodyFont);

                Element content = section.selectFirst(".section-content");
                if (content == null) continue;
                List<String[]> proseBuffer = new java.util.ArrayList<>();   // [kind, text]
                for (Element child : content.children()) {
                    switch (child.tagName()) {
                        case "p" -> {
                            if (!child.text().isBlank()) proseBuffer.add(new String[]{"p", child.text()});
                        }
                        case "h3", "h4" -> {
                            if (!child.text().isBlank()) proseBuffer.add(new String[]{"h", child.text()});
                        }
                        case "table" -> {
                            flushProse(pptx, cur, proseBuffer, sectionTitle, primary, accent, bodyFont, bodyText);
                            renderTable(pptx, cur, child, sectionTitle, primary, accent, bodyFont, bodyText);
                        }
                        case "div" -> {
                            Element img = child.selectFirst("img");
                            if (img == null) break;
                            flushProse(pptx, cur, proseBuffer, sectionTitle, primary, accent, bodyFont, bodyText);
                            Element caption = child.selectFirst("h4");
                            renderChart(pptx, cur, img, caption == null ? "" : caption.text(),
                                    sectionTitle, primary, accent, bodyFont, bodyText);
                        }
                        default -> { /* ignore layout noise */ }
                    }
                }
                flushProse(pptx, cur, proseBuffer, sectionTitle, primary, accent, bodyFont, bodyText);
            }

            pptx.write(os);
            log.info("PPTX export completed successfully");
            return os.toByteArray();

        } catch (Exception e) {
            log.error("PPTX export failed", e);
            throw new RuntimeException("PPTX export failed: " + e.getMessage(), e);
        }
    }

    private void buildTitleSlide(XMLSlideShow pptx, String title, String date,
                                 Color primary, Color accent, String font) {
        XSLFSlide slide = pptx.createSlide();
        fillRect(slide, 0, 0, SLIDE_W, SLIDE_H, primary);
        fillRect(slide, 0, 368, SLIDE_W, 5, accent);
        Color onPrimary = isLight(primary) ? new Color(0x11, 0x11, 0x11) : Color.WHITE;

        XSLFTextBox titleBox = textBox(slide, MARGIN, 170, CONTENT_W, 150);
        XSLFTextParagraph tp = titleBox.addNewTextParagraph();
        tp.setTextAlign(TextParagraph.TextAlign.CENTER);
        run(tp, title, font, 32, true, onPrimary);

        XSLFTextBox dateBox = textBox(slide, MARGIN, 392, CONTENT_W, 30);
        XSLFTextParagraph dp = dateBox.addNewTextParagraph();
        dp.setTextAlign(TextParagraph.TextAlign.CENTER);
        run(dp, date, font, 14, false, onPrimary);
    }

    private void buildContentsSlide(XMLSlideShow pptx, Elements sections,
                                    Color primary, Color accent, String font, Color bodyText) {
        Cursor cur = new Cursor();
        startSectionSlide(pptx, cur, "Contents", primary, accent, font);
        XSLFTextBox box = textBox(cur.slide, MARGIN, cur.y, CONTENT_W, CONTENT_BOTTOM - cur.y);
        int n = 1;
        for (Element section : sections) {
            XSLFTextParagraph p = box.addNewTextParagraph();
            p.setSpaceAfter(-10d);   // negative = points (positive would be % of line height)
            run(p, n + ".  ", font, 16, true, accent);
            run(p, section.select("h2").text(), font, 16, false, bodyText);
            n++;
        }
    }

    /** Starts a fresh slide with the accent top band and the section title; cursor set below them. */
    private void startSectionSlide(XMLSlideShow pptx, Cursor cur, String title,
                                   Color primary, Color accent, String font) {
        cur.slide = pptx.createSlide();
        cur.y = CONTENT_TOP;
        fillRect(cur.slide, 0, 0, SLIDE_W, 6, accent);
        XSLFTextBox titleBox = textBox(cur.slide, MARGIN, 20, CONTENT_W, 56);
        titleBox.setTextAutofit(TextShape.TextAutofit.NORMAL);
        XSLFTextParagraph tp = titleBox.addNewTextParagraph();
        run(tp, title, font, 23, true, primary);
    }

    /** Renders buffered prose/subheading lines, breaking to a continuation slide when out of room. */
    private void flushProse(XMLSlideShow pptx, Cursor cur, List<String[]> buffer, String sectionTitle,
                            Color primary, Color accent, String font, Color bodyText) {
        if (buffer.isEmpty()) return;
        double needed = 0;
        for (String[] item : buffer) {
            needed += item[0].equals("h") ? 26
                    : Math.ceil(item[1].length() / PROSE_CHARS_PER_LINE) * PROSE_LINE_H + 8;
        }
        if (cur.y + Math.min(needed, 120) > CONTENT_BOTTOM) {
            startSectionSlide(pptx, cur, sectionTitle + " (cont.)", primary, accent, font);
        }
        double h = Math.min(needed + 8, CONTENT_BOTTOM - cur.y);
        XSLFTextBox box = textBox(cur.slide, MARGIN, cur.y, CONTENT_W, h);
        box.setTextAutofit(TextShape.TextAutofit.NORMAL);   // PowerPoint shrinks if the estimate is short
        for (String[] item : buffer) {
            XSLFTextParagraph p = box.addNewTextParagraph();
            if (item[0].equals("h")) {
                p.setSpaceBefore(-6d);
                p.setSpaceAfter(-4d);
                run(p, item[1], font, 15, true, accent);
            } else {
                p.setSpaceAfter(-8d);
                run(p, item[1], font, 13, false, bodyText);
            }
        }
        cur.y += h + 6;
        buffer.clear();
    }

    /** Renders an HTML table as a styled slide table (header fill + zebra rows, no gridline clutter). */
    private void renderTable(XMLSlideShow pptx, Cursor cur, Element tableEl, String sectionTitle,
                             Color primary, Color accent, String font, Color bodyText) {
        List<List<String>> header = new java.util.ArrayList<>();
        List<List<String>> rows = new java.util.ArrayList<>();
        for (Element tr : tableEl.select("tr")) {
            List<String> cells = new java.util.ArrayList<>();
            boolean isHeader = !tr.select("th").isEmpty();
            for (Element cell : tr.select("th, td")) cells.add(cell.text());
            if (cells.isEmpty()) continue;
            (isHeader ? header : rows).add(cells);
        }
        if (rows.isEmpty()) return;
        int cols = (header.isEmpty() ? rows.get(0) : header.get(0)).size();

        // Key-value tables read best compact; record tables use the full width.
        double width = cols == 2 ? Math.min(520, CONTENT_W) : CONTENT_W;
        double headerH = header.isEmpty() ? 0 : header.size() * TABLE_HEADER_H;
        Color onPrimary = isLight(primary) ? new Color(0x11, 0x11, 0x11) : Color.WHITE;

        // Long tables are rendered in slide-sized chunks, the header repeated on each chunk.
        int idx = 0;
        while (idx < rows.size()) {
            if (cur.y + headerH + 2 * TABLE_ROW_H > CONTENT_BOTTOM) {
                startSectionSlide(pptx, cur, sectionTitle + " (cont.)", primary, accent, font);
            }
            int fit = (int) Math.floor((CONTENT_BOTTOM - cur.y - headerH) / TABLE_ROW_H);
            fit = Math.max(1, Math.min(fit, rows.size() - idx));
            double chunkH = headerH + fit * TABLE_ROW_H;

            XSLFTable table = cur.slide.createTable();
            table.setAnchor(new Rectangle2D.Double(MARGIN, cur.y, width, chunkH));
            for (List<String> cells : header) {
                XSLFTableRow row = table.addRow();
                row.setHeight(TABLE_HEADER_H);
                for (int c = 0; c < cols; c++) {
                    tableCell(row.addCell(), c < cells.size() ? cells.get(c) : "", font, true, onPrimary, primary);
                }
            }
            for (int i = 0; i < fit; i++) {
                List<String> cells = rows.get(idx + i);
                XSLFTableRow row = table.addRow();
                row.setHeight(TABLE_ROW_H);
                Color zebra = i % 2 == 0 ? Color.WHITE : new Color(0xF2, 0xF4, 0xF7);
                for (int c = 0; c < cols; c++) {
                    tableCell(row.addCell(), c < cells.size() ? cells.get(c) : "", font, false, bodyText, zebra);
                }
            }
            for (int c = 0; c < cols; c++) table.setColumnWidth(c, columnWidth(width, cols, c));
            cur.y += chunkH + 14;
            idx += fit;
        }
    }

    /** First column (labels/names) gets more room than the value columns. */
    private static double columnWidth(double total, int cols, int col) {
        if (cols <= 1) return total;
        double first = total * (cols == 2 ? 0.5 : 0.4);
        return col == 0 ? first : (total - first) / (cols - 1);
    }

    /** Re-embeds a base64 chart <img> as a centred picture with its caption. */
    private void renderChart(XMLSlideShow pptx, Cursor cur, Element img, String caption,
                             String sectionTitle, Color primary, Color accent, String font, Color bodyText) {
        String src = img.attr("src");
        int comma = src.indexOf("base64,");
        if (comma < 0) return;
        byte[] png;
        try {
            png = java.util.Base64.getDecoder().decode(src.substring(comma + 7));
        } catch (IllegalArgumentException e) {
            return;
        }
        double capH = caption.isBlank() ? 0 : 24;
        double w = 520, h = 334;   // chart PNGs are rendered 560×360 — keep the aspect
        if (cur.y + capH + h > CONTENT_BOTTOM) {
            startSectionSlide(pptx, cur, sectionTitle + " (cont.)", primary, accent, font);
        }
        double maxH = CONTENT_BOTTOM - cur.y - capH;
        if (h > maxH) {
            w = w * maxH / h;
            h = maxH;
        }
        if (!caption.isBlank()) {
            XSLFTextBox cap = textBox(cur.slide, MARGIN, cur.y, CONTENT_W, 22);
            run(cap.addNewTextParagraph(), caption, font, 14, true, bodyText);
            cur.y += capH;
        }
        try {
            XSLFPictureData pd = pptx.addPicture(png, PictureData.PictureType.PNG);
            XSLFPictureShape pic = cur.slide.createPicture(pd);
            pic.setAnchor(new Rectangle2D.Double((SLIDE_W - w) / 2, cur.y, w, h));
            cur.y += h + 12;
        } catch (Exception e) {
            log.warn("Skipping chart image in PPTX export: {}", e.getMessage());
        }
    }

    // ── low-level shape helpers ──────────────────────────────────────────────

    private static void fillRect(XSLFSlide slide, double x, double y, double w, double h, Color color) {
        XSLFAutoShape rect = slide.createAutoShape();
        rect.setShapeType(ShapeType.RECT);
        rect.setAnchor(new Rectangle2D.Double(x, y, w, h));
        rect.setFillColor(color);
        rect.setLineColor(null);
    }

    private static XSLFTextBox textBox(XSLFSlide slide, double x, double y, double w, double h) {
        XSLFTextBox box = slide.createTextBox();
        box.setAnchor(new Rectangle2D.Double(x, y, w, h));
        return box;
    }

    private static void run(XSLFTextParagraph p, String text, String font, double size,
                            boolean bold, Color color) {
        XSLFTextRun r = p.addNewTextRun();
        r.setText(text == null ? "" : text);
        r.setFontFamily(font);
        r.setFontSize(size);
        r.setBold(bold);
        r.setFontColor(color);
    }

    private static void tableCell(XSLFTableCell cell, String text, String font,
                                  boolean bold, Color textColor, Color fill) {
        cell.setFillColor(fill);
        cell.setVerticalAlignment(VerticalAlignment.MIDDLE);
        cell.setLeftInset(6);
        cell.setRightInset(6);
        XSLFTextParagraph p = cell.addNewTextParagraph();
        XSLFTextRun r = p.addNewTextRun();
        r.setText(text == null ? "" : text);
        r.setFontFamily(font);
        r.setFontSize(11d);
        r.setBold(bold);
        r.setFontColor(textColor);
    }

    /** Primary/accent from the report header's own CSS gradient — the HTML is the style contract. */
    private static Color cssGradientColor(String html, int group, Color fallback) {
        java.util.regex.Matcher m = CSS_GRADIENT.matcher(html);
        if (!m.find()) return fallback;
        try {
            return Color.decode(m.group(group));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String cssBodyFont(String html) {
        java.util.regex.Matcher m = CSS_BODY_FONT.matcher(html);
        if (!m.find()) return "Calibri";
        String first = m.group(1).split(",")[0].trim().replaceAll("['\"]", "");
        return first.isBlank() ? "Calibri" : first;
    }

    private static boolean isLight(Color c) {
        return 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue() > 186;
    }
}
