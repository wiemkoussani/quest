package com.africinvest.utils;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;

public class PdfCell extends Cell {

  public PdfCell(String text, TextAlignment alignment, Color backgroundColor, PdfFont font,
      Color fontColor,
      float fontSize) {
    super();
    if (text != null) {
      add(new Paragraph(text));
    }
    if (alignment != null) {
      setTextAlignment(alignment);
    }
    if (backgroundColor != null) {
      setBackgroundColor(backgroundColor);
    }
    if (font != null) {
      setFont(font);
    }
    if (fontColor != null) {
      setFontColor(fontColor);
    }
    if (fontSize != 0.0f) {
      setFontSize(fontSize);
    }
  }
}
