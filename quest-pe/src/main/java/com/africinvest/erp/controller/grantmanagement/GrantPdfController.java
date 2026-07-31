package com.africinvest.erp.controller.grantmanagement;


import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.service.edm.IEdmService;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/")
@RequiredArgsConstructor
public class GrantPdfController {

  private final IEdmService edmService;

  @PostMapping("/grant/pdf/generate")
  public ResponseEntity<Long> generatePdf(@RequestBody Map<String, String> pdfData) throws ParseException {
    Long grantId = Long.parseLong(pdfData.get("id"));
    String fileName = pdfData.get("pdfName");
    String grantType = pdfData.get("benefitName");
    Double rising = this.parseFlexibleDouble(pdfData.get("rising"));
    Long taskId = Long.parseLong(pdfData.get("taskId"));
    String pdfDataAsString = pdfData.get("pdfData");
    String pdfStyleAsString = pdfData.get("pdfStyle");
    String htmlWithCSS = "<html><head><style>" + pdfStyleAsString + "</style></head><body>" + pdfDataAsString + "</body></html>";

    Document doc = edmService.saveGrantOrderDocumentFromPath(grantId, htmlWithCSS, fileName, grantType, rising, taskId);
    if (doc != null) {
      return ResponseEntity.ok(doc.getId());
    }
    return ResponseEntity.ok(null);
  }

  @GetMapping("/grant/order/documents/{id}")
  public ResponseEntity<List<DocumentDto>> grantOrderDocuments(@PathVariable Long id) {
    List<DocumentDto> documentDto = edmService.findGrantOrderByRequestId(id);
    return new ResponseEntity<>(documentDto, HttpStatus.OK);
  }

  public double parseFlexibleDouble(String input) throws ParseException {
    if (input == null || input.isBlank()) {
      throw new NumberFormatException("Input string is null or empty");
    }

    input = input.trim();

    if (input.contains(",") && input.contains(".")) {
      input = input.replace(",", "");
      return Double.parseDouble(input);
    }

    if (input.contains(",")) {
      NumberFormat format = NumberFormat.getInstance(Locale.FRANCE);
      return format.parse(input).doubleValue();
    }

    return Double.parseDouble(input);
  }


}
