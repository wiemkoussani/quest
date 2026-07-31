package com.africinvest.erp.converters.mappers;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.io.IOException;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFSlide;

public class PptxMapper extends PresentationMapper {

  private XSLFSlide[] slides;

  public PptxMapper() {
    super();
  }

  @Override
  protected Dimension processSlides() {
    XMLSlideShow ppt = null;
    try {
      ppt = new XMLSlideShow(pptFile);
    } catch (IOException e) {
      System.out.println(e.getMessage());
    }
    Dimension dimension = null;
    if (ppt != null) {
      dimension = ppt.getPageSize();
      slides = ppt.getSlides().toArray(new XSLFSlide[0]);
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
    return slides[index].getBackground().getFillColor();
  }
}
