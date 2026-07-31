package com.africinvest.utils;

import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.layout.element.Text;

public class PdfText extends Text {

  public static final float UNDERLINE_THICKNESS_DEFAULT = 1.5f;
  public static final float UNDERLINE_POSITION_DEFAULT = -2f;

  public PdfText(String text, PdfFont font, Color fontColor, Color backgroundColor, boolean bold,
      float fontSize,
      boolean underlined) {
    super(text);
    if (font != null) {
      setFont(font);
    }
    if (fontColor != null) {
      setFontColor(fontColor);
    }
    if (backgroundColor != null) {
      setBackgroundColor(backgroundColor);
    }
    if (bold) {
      setBold();
    }
    if (fontSize != 0.0f) {
      setFontSize(fontSize);
    }
    if (underlined) {
      setUnderline(UNDERLINE_THICKNESS_DEFAULT, UNDERLINE_POSITION_DEFAULT);
    }
  }

}
