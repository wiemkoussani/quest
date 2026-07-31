package com.africinvest.utils;

import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;

public class PdfParagraph extends Paragraph {

  public PdfParagraph(PdfText text, TextAlignment alignment, String content, Border border) {
    super(text);
    if (alignment != null) {
      setTextAlignment(alignment);
    }
    if (content != null) {
      add(content);
    }
    if (border != null) {
      setBorder(border);
    }
  }

  public PdfParagraph(String text, TextAlignment alignment, String content, SolidBorder border) {
    super(text);
    if (alignment != null) {
      setTextAlignment(alignment);
    }
    if (content != null) {
      add(content);
    }
    if (border != null) {
      setBorder(border);
    }
  }
}
