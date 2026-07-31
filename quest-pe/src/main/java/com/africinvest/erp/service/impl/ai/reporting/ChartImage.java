package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.agentic.reporting.model.DataPoint;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;

/**
 * Renders a grounded {@code (label, value)} dataset to a transparent PNG — pie or horizontal bar —
 * using only Java2D, so a real chart image lands in the .pptx with no charting dependency and no POI
 * upgrade. The kind is chosen by the user per section; the data is always built deterministically in
 * code, so a chart only ever plots real figures.
 */
final class ChartImage {

    private ChartImage() {}

    /** A calm, distinct palette cycled across slices/bars. */
    private static final Color[] PALETTE = {
            new Color(0x2F, 0x6F, 0xED), new Color(0x21, 0xB3, 0x8A), new Color(0xF5, 0xA6, 0x23),
            new Color(0xE2, 0x52, 0x4A), new Color(0x8E, 0x5C, 0xD9), new Color(0x12, 0x9A, 0xB8),
            new Color(0xC2, 0x6A, 0x2E), new Color(0x6B, 0x7A, 0x8F), new Color(0x4C, 0xAF, 0x50),
            new Color(0xD8, 0x4E, 0x9A),
    };

    private static final Color TEXT = new Color(0x22, 0x22, 0x22);

    /** Dispatches to the requested chart kind ({@code BAR} → bar, anything else → pie). */
    static byte[] renderPng(String kind, List<DataPoint> data, int wPx, int hPx) {
        return "BAR".equalsIgnoreCase(kind) ? renderBar(data, wPx, hPx) : renderPie(data, wPx, hPx);
    }

    private static BufferedImage canvas(int w, int h, Graphics2D[] gOut) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        gOut[0] = g;
        return img;
    }

    private static byte[] toPng(BufferedImage img, Graphics2D g) {
        g.dispose();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (Exception e) {
            return new byte[0];
        }
    }

    /** Pie with a legend (label + share of total). */
    private static byte[] renderPie(List<DataPoint> data, int wPx, int hPx) {
        int w = Math.max(220, wPx);
        int h = Math.max(160, hPx);
        double total = data.stream().mapToDouble(d -> Math.max(0, d.value())).sum();
        Graphics2D[] gh = new Graphics2D[1];
        BufferedImage img = canvas(w, h, gh);
        Graphics2D g = gh[0];

        double pad = Math.min(w, h) * 0.06;
        double diameter = Math.min(h - 2 * pad, w * 0.52 - 2 * pad);
        if (diameter < 40) diameter = Math.min(h, w * 0.5) - 2 * pad;
        double pieX = pad;
        double pieY = (h - diameter) / 2.0;
        Rectangle2D.Double pie = new Rectangle2D.Double(pieX, pieY, diameter, diameter);

        if (total <= 0) {
            g.setColor(new Color(0xDD, 0xDD, 0xDD));
            g.fill(pie);
        } else {
            double start = 90;
            for (int i = 0; i < data.size(); i++) {
                double extent = -360.0 * Math.max(0, data.get(i).value()) / total;
                g.setColor(PALETTE[i % PALETTE.length]);
                g.fill(new Arc2D.Double(pie.x, pie.y, pie.width, pie.height, start, extent, Arc2D.PIE));
                start += extent;
            }
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(Math.max(1f, (float) (diameter * 0.008))));
            g.draw(pie);
        }

        float fontSize = (float) Math.max(10, Math.min(16, h * 0.06));
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.round(fontSize)));
        int swatch = Math.round(fontSize);
        double legendX = pieX + diameter + pad;
        double rowH = fontSize * 1.6;
        double legendY = (h - rowH * data.size()) / 2.0 + rowH * 0.2;
        if (legendY < pad) legendY = pad;
        for (int i = 0; i < data.size(); i++) {
            double y = legendY + i * rowH;
            g.setColor(PALETTE[i % PALETTE.length]);
            g.fillRect((int) legendX, (int) y, swatch, swatch);
            g.setColor(TEXT);
            String pct = total > 0
                    ? String.format(" — %.1f%%", 100.0 * Math.max(0, data.get(i).value()) / total)
                    : "";
            String text = clip(g, data.get(i).label() + pct, (int) (w - legendX - swatch - pad * 1.5));
            g.drawString(text, (float) (legendX + swatch + fontSize * 0.4), (float) (y + swatch * 0.85));
        }
        return toPng(img, g);
    }

    /** Horizontal bar chart: one row per item, label on the left, bar + value on the right. */
    private static byte[] renderBar(List<DataPoint> data, int wPx, int hPx) {
        int w = Math.max(240, wPx);
        int h = Math.max(160, hPx);
        Graphics2D[] gh = new Graphics2D[1];
        BufferedImage img = canvas(w, h, gh);
        Graphics2D g = gh[0];

        double max = data.stream().mapToDouble(d -> Math.max(0, d.value())).max().orElse(0);
        double pad = Math.min(w, h) * 0.05;
        float fontSize = (float) Math.max(10, Math.min(15, h * 0.9 / Math.max(1, data.size()) * 0.5));
        g.setFont(new Font("SansSerif", Font.PLAIN, Math.round(fontSize)));

        double labelCol = w * 0.34;
        double valueCol = w * 0.12;
        double trackX = pad + labelCol;
        double trackW = w - trackX - valueCol - pad;
        double n = data.size();
        double rowH = (h - 2 * pad) / n;
        double barH = Math.min(rowH * 0.6, fontSize * 1.8);

        for (int i = 0; i < data.size(); i++) {
            DataPoint d = data.get(i);
            double cy = pad + i * rowH + rowH / 2.0;
            double v = Math.max(0, d.value());
            double barW = max > 0 ? trackW * (v / max) : 0;

            g.setColor(TEXT);
            String label = clip(g, d.label(), (int) (labelCol - 6));
            g.drawString(label, (float) pad, (float) (cy + fontSize * 0.35));

            g.setColor(PALETTE[i % PALETTE.length]);
            g.fill(new Rectangle2D.Double(trackX, cy - barH / 2, Math.max(1, barW), barH));

            g.setColor(TEXT);
            String val = v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.1f", v);
            g.drawString(val, (float) (trackX + barW + 5), (float) (cy + fontSize * 0.35));
        }
        return toPng(img, g);
    }

    /** Truncates text with an ellipsis so it never spills past its column. */
    private static String clip(Graphics2D g, String text, int maxPx) {
        if (text == null) return "";
        if (maxPx <= 0 || g.getFontMetrics().stringWidth(text) <= maxPx) return text;
        String ell = "…";
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() > 1 && g.getFontMetrics().stringWidth(sb + ell) > maxPx) {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb + ell;
    }
}
