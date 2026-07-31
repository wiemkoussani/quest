package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.dto.monitoring.MonitoringAnalysisDTO;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;

import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.PdfCanvas;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


@Service
@Slf4j
public class MonitoringReportExportService {

    @Value("${user.timezone:Africa/Tunis}")
    private String userTimezone;

    private static final DeviceRgb COLOR_NAVY       = new DeviceRgb(0x0D, 0x2B, 0x55);
    private static final DeviceRgb COLOR_ACCENT     = new DeviceRgb(0x1A, 0x73, 0xC8);
    private static final DeviceRgb COLOR_LIGHT_GRAY = new DeviceRgb(0xF5, 0xF6, 0xF8);
    private static final DeviceRgb COLOR_BORDER     = new DeviceRgb(0xD8, 0xDE, 0xE6);
    private static final DeviceRgb COLOR_TEXT_MUTED = new DeviceRgb(0x6B, 0x72, 0x80);

    private static final DeviceRgb COLOR_HIGH_BG    = new DeviceRgb(0xFE, 0xE2, 0xE2);
    private static final DeviceRgb COLOR_HIGH_FG    = new DeviceRgb(0x99, 0x1B, 0x1B);
    private static final DeviceRgb COLOR_MED_BG     = new DeviceRgb(0xFF, 0xED, 0xC2);
    private static final DeviceRgb COLOR_MED_FG     = new DeviceRgb(0x92, 0x40, 0x09);
    private static final DeviceRgb COLOR_WATCH_BG   = new DeviceRgb(0xE0, 0xF2, 0xFE);
    private static final DeviceRgb COLOR_WATCH_FG   = new DeviceRgb(0x07, 0x5E, 0x86);

    private static final DeviceRgb COLOR_RISK_STRIP = new DeviceRgb(0xDC, 0x26, 0x26);
    private static final DeviceRgb COLOR_OPP_STRIP  = new DeviceRgb(0x16, 0xA3, 0x4A);

    private static final DeviceRgb COLOR_SWOT_S     = new DeviceRgb(0xD1, 0xFA, 0xE5);
    private static final DeviceRgb COLOR_SWOT_W     = new DeviceRgb(0xFE, 0xE2, 0xE2);
    private static final DeviceRgb COLOR_SWOT_O     = new DeviceRgb(0xDB, 0xEA, 0xFE);
    private static final DeviceRgb COLOR_SWOT_T     = new DeviceRgb(0xFF, 0xED, 0xC2);

    private static final DeviceRgb COLOR_SWOT_S_HDR = new DeviceRgb(0x05, 0x96, 0x69);
    private static final DeviceRgb COLOR_SWOT_W_HDR = new DeviceRgb(0xDC, 0x26, 0x26);
    private static final DeviceRgb COLOR_SWOT_O_HDR = new DeviceRgb(0x1D, 0x4E, 0xD8);
    private static final DeviceRgb COLOR_SWOT_T_HDR = new DeviceRgb(0xB4, 0x5A, 0x09);

    private static final DeviceRgb COLOR_HERO_MUTED = new DeviceRgb(0x9E, 0xB6, 0xD8);

    private static final float MARGIN_H = 48f;
    private static final float MARGIN_V = 56f;

    private static final float COVER_HERO_BOTTOM = 560f;
    private static final float COVER_ACCENT_H = 4f;
    private static final float COVER_FOOTER_H = 42f;

    public byte[] export(String companyName, MonitoringAnalysisReport report) throws IOException {
        log.info("[Export] Generating PDF report — company={}", companyName);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(baos);
             PdfDocument pdf = new PdfDocument(writer);
             Document doc = new Document(pdf, PageSize.A4, false)) {

            doc.setMargins(MARGIN_V, MARGIN_H, MARGIN_V, MARGIN_H);

            Fonts fonts = new Fonts();

            buildCover(doc, fonts, companyName, report);
            buildAnalysisSection(doc, fonts, report.analysis());
            buildSwotSection(doc, fonts, report.analysis());
            buildAlertsSection(doc, fonts, report.alerts());

            doc.flush();

            paintCoverDecorations(pdf, fonts);

            int total = pdf.getNumberOfPages();
            for (int i = 2; i <= total; i++) {
                PdfCanvas canvas = new PdfCanvas(pdf.getPage(i), true);
                canvas.beginText()
                        .setFontAndSize(fonts.regularKernel, 8f)
                        .moveText(PageSize.A4.getWidth() / 2 - 20, 28)
                        .showText("Page " + i + " of " + total)
                        .endText()
                        .release();
            }
        }

        log.info("[Export] PDF generated — company={} bytes={}", companyName, baos.size());
        return baos.toByteArray();
    }

    private void buildCover(Document doc, Fonts f, String companyName, MonitoringAnalysisReport report) {
        List<Alert> alerts = report.alerts();
        long riskCount = alerts == null ? 0
                : alerts.stream().filter(a -> "risk".equalsIgnoreCase(a.type())).count();
        long oppCount = alerts == null ? 0
                : alerts.stream().filter(a -> "opportunity".equalsIgnoreCase(a.type())).count();
        String riskLevel = report.analysis() != null && report.analysis().getRiskLevel() != null
                && !report.analysis().getRiskLevel().isBlank()
                ? report.analysis().getRiskLevel() : "N/A";

        // Hero text sits on the full-bleed navy block painted in paintCoverDecorations;
        // the Div height pins the following content just below that block.
        Div hero = new Div().setHeight(PageSize.A4.getHeight() - MARGIN_V - COVER_HERO_BOTTOM);

        hero.add(new Paragraph("MONITORING REPORT")
                .setFont(f.bold)
                .setFontSize(9f)
                .setFontColor(COLOR_HERO_MUTED)
                .setCharacterSpacing(3f)
                .setMarginTop(40f)
                .setMarginBottom(0));

        hero.add(new Paragraph(safe(companyName))
                .setFont(f.bold)
                .setFontSize(32f)
                .setFontColor(ColorConstants.WHITE)
                .setMarginTop(14f)
                .setMarginBottom(0));

        hero.add(new Div()
                .setWidth(56f)
                .setHeight(3f)
                .setBackgroundColor(COLOR_ACCENT)
                .setMarginTop(18f));

        hero.add(new Paragraph("Strategic Analysis   ·   SWOT   ·   Alerts")
                .setFont(f.regular)
                .setFontSize(9.5f)
                .setFontColor(COLOR_HERO_MUTED)
                .setCharacterSpacing(0.5f)
                .setMarginTop(16f)
                .setMarginBottom(0));

        doc.add(hero);
        doc.add(spacer(36f));

        String date = ZonedDateTime.now(ZoneId.of(userTimezone))
                .format(DateTimeFormatter.ofPattern("dd MMMM yyyy · HH:mm"));

        Table meta = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(12f);
        meta.addCell(borderlessCell(new Paragraph("REPORT SNAPSHOT")
                .setFont(f.bold)
                .setFontSize(8f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setCharacterSpacing(2f)
                .setMargin(0)));
        meta.addCell(borderlessCell(new Paragraph("Prepared " + date)
                .setFont(f.regular)
                .setFontSize(8.5f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMargin(0)));
        doc.add(meta);

        DeviceRgb riskColor;
        if ("Critical".equalsIgnoreCase(riskLevel) || "High".equalsIgnoreCase(riskLevel)) {
            riskColor = COLOR_RISK_STRIP;
        } else if ("Low".equalsIgnoreCase(riskLevel)) {
            riskColor = COLOR_OPP_STRIP;
        } else {
            riskColor = COLOR_NAVY;
        }

        Table stats = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1}))
                .setWidth(UnitValue.createPercentValue(100));
        stats.addCell(statCell(f, riskLevel.toUpperCase(), "OVERALL RISK LEVEL", riskColor, 12f));
        stats.addCell(statCell(f, String.valueOf(riskCount), "RISK ALERTS", COLOR_RISK_STRIP, 6f));
        stats.addCell(statCell(f, String.valueOf(oppCount), "OPPORTUNITY ALERTS", COLOR_OPP_STRIP, 0f));
        doc.add(stats);

        doc.add(spacer(36f));

        doc.add(new Paragraph("IN THIS REPORT")
                .setFont(f.bold)
                .setFontSize(8f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setCharacterSpacing(2f)
                .setMarginBottom(8f));
        doc.add(divider());
        doc.add(spacer(16f));

        contentsRow(doc, f, "01", "Strategic Analysis",
                "Overall assessment of recent signals and their strategic impact on the company.");
        contentsRow(doc, f, "02", "SWOT Analysis",
                "Strengths, weaknesses, opportunities and threats identified from monitored sources.");
        contentsRow(doc, f, "03", "Alerts",
                riskCount + " risk and " + oppCount + " opportunity signals with recommended actions.");

        doc.add(new AreaBreak());
    }

    private Cell statCell(Fonts f, String value, String label, DeviceRgb valueColor, float gapRight) {
        Div card = new Div()
                .setBackgroundColor(COLOR_LIGHT_GRAY)
                .setBorder(new SolidBorder(COLOR_BORDER, 1f))
                .setBorderTop(new SolidBorder(COLOR_ACCENT, 2.5f))
                .setPadding(14f);

        card.add(new Paragraph(label)
                .setFont(f.regular)
                .setFontSize(7.5f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setCharacterSpacing(1.2f)
                .setMarginBottom(8f)
                .setMarginTop(0));

        card.add(new Paragraph(safe(value))
                .setFont(f.bold)
                .setFontSize(19f)
                .setFontColor(valueColor)
                .setMargin(0));

        return new Cell()
                .add(card)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0)
                .setPaddingRight(gapRight);
    }

    private void contentsRow(Document doc, Fonts f, String number, String title, String description) {
        Table row = new Table(UnitValue.createPercentArray(new float[]{0.08f, 0.92f}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(14f);

        row.addCell(new Cell()
                .add(new Paragraph(number)
                        .setFont(f.bold)
                        .setFontSize(13f)
                        .setFontColor(COLOR_ACCENT)
                        .setMargin(0))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0));

        Cell text = new Cell()
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0);
        text.add(new Paragraph(title)
                .setFont(f.bold)
                .setFontSize(11f)
                .setFontColor(COLOR_NAVY)
                .setMarginBottom(3f)
                .setMarginTop(0));
        text.add(new Paragraph(description)
                .setFont(f.regular)
                .setFontSize(8.5f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setMultipliedLeading(1.4f)
                .setMargin(0));
        row.addCell(text);

        doc.add(row);
    }

    private Cell borderlessCell(Paragraph p) {
        return new Cell()
                .add(p)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0)
                .setVerticalAlignment(VerticalAlignment.BOTTOM);
    }

    private void paintCoverDecorations(PdfDocument pdf, Fonts f) {
        com.itextpdf.kernel.pdf.PdfPage cover = pdf.getPage(1);
        float w = PageSize.A4.getWidth();
        float h = PageSize.A4.getHeight();

        PdfCanvas bg = new PdfCanvas(cover.newContentStreamBefore(), cover.getResources(), pdf);
        bg.saveState()
                .setFillColor(COLOR_NAVY)
                .rectangle(0, COVER_HERO_BOTTOM, w, h - COVER_HERO_BOTTOM)
                .fill()
                .setFillColor(COLOR_ACCENT)
                .rectangle(0, COVER_HERO_BOTTOM - COVER_ACCENT_H, w, COVER_ACCENT_H)
                .fill()
                .setFillColor(COLOR_NAVY)
                .rectangle(0, 0, w, COVER_FOOTER_H)
                .fill()
                .restoreState();
        bg.release();

        String footerText = "CONFIDENTIAL  ·  FOR INTERNAL USE ONLY";
        float footerSize = 7.5f;
        float textWidth = f.bold.getWidth(footerText, footerSize);

        PdfCanvas fg = new PdfCanvas(cover, true);
        fg.beginText()
                .setFontAndSize(f.bold, footerSize)
                .setColor(ColorConstants.WHITE, true)
                .moveText((w - textWidth) / 2, (COVER_FOOTER_H - footerSize) / 2 + 2f)
                .showText(footerText)
                .endText()
                .release();
    }

    private void buildAnalysisSection(Document doc, Fonts f, MonitoringAnalysisDTO analysis) {
        if (analysis == null) return;

        sectionHeader(doc, f, "01", "Strategic Analysis");

        if (analysis.getAnalysis() != null && !analysis.getAnalysis().isBlank()) {
            Table card = analysisCard(f, analysis.getAnalysis(), analysis.getRiskLevel());
            doc.add(card);
        }

        doc.add(spacer(24f));
    }

    private void buildSwotSection(Document doc, Fonts f, MonitoringAnalysisDTO analysis) {
        if (analysis == null) return;

        sectionHeader(doc, f, "02", "SWOT Analysis");

        Table swot = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(32f);

        swot.addCell(swotCell(f, "Strengths", analysis.getStrengths(), COLOR_SWOT_S, COLOR_SWOT_S_HDR));
        swot.addCell(swotCell(f, "Weaknesses", analysis.getWeaknesses(), COLOR_SWOT_W, COLOR_SWOT_W_HDR));
        swot.addCell(swotCell(f, "Opportunities", analysis.getOpportunities(), COLOR_SWOT_O, COLOR_SWOT_O_HDR));
        swot.addCell(swotCell(f, "Threats", analysis.getThreats(), COLOR_SWOT_T, COLOR_SWOT_T_HDR));

        doc.add(swot);
    }

    private void buildAlertsSection(Document doc, Fonts f, List<Alert> alerts) {
        if (alerts == null || alerts.isEmpty()) return;

        sectionHeader(doc, f, "03", "Alerts");

        long riskCount = alerts.stream().filter(a -> "risk".equalsIgnoreCase(a.type())).count();
        long oppCount = alerts.stream().filter(a -> "opportunity".equalsIgnoreCase(a.type())).count();

        doc.add(new Paragraph(riskCount + " risk alert" + (riskCount != 1 ? "s" : "") +
                "  ·  " + oppCount + " opportunity alert" + (oppCount != 1 ? "s" : ""))
                .setFont(f.regular)
                .setFontSize(9f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setMarginBottom(20f));

        for (Alert alert : alerts) {
            doc.add(alertCard(f, alert));
            doc.add(spacer(14f));
        }
    }

    private void sectionHeader(Document doc, Fonts f, String number, String title) {
        doc.add(spacer(8f));

        Table header = new Table(UnitValue.createPercentArray(new float[]{0.06f, 0.94f}))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(20f);

        Cell pill = new Cell()
                .add(new Paragraph(number)
                        .setFont(f.bold)
                        .setFontSize(10f)
                        .setFontColor(ColorConstants.WHITE)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMargin(0))
                .setBackgroundColor(COLOR_ACCENT)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(6f)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
        header.addCell(pill);

        Cell titleCell = new Cell()
                .add(new Paragraph(title)
                        .setFont(f.bold)
                        .setFontSize(18f)
                        .setFontColor(COLOR_NAVY)
                        .setMargin(0))
                .setPaddingLeft(14f)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
        header.addCell(titleCell);

        doc.add(header);
        doc.add(divider());
        doc.add(spacer(20f));
    }

    private Table analysisCard(Fonts f, String text, String riskLevel) {
        Table card = new Table(UnitValue.createPercentArray(new float[]{0.72f, 0.28f}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBackgroundColor(COLOR_LIGHT_GRAY)
                .setBorder(new SolidBorder(COLOR_BORDER, 1f));

        Cell left = new Cell()
                .add(new Paragraph(safe(text))
                        .setFont(f.regular)
                        .setFontSize(10.5f)
                        .setFontColor(COLOR_NAVY)
                        .setMultipliedLeading(1.5f)
                        .setMargin(0))
                .setPadding(20f)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);
        card.addCell(left);

        Cell right = new Cell()
                .setPadding(20f)
                .setBorderLeft(new SolidBorder(COLOR_BORDER, 1f))
                .setBorderTop(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderRight(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderBottom(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);

        right.add(tagLabel(f, "RISK LEVEL"));
        right.add(riskTag(f, riskLevel));

        card.addCell(right);
        return card;
    }

    private Cell swotCell(Fonts f, String title, List<String> items, DeviceRgb bg, DeviceRgb titleColor) {
        Cell cell = new Cell()
                .setBackgroundColor(bg)
                .setPadding(18f)
                .setBorder(new SolidBorder(ColorConstants.WHITE, 4f));

        cell.add(new Paragraph(title.toUpperCase())
                .setFont(f.bold)
                .setFontSize(11f)
                .setFontColor(titleColor)
                .setMarginBottom(10f));

        if (items == null || items.isEmpty()) {
            cell.add(new Paragraph("—")
                    .setFont(f.italic)
                    .setFontSize(9f)
                    .setFontColor(COLOR_TEXT_MUTED));
        } else {
            for (String item : items) {
                Table row = new Table(UnitValue.createPercentArray(new float[]{0.05f, 0.95f}))
                        .setWidth(UnitValue.createPercentValue(100))
                        .setMarginBottom(6f);

                row.addCell(new Cell()
                        .add(new Paragraph("•")
                                .setFont(f.bold)
                                .setFontSize(9f)
                                .setFontColor(titleColor)
                                .setMargin(0))
                        .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                        .setPadding(0)
                        .setPaddingTop(1f));

                row.addCell(new Cell()
                        .add(new Paragraph(safe(item))
                                .setFont(f.regular)
                                .setFontSize(9f)
                                .setFontColor(COLOR_NAVY)
                                .setMargin(0)
                                .setMultipliedLeading(1.45f))
                        .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                        .setPadding(0)
                        .setPaddingLeft(4f));

                cell.add(row);
            }
        }
        return cell;
    }

    private Table alertCard(Fonts f, Alert alert) {
        boolean isRisk = "risk".equalsIgnoreCase(alert.type());
        DeviceRgb strip = isRisk ? COLOR_RISK_STRIP : COLOR_OPP_STRIP;

        Table card = new Table(UnitValue.createPercentArray(new float[]{0.015f, 0.985f}))
                .setWidth(UnitValue.createPercentValue(100))
                .setBorder(new SolidBorder(COLOR_BORDER, 1f));

        card.addCell(new Cell(3, 1)
                .setBackgroundColor(strip)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0));

        Table headerRow = new Table(UnitValue.createPercentArray(new float[]{0.16f, 0.24f, 0.60f}))
                .setWidth(UnitValue.createPercentValue(100));

        headerRow.addCell(new Cell()
                .add(severityBadge(f, alert.severity()))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0)
                .setPaddingRight(8f)
                .setVerticalAlignment(VerticalAlignment.MIDDLE));

        headerRow.addCell(new Cell()
                .add(categoryPill(f, alert.category(), isRisk))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0)
                .setVerticalAlignment(VerticalAlignment.MIDDLE));

        headerRow.addCell(new Cell()
                .add(new Paragraph(safe(alert.sourceField()))
                        .setFont(f.italic)
                        .setFontSize(7.5f)
                        .setFontColor(COLOR_TEXT_MUTED)
                        .setMargin(0))
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setPadding(0)
                .setVerticalAlignment(VerticalAlignment.MIDDLE)
                .setTextAlignment(TextAlignment.RIGHT));

        Cell headerCell = new Cell()
                .add(headerRow)
                .setBackgroundColor(COLOR_LIGHT_GRAY)
                .setPaddingTop(12f).setPaddingBottom(12f)
                .setPaddingLeft(16f).setPaddingRight(16f)
                .setBorderBottom(new SolidBorder(COLOR_BORDER, 0.5f))
                .setBorderTop(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderLeft(com.itextpdf.layout.borders.Border.NO_BORDER)
                .setBorderRight(com.itextpdf.layout.borders.Border.NO_BORDER);
        card.addCell(headerCell);

        Cell bodyCell = new Cell()
                .setPaddingTop(12f).setPaddingBottom(8f)
                .setPaddingLeft(16f).setPaddingRight(16f)
                .setBorder(com.itextpdf.layout.borders.Border.NO_BORDER);

        bodyCell.add(new Paragraph(safe(alert.title()))
                .setFont(f.bold)
                .setFontSize(11f)
                .setFontColor(COLOR_NAVY)
                .setMarginBottom(6f));

        bodyCell.add(new Paragraph(safe(alert.body()))
                .setFont(f.regular)
                .setFontSize(9.5f)
                .setFontColor(COLOR_NAVY)
                .setMultipliedLeading(1.5f)
                .setMarginBottom(0));

        card.addCell(bodyCell);

        if (alert.recommendation() != null && !alert.recommendation().isBlank()) {
            Cell recCell = new Cell()
                    .setPaddingTop(10f).setPaddingBottom(12f)
                    .setPaddingLeft(16f).setPaddingRight(16f)
                    .setBorderTop(new SolidBorder(COLOR_BORDER, 0.5f))
                    .setBorderBottom(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setBorderLeft(com.itextpdf.layout.borders.Border.NO_BORDER)
                    .setBorderRight(com.itextpdf.layout.borders.Border.NO_BORDER);

            recCell.add(new Paragraph("RECOMMENDATION")
                    .setFont(f.bold)
                    .setFontSize(7.5f)
                    .setFontColor(COLOR_TEXT_MUTED)
                    .setCharacterSpacing(1.5f)
                    .setMarginBottom(4f));

            recCell.add(new Paragraph(safe(alert.recommendation()))
                    .setFont(f.regular)
                    .setFontSize(9f)
                    .setFontColor(COLOR_NAVY)
                    .setMultipliedLeading(1.45f)
                    .setMarginBottom(0));

            card.addCell(recCell);
        }

        return card;
    }

    private Paragraph severityBadge(Fonts f, String severity) {
        DeviceRgb bg, fg;
        String label;

        if ("high".equalsIgnoreCase(severity)) {
            bg = COLOR_HIGH_BG; fg = COLOR_HIGH_FG; label = "HIGH";
        } else if ("medium".equalsIgnoreCase(severity)) {
            bg = COLOR_MED_BG; fg = COLOR_MED_FG; label = "MEDIUM";
        } else {
            bg = COLOR_WATCH_BG; fg = COLOR_WATCH_FG; label = "WATCH";
        }

        return new Paragraph(label)
                .setFont(f.bold)
                .setFontSize(7.5f)
                .setFontColor(fg)
                .setBackgroundColor(bg)
                .setPadding(3f)
                .setPaddingLeft(6f)
                .setPaddingRight(6f)
                .setCharacterSpacing(1f)
                .setMargin(0);
    }

    private Paragraph categoryPill(Fonts f, String category, boolean isRisk) {
        DeviceRgb fg = isRisk ? COLOR_RISK_STRIP : COLOR_OPP_STRIP;
        String typeLabel = isRisk ? "RISK" : "OPP";

        return new Paragraph(typeLabel + "  ·  " + safe(category).toUpperCase())
                .setFont(f.bold)
                .setFontSize(7.5f)
                .setFontColor(fg)
                .setCharacterSpacing(0.8f)
                .setMargin(0);
    }

    private Paragraph riskTag(Fonts f, String riskLevel) {
        String label = safe(riskLevel);
        DeviceRgb color;
        if ("Critical".equalsIgnoreCase(label) || "High".equalsIgnoreCase(label)) {
            color = COLOR_RISK_STRIP;
        } else if ("Low".equalsIgnoreCase(label)) {
            color = COLOR_OPP_STRIP;
        } else {
            color = COLOR_TEXT_MUTED;
        }

        return new Paragraph(label.toUpperCase())
                .setFont(f.bold)
                .setFontSize(11f)
                .setFontColor(color)
                .setMargin(0);
    }

    private Paragraph tagLabel(Fonts f, String label) {
        return new Paragraph(label)
                .setFont(f.regular)
                .setFontSize(7.5f)
                .setFontColor(COLOR_TEXT_MUTED)
                .setCharacterSpacing(1.5f)
                .setMarginBottom(4f)
                .setMarginTop(0);
    }

    private Paragraph spacer(float height) {
        return new Paragraph().setMarginBottom(height).setMarginTop(0).setFontSize(0.1f);
    }

    private LineSeparator divider() {
        SolidLine line = new SolidLine(0.5f);
        line.setColor(COLOR_BORDER);
        return new LineSeparator(line).setMarginTop(0).setMarginBottom(0);
    }

    private String safe(String v) {
        return v != null ? v : "";
    }

    private static class Fonts {
        final PdfFont regular;
        final PdfFont bold;
        final PdfFont italic;
        final com.itextpdf.kernel.font.PdfFont regularKernel;

        Fonts() throws IOException {
            regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            italic = PdfFontFactory.createFont(StandardFonts.HELVETICA_OBLIQUE);
            regularKernel = regular;
        }
    }
}
