package com.africinvest.erp.service.Commons;

import com.africinvest.utils.PdfParagraph;
import com.itextpdf.layout.element.Table;
import java.util.HashMap;
import java.util.List;

public interface IPdfGeneratorService {

  List<PdfParagraph> createPdfParagraphs(HashMap<String, Object> hmap);

  Table createPdfTable(HashMap<String, Object> cellHmap, String type);

  List<PdfParagraph> createNoticePdfParagraphs(HashMap<String, Object> hmap);
  List<PdfParagraph> createMissionPdfParagraphs(HashMap<String, Object> hmap);

  Table createNoticeTable(HashMap<String, Object> cellHmap, String type);
}
