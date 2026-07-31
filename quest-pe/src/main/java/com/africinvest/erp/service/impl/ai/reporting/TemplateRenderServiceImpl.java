package com.africinvest.erp.service.impl.ai.reporting;

import com.africinvest.erp.service.ai.reporting.ITemplateRenderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Faithful template rendering: LibreOffice headless converts the .pptx/.docx to PDF,
 * then PDFBox rasterises each page to a PNG. Used for the Phase 1 mark-review overlay
 * and the Phase 2 filled-result preview.
 *
 * <p>Each conversion runs in its own temp directory with its own LibreOffice
 * {@code UserInstallation} profile, so concurrent requests don't deadlock on
 * LibreOffice's single-instance lock. Everything is best-effort — a missing binary,
 * a timeout, or a malformed deck yields an empty list, and the caller degrades to the
 * text outline rather than failing the request.
 */
@Slf4j
@Service
public class TemplateRenderServiceImpl implements ITemplateRenderService {

    /** Path to the LibreOffice binary; override if it isn't on the service PATH. */
    @Value("${reporting.libreoffice.path:soffice}")
    private String sofficePath;

    /** Raster resolution. 110 DPI ≈ 1100px wide for a 10" slide — sharp enough, modest payload. */
    @Value("${reporting.render.dpi:110}")
    private float renderDpi;

    /** Hard cap on a single conversion; a hung LibreOffice is killed and we fall back. */
    @Value("${reporting.render.timeout-seconds:60}")
    private long timeoutSeconds;

    @Override
    public List<String> renderPageImages(byte[] documentBytes, String filename) {
        if (documentBytes == null || documentBytes.length == 0) return List.of();

        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("quest-render-");
            Path input = workDir.resolve("template." + extensionOf(filename));
            Files.write(input, documentBytes);

            Path pdf = convertToPdf(input, workDir);
            if (pdf == null || !Files.exists(pdf)) {
                log.warn("LibreOffice produced no PDF for '{}' — preview unavailable", filename);
                return List.of();
            }
            return rasterise(pdf);
        } catch (Exception e) {
            log.warn("Faithful render failed for '{}': {}", filename, e.toString());
            return List.of();
        } finally {
            deleteQuietly(workDir);
        }
    }

    /** Runs {@code soffice --headless --convert-to pdf} into {@code workDir}; returns the PDF path. */
    private Path convertToPdf(Path input, Path workDir) throws Exception {
        Path profile = workDir.resolve("lo-profile");
        ProcessBuilder pb = new ProcessBuilder(
                sofficePath, "--headless", "--norestore", "--convert-to", "pdf",
                "--outdir", workDir.toString(),
                "-env:UserInstallation=file://" + profile.toAbsolutePath(),
                input.toString());
        pb.redirectErrorStream(true);

        Process process = pb.start();
        // Drain stdout so the process can't block on a full pipe buffer.
        String output = new String(process.getInputStream().readAllBytes());
        boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            log.warn("LibreOffice conversion timed out after {}s", timeoutSeconds);
            return null;
        }
        if (process.exitValue() != 0) {
            log.warn("LibreOffice exited {} during conversion: {}", process.exitValue(), output.trim());
            return null;
        }

        String pdfName = input.getFileName().toString().replaceAll("\\.[^.]+$", "") + ".pdf";
        return workDir.resolve(pdfName);
    }

    /** Renders every PDF page to a base64 PNG data URL. */
    private List<String> rasterise(Path pdf) throws Exception {
        List<String> images = new ArrayList<>();
        try (PDDocument doc = PDDocument.load(pdf.toFile())) {
            PDFRenderer renderer = new PDFRenderer(doc);
            for (int page = 0; page < doc.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, renderDpi, ImageType.RGB);
                images.add(toDataUrl(image));
            }
        }
        return images;
    }

    private String toDataUrl(BufferedImage image) throws Exception {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }

    private String extensionOf(String filename) {
        if (filename != null) {
            String lower = filename.toLowerCase();
            if (lower.endsWith(".docx")) return "docx";
            if (lower.endsWith(".pptx")) return "pptx";
        }
        return "pptx";
    }

    private void deleteQuietly(Path dir) {
        if (dir == null) return;
        try (var paths = Files.walk(dir)) {
            paths.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (Exception e) {
            log.debug("Temp render dir cleanup failed for {}: {}", dir, e.toString());
        }
    }
}
