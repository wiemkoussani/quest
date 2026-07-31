package com.africinvest.erp.agentic.rag;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.rtf.RTFEditorKit;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hslf.extractor.PowerPointExtractor;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Extracts plain text for RAG using PDFBox + POI 3.17 + lightweight ODF/RTF parsers.
 * Avoids Apache Tika (incompatible with this app's POI 3.17).
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ai.rag.enabled", havingValue = "true")
public class RagDocumentTextExtractor {

    private static final Set<String> TEXT_EXTENSIONS = Set.of(
            "txt", "csv", "md", "json", "xml", "html", "htm", "log", "properties"
    );

    private static final Set<String> SKIP_EXTENSIONS = Set.of(
            "png", "jpg", "jpeg", "gif", "bmp", "webp", "tif", "tiff", "svg",
            "zip", "rar", "7z", "gz", "tar",
            "mp3", "mp4", "avi", "mov", "wav",
            "exe", "dll", "class", "jar"
    );

    private static final Set<String> ODF_EXTENSIONS = Set.of("odt", "ods", "odp", "odg", "ott", "ots", "otp");

    private final DataFormatter dataFormatter = new DataFormatter();

    public String extractText(String fileName, byte[] data) {
        if (data == null || data.length == 0) {
            return "";
        }

        String extension = extensionOf(fileName);
        if (SKIP_EXTENSIONS.contains(extension)) {
            return "";
        }

        try {
            // Misnamed Office ↔ ODF files are common in this corpus; detect early.
            if (isOdfZip(data) || ODF_EXTENSIONS.contains(extension)) {
                String odf = extractOdf(data);
                if (StringUtils.hasText(odf)) {
                    return odf;
                }
            }

            return switch (extension) {
                case "pdf" -> extractPdf(data);
                case "docx" -> firstNonBlank(extractDocx(data), extractOdf(data));
                case "doc" -> firstNonBlank(extractDoc(data), extractPpt(data), extractXls(data));
                case "xlsx" -> firstNonBlank(extractXlsx(data), extractOdf(data));
                case "xls" -> extractXls(data);
                case "pptx" -> firstNonBlank(extractPptx(data), extractOdf(data));
                case "ppt" -> extractPpt(data);
                case "rtf" -> extractRtf(data);
                case "odt", "ods", "odp", "odg", "ott", "ots", "otp" -> extractOdf(data);
                default -> {
                    if (TEXT_EXTENSIONS.contains(extension)) {
                        yield new String(data, StandardCharsets.UTF_8).trim();
                    }
                    yield extractByMagic(data);
                }
            };
        } catch (Exception e) {
            log.warn("Text extraction failed for {}: {}", fileName, e.getMessage());
            return "";
        }
    }

    private String extractByMagic(byte[] data) {
        if (isPdf(data)) {
            return extractPdf(data);
        }
        if (isZip(data)) {
            if (isOdfZip(data)) {
                return extractOdf(data);
            }
            return firstNonBlank(extractDocx(data), extractXlsx(data), extractPptx(data), extractOdf(data));
        }
        if (isOle2(data)) {
            return firstNonBlank(extractDoc(data), extractXls(data), extractPpt(data));
        }
        if (looksLikeRtf(data)) {
            return extractRtf(data);
        }
        return new String(data, StandardCharsets.UTF_8).trim();
    }

    private String extractPdf(byte[] data) {
        try (PDDocument document = PDDocument.load(data)) {
            return nullToEmpty(new PDFTextStripper().getText(document));
        } catch (Exception e) {
            log.warn("PDF extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractDocx(byte[] data) {
        try {
            XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(data));
            try {
                return nullToEmpty(new XWPFWordExtractor(document).getText());
            } finally {
                document.close();
            }
        } catch (Exception e) {
            log.debug("DOCX extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractDoc(byte[] data) {
        try {
            HWPFDocument document = new HWPFDocument(new ByteArrayInputStream(data));
            return nullToEmpty(new WordExtractor(document).getText());
        } catch (Exception e) {
            log.debug("DOC extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractXlsx(byte[] data) {
        try {
            Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(data));
            try {
                return extractWorkbook(workbook);
            } finally {
                workbook.close();
            }
        } catch (Exception e) {
            log.debug("XLSX extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractXls(byte[] data) {
        try {
            Workbook workbook = new HSSFWorkbook(new ByteArrayInputStream(data));
            try {
                return extractWorkbook(workbook);
            } finally {
                workbook.close();
            }
        } catch (Exception e) {
            log.debug("XLS extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractWorkbook(Workbook workbook) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            if (sheet == null) {
                continue;
            }
            sb.append(sheet.getSheetName()).append('\n');
            for (Row row : sheet) {
                if (row == null) {
                    continue;
                }
                Iterator<Cell> cells = row.cellIterator();
                boolean first = true;
                while (cells.hasNext()) {
                    if (!first) {
                        sb.append('\t');
                    }
                    sb.append(dataFormatter.formatCellValue(cells.next()));
                    first = false;
                }
                sb.append('\n');
            }
        }
        return sb.toString().trim();
    }

    private String extractPptx(byte[] data) {
        try {
            XMLSlideShow ppt = new XMLSlideShow(new ByteArrayInputStream(data));
            try {
                StringBuilder sb = new StringBuilder();
                for (XSLFSlide slide : ppt.getSlides()) {
                    for (XSLFShape shape : slide.getShapes()) {
                        if (shape instanceof XSLFTextShape) {
                            sb.append(((XSLFTextShape) shape).getText()).append('\n');
                        }
                    }
                }
                return sb.toString().trim();
            } finally {
                ppt.close();
            }
        } catch (Exception e) {
            log.debug("PPTX extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractPpt(byte[] data) {
        try {
            PowerPointExtractor extractor = new PowerPointExtractor(new ByteArrayInputStream(data));
            try {
                return nullToEmpty(extractor.getText());
            } finally {
                extractor.close();
            }
        } catch (Exception e) {
            log.debug("PPT extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private String extractRtf(byte[] data) {
        try {
            RTFEditorKit kit = new RTFEditorKit();
            DefaultStyledDocument document = new DefaultStyledDocument();
            kit.read(new ByteArrayInputStream(data), document, 0);
            return nullToEmpty(document.getText(0, document.getLength()));
        } catch (Exception e) {
            log.debug("RTF extraction failed: {}", e.getMessage());
            return "";
        }
    }

    /**
     * OpenDocument (ODT/ODS/ODP) is a ZIP with content.xml. Pull text nodes without ODFToolkit.
     */
    private String extractOdf(byte[] data) {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if ("content.xml".equals(name) || name.endsWith("/content.xml")) {
                    String xml = new String(readFully(zip), StandardCharsets.UTF_8);
                    return stripXmlToText(xml);
                }
            }
            return "";
        } catch (Exception e) {
            log.debug("ODF extraction failed: {}", e.getMessage());
            return "";
        }
    }

    private boolean isOdfZip(byte[] data) {
        if (!isZip(data)) {
            return false;
        }
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(data))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if ("mimetype".equals(name)) {
                    String mime = new String(readFully(zip), StandardCharsets.UTF_8).trim();
                    return mime.contains("opendocument");
                }
                if ("content.xml".equals(name) || name.endsWith("/content.xml")) {
                    // Some exporters omit mimetype; content.xml is enough signal with META-INF
                    return true;
                }
                if ("META-INF/manifest.xml".equals(name)) {
                    String manifest = new String(readFully(zip), StandardCharsets.UTF_8);
                    if (manifest.contains("opendocument")) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
            // not ODF
        }
        return false;
    }

    private static String stripXmlToText(String xml) {
        if (!StringUtils.hasText(xml)) {
            return "";
        }
        String text = xml
                .replaceAll("(?s)<(office:binary-data|style:[^>]+|meta:[^>]+)[^>]*>.*?</\\1>", " ")
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(text:p|text:h|table:table-row|text:list-item|draw:page)>", "\n")
                .replaceAll("<[^>]+>", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replaceAll("[ \\t\\x0B\\f\\r]+", " ")
                .replaceAll(" *\\n *", "\n")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
        return text;
    }

    private static byte[] readFully(InputStream in) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) >= 0) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private static boolean isPdf(byte[] data) {
        return data.length >= 4 && data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F';
    }

    private static boolean isZip(byte[] data) {
        return data.length >= 2 && data[0] == 'P' && data[1] == 'K';
    }

    private static boolean isOle2(byte[] data) {
        return data.length >= 4
                && (data[0] & 0xFF) == 0xD0
                && (data[1] & 0xFF) == 0xCF
                && (data[2] & 0xFF) == 0x11
                && (data[3] & 0xFF) == 0xE0;
    }

    private static boolean looksLikeRtf(byte[] data) {
        if (data.length < 5) {
            return false;
        }
        String head = new String(data, 0, Math.min(16, data.length), StandardCharsets.US_ASCII);
        return head.startsWith("{\\rtf");
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private static String extensionOf(String fileName) {
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
