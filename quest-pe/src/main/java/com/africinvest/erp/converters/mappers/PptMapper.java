package com.africinvest.erp.converters.mappers;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.io.IOException;
import org.apache.poi.hslf.usermodel.HSLFSlide;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;

public class PptMapper extends PresentationMapper {

  private HSLFSlide[] slides;

  public PptMapper() {
    super();
  }

  @Override
  protected Dimension processSlides() {
    HSLFSlideShow ppt = null;
    try {
      ppt = new HSLFSlideShow(pptFile);
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
    Dimension dimension = null;
    if (ppt != null) {
      dimension = ppt.getPageSize();
      slides = ppt.getSlides().toArray(new HSLFSlide[0]);
    }
    return dimension;
  }

  @Override
  protected int getNumSlides() {
    return slides.length;
  }

  @Override
  protected void drawOntoThisGraphic(int index, Graphics2D graphics) {
    slides[index].draw(graphics);
  }

  @Override
  protected Color getSlideBGColor(int index) {
    return slides[index].getBackground().getFill().getForegroundColor();
  }
}
