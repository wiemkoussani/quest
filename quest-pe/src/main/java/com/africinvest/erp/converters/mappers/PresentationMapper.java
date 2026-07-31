package com.africinvest.erp.converters.mappers;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public abstract class PresentationMapper {

  private static final double ZOOM = 2;
  protected InputStream pptFile;
  protected OutputStream pdfFile;
  private String inputPath;
  private String outPath;
  private AffineTransform at = new AffineTransform();

  protected static InputStream getInFileStream(String inputFilePath) throws FileNotFoundException {
    File inFile = new File(inputFilePath);
    return new FileInputStream(inFile);
  }

  protected static OutputStream getOutFileStream(String outputFilePath) throws IOException {
    File outFile = new File(outputFilePath);
    return new FileOutputStream(outFile);
  }

  public void convert(String in, String out) {
    inputPath = in;
    outPath = out;

    try {

      pptFile = getInFileStream(inputPath);
      pdfFile = getOutFileStream(outPath);
      at.setToScale(ZOOM, ZOOM);

      Dimension pageSize = processSlides();
      Document document = new Document();

      PdfWriter writer = null;
      writer = PdfWriter.getInstance(document, pdfFile);
      document.open();

      for (int i = 0; i < getNumSlides(); i++) {

        BufferedImage bufImg = new BufferedImage((int) Math.ceil(pageSize.width * ZOOM),
            (int) Math.ceil(pageSize.height * ZOOM), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = bufImg.createGraphics();
        graphics.setTransform(at);

        graphics.setPaint(getSlideBGColor(i));
        graphics.fill(new Rectangle2D.Float(0, 0, pageSize.width, pageSize.height));
        try {
          drawOntoThisGraphic(i, graphics);
        } catch (Exception e) {
          System.out.println(e.getMessage());
        }

        Image image = Image.getInstance(bufImg, null);
        document.setPageSize(new Rectangle(image.getScaledWidth(), image.getScaledHeight()));
        document.newPage();
        image.setAbsolutePosition(0, 0);
        document.add(image);
      }
      document.close();
      writer.close();
      pptFile.close();
      pdfFile.close();

    } catch (DocumentException | IOException e) {
      System.out.println(e.getMessage());
    }

  }

  protected abstract Dimension processSlides();

  protected abstract int getNumSlides();

  protected abstract void drawOntoThisGraphic(int index, Graphics2D graphics);

  protected abstract Color getSlideBGColor(int index);

}
