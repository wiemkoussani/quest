package com.africinvest.erp.service.ai.reporting;

public interface IReportExportService {
    
    byte[] exportToPdf(String html, String filename);

    byte[] exportToWord(String html, String filename);

    byte[] exportToPptx(String html, String filename);
}
