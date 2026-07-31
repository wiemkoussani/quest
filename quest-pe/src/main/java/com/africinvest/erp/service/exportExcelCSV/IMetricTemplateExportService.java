package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public interface IMetricTemplateExportService {

  void setStyle(XSSFRow row, CellStyle style, int nbrOfPeriod);

  public DocumentDto exportMetricsTemplate(HttpServletRequest request, HttpServletResponse response,
      Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws DocumentNotFoundException, IOException;

  Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues);

  public DocumentDto exportMetricTemplates(HttpServletRequest request, HttpServletResponse response,
      List<TemplateDto> templates) throws DocumentNotFoundException, IOException;

  CellStyle createStyleFromRGBCode(XSSFWorkbook wb, char[] rgb);

  CellStyle createStyle(XSSFWorkbook wb, short colorIndex);

  public DocumentDto exportMetricReviewsTemplate(HttpServletRequest request,
      HttpServletResponse response, Long companyId,
      String category, MetricFilterDto filter, QuestAppTypeEnum modeType) throws DocumentNotFoundException, IOException;

}
