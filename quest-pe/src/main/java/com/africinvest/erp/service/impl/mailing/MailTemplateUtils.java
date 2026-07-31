package com.africinvest.erp.service.impl.mailing;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Entities;
import org.jsoup.select.Elements;

public class MailTemplateUtils {

  public static final int DEFAULT_BUFFER_CAPACITY = 1024;
  public static final int DEFAULT_IMAGE_DPI = 300;

  public static String convertJsonToHtml(String jsonString) {
    JSONObject json = new JSONObject(jsonString);
    StringBuilder htmlBuilder = new StringBuilder();

    htmlBuilder.append(
            "<!DOCTYPE HTML PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional //EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\n")
        .append(
            "<html xmlns=\"http://www.w3.org/1999/xhtml\" xmlns:v=\"urn:schemas-microsoft-com:vml\" xmlns:o=\"urn:schemas-microsoft-com:office:office\">\n");

    appendHeadSection(htmlBuilder);

    htmlBuilder.append("<body class=\"clean-body u_body\" style=\"margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: ")
        .append(getOptionalValue(json.getJSONObject("body").getJSONObject("values"), "backgroundColor", "#ecf0f1"))
        .append(";color: ")
        .append(getOptionalValue(json.getJSONObject("body").getJSONObject("values"), "textColor", "#000000"))
        .append("\">\n");

    htmlBuilder.append("<!--[if IE]><div class=\"ie-container\"><![endif]-->\n")
        .append("<!--[if mso]><div class=\"mso-container\"><![endif]-->\n")
        .append(
            "<table style=\"border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: ")
        .append(getOptionalValue(json.getJSONObject("body").getJSONObject("values"), "backgroundColor", "#ecf0f1"))
        .append(";width:100%\" cellpadding=\"0\" cellspacing=\"0\">\n")
        .append(
            "<tbody><tr style=\"vertical-align: top\"><td style=\"word-break: break-word;border-collapse: collapse !important;vertical-align: top\">\n");

    JSONArray rows = json.getJSONObject("body").getJSONArray("rows");
    for (int i = 0; i < rows.length(); i++) {
      JSONObject row = rows.getJSONObject(i);
      appendRow(htmlBuilder, row);
    }

    htmlBuilder.append("</td></tr></tbody></table>\n");

    htmlBuilder.append("<!--[if mso]></div><![endif]-->\n")
        .append("<!--[if IE]></div><![endif]-->\n");

    htmlBuilder.append("</body></html>");

    return htmlBuilder.toString();
  }

  private static void appendHeadSection(StringBuilder htmlBuilder) {
    htmlBuilder.append("<head>\n")
        .append("<!--[if gte mso 9]>\n")
        .append("<xml>\n")
        .append("  <o:OfficeDocumentSettings>\n")
        .append("    <o:AllowPNG/>\n")
        .append("    <o:PixelsPerInch>96</o:PixelsPerInch>\n")
        .append("  </o:OfficeDocumentSettings>\n")
        .append("</xml>\n")
        .append("<![endif]-->\n")
        .append("<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">\n")
        .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n")
        .append("<meta name=\"x-apple-disable-message-reformatting\">\n")
        .append("<!--[if !mso]><!-->\n")
        .append("<meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\n")
        .append("<!--<![endif]-->\n")
        .append("<title></title>\n")
        .append(getEmailStyles())
        .append("</head>\n");
  }

  private static void appendRow(StringBuilder htmlBuilder, JSONObject row) {
    String rowPadding = getOptionalValue(row.getJSONObject("values"), "padding", "0px");
    String rowBackgroundColor = getOptionalValue(row.getJSONObject("values"), "backgroundColor", "transparent");

    htmlBuilder.append("<div class=\"u-row-container\" style=\"padding: ")
        .append(rowPadding)
        .append(";background-color: ")
        .append(rowBackgroundColor)
        .append("\">\n");

    htmlBuilder.append(
        "<div class=\"u-row\" style=\"margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;\">\n");

    htmlBuilder.append(
        "<div style=\"border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;\">\n");

    JSONArray columns = row.getJSONArray("columns");
    for (int j = 0; j < columns.length(); j++) {
      JSONObject column = columns.getJSONObject(j);
      appendColumn(htmlBuilder, column);
    }

    htmlBuilder.append("</div></div></div>\n");
  }

  private static void appendColumn(StringBuilder htmlBuilder, JSONObject column) {
    String columnPadding = getOptionalValue(column.getJSONObject("values"), "padding", "0px");
    String columnBackgroundColor = getOptionalValue(column.getJSONObject("values"), "backgroundColor", "transparent");
    String columnWidth = "500px"; // Default full width

    htmlBuilder.append("<div class=\"u-col u-col-100\" style=\"max-width: 320px;min-width: ")
        .append(columnWidth)
        .append(";display: table-cell;vertical-align: top;\">\n");

    htmlBuilder.append("<div style=\"background-color: ")
        .append(columnBackgroundColor)
        .append(";height: 100%;width: 100% !important;border-radius: 0px;-webkit-border-radius: 0px; -moz-border-radius: 0px;\">\n");

    JSONArray contents = column.getJSONArray("contents");
    for (int k = 0; k < contents.length(); k++) {
      JSONObject content = contents.getJSONObject(k);
      appendContent(htmlBuilder, content);
    }

    htmlBuilder.append("</div></div>\n");
  }

  private static void appendContent(StringBuilder htmlBuilder, JSONObject content) {
    String type = content.getString("type");

    htmlBuilder.append(
            "<table style=\"font-family:arial,helvetica,sans-serif;\" role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" border=\"0\">\n")
        .append(
            "<tbody><tr><td style=\"overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;\" align=\"left\">\n");

    if ("text".equals(type)) {
      appendTextContent(htmlBuilder, content);
    } else if ("button".equals(type)) {
      appendButtonContent(htmlBuilder, content);
    } else if ("divider".equals(type)) {
      appendDividerContent(htmlBuilder, content);
    }

    htmlBuilder.append("</td></tr></tbody></table>\n");
  }

  private static void appendTextContent(StringBuilder htmlBuilder, JSONObject content) {
    String text = StringEscapeUtils.escapeHtml4(content.getJSONObject("values").getString("text"));
    String fontSize = getOptionalValue(content.getJSONObject("values"), "fontSize", "14px");
    String lineHeight = getOptionalValue(content.getJSONObject("values"), "lineHeight", "140%");
    String textAlign = getOptionalValue(content.getJSONObject("values"), "textAlign", "left");

    htmlBuilder.append("<div style=\"font-size: ")
        .append(fontSize)
        .append("; line-height: ")
        .append(lineHeight)
        .append("; text-align: ")
        .append(textAlign)
        .append("; word-wrap: break-word;\">\n")
        .append("<p style=\"line-height: ")
        .append(lineHeight)
        .append(";\">")
        .append(text)
        .append("</p></div>\n");
  }

  private static void appendButtonContent(StringBuilder htmlBuilder, JSONObject content) {
    String buttonText = StringEscapeUtils.escapeHtml4(content.getJSONObject("values").getString("text"));
    JSONObject buttonColors = content.getJSONObject("values").getJSONObject("buttonColors");
    String backgroundColor = buttonColors.optString("backgroundColor", "#3AAEE0");
    String textColor = buttonColors.optString("color", "#FFFFFF");
    String url = content.getJSONObject("values").getJSONObject("href").optString("href", "#");

    htmlBuilder.append("<a href=\"")
        .append(url)
        .append("\" target=\"_blank\" style=\"text-decoration:none;display:inline-block;\">\n")
        .append("<span style=\"background-color: ")
        .append(backgroundColor)
        .append("; color: ")
        .append(textColor)
        .append("; padding: 10px 25px; border-radius: 3px; display: inline-block;\">")
        .append(buttonText)
        .append("</span></a>\n");
  }

  private static void appendDividerContent(StringBuilder htmlBuilder, JSONObject content) {
    String dividerColor = getOptionalValue(content.getJSONObject("values").getJSONObject("border"), "borderTopColor", "#BBBBBB");
    String dividerWidth = getOptionalValue(content.getJSONObject("values").getJSONObject("border"), "borderTopWidth", "1px");

    htmlBuilder.append("<table height=\"0px\" align=\"center\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" width=\"100%\" ")
        .append("style=\"border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;")
        .append("vertical-align: top;border-top: ")
        .append(dividerWidth)
        .append(" solid ")
        .append(dividerColor)
        .append(";-ms-text-size-adjust: 100%;-webkit-text-size-adjust: 100%\">\n")
        .append(
            "<tbody><tr style=\"vertical-align: top\"><td style=\"word-break: break-word;border-collapse: collapse !important;vertical-align: top;")
        .append(
            "font-size: 0px;line-height: 0px;mso-line-height-rule: exactly;-ms-text-size-adjust: 100%;-webkit-text-size-adjust: 100%\">")
        .append("<span>&#160;</span></td></tr></tbody></table>\n");
  }

  private static String getEmailStyles() {
    return """
        <style type="text/css">
        @media only screen and (min-width: 520px) {
          .u-row { width: 500px !important; }
          .u-row .u-col { vertical-align: top; }
          .u-row .u-col-50 { width: 250px !important; }
          .u-row .u-col-100 { width: 500px !important; }
        }
        @media (max-width: 520px) {
          .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
          .u-row .u-col { min-width: 320px !important; max-width: 100% !important; display: block !important; }
          .u-row { width: 100% !important; }
          .u-col { width: 100% !important; }
          .u-col > div { margin: 0 auto; }
        }
        body { margin: 0; padding: 0; }
        table, tr, td { vertical-align: top; border-collapse: collapse; }
        p { margin: 0; }
        .ie-container table, .mso-container table { table-layout: fixed; }
        * { line-height: inherit; }
        table, td { color: #000000; }
        </style>
        """;
  }

  private static String getOptionalValue(JSONObject json, String key, String defaultValue) {
    return json.has(key) ? json.getString(key) : defaultValue;
  }

  public static String convertHtmlToImage(String htmlContent) throws Exception {

    Document doc = Jsoup.parse(htmlContent);
    Map<String, String> imageCache = new HashMap<>();

    Elements images = doc.select("img[src]");
    for (Element img : images) {
      String originalSrc = img.attr("src");
      if (originalSrc.startsWith("data:image")) {
        continue;
      }

      try {
        String base64Image = downloadAndConvertToBase64(originalSrc);
        img.attr("src", base64Image);
      } catch (Exception e) {
        System.err.println("Failed to process image: " + originalSrc);
      }
    }

    String modifiedHtml = doc.outerHtml();

    String unescapedHtml = StringEscapeUtils.unescapeHtml4(modifiedHtml);

    String cleanedHtml = convertToXhtml(unescapedHtml);

    ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
    PdfRendererBuilder builder = new PdfRendererBuilder();
    builder.useFastMode();
    builder.withHtmlContent(cleanedHtml, "/");
    builder.toStream(pdfOutputStream);
    builder.run();

    try (PDDocument document = PDDocument.load(pdfOutputStream.toByteArray())) {
      PDFRenderer pdfRenderer = new PDFRenderer(document);
      BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(0, DEFAULT_IMAGE_DPI);

      return convertImageToBase64(bufferedImage);
    }

  }


  private static String downloadAndConvertToBase64(String imageUrl) throws IOException {
    try {
      URL url = new URL(imageUrl);
      try (InputStream in = url.openStream()) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[DEFAULT_BUFFER_CAPACITY];
        int length;
        while ((length = in.read(buffer)) != -1) {
          baos.write(buffer, 0, length);
        }

        byte[] imageBytes = baos.toByteArray();
        String base64 = Base64.getEncoder().encodeToString(imageBytes);

        String imageType = determineImageType(imageUrl);
        return "data:image/" + imageType + ";base64," + base64;
      }
    } catch (IOException e) {
      throw new IOException("Failed to download image: " + imageUrl, e);
    }
  }

  private static String determineImageType(String imageUrl) {
    String lower = imageUrl.toLowerCase();
    if (lower.endsWith(".png")) {
      return "png";
    }
    if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
      return "jpeg";
    }
    if (lower.endsWith(".gif")) {
      return "gif";
    }
    if (lower.endsWith(".svg")) {
      return "svg+xml";
    }
    return "jpeg";
  }

  public static String convertToXhtml(String htmlContent) {
    Document document = Jsoup.parse(htmlContent);

    document.outputSettings()
        .syntax(Document.OutputSettings.Syntax.xml)
        .escapeMode(Entities.EscapeMode.xhtml)
        .charset("UTF-8");

    return document.html();
  }


  public static String convertImageToBase64(BufferedImage image) throws IOException {
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    ImageIO.write(image, "png", outputStream);
    return Base64.getEncoder().encodeToString(outputStream.toByteArray());
  }

}
