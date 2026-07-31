package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.parameter.OrderedParameterDto;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.service.impl.importExcel.MetricTemplateInstanceImportTask;
import com.africinvest.erp.service.impl.importExcel.TemplateDataImportTask;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceDataImportService;
import com.africinvest.erp.service.importExcel.IMetricTemplateInstanceReviewDataImportService;
import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/metrics/imports")
public class MetricsImportController {

  private final IMetricTemplateInstanceDataImportService iTemplateDataImportService;
  private final IMetricTemplateInstanceReviewDataImportService importMetricTemplateInstanceReviews;
  private final SessionBean session;
  @Value("${application.temporaryFileImport}")
  private String importPath;


  @PostMapping(value = "/{category}")
  public void importMetrics(@PathVariable String category, MultipartHttpServletRequest request)
      throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MultipartFile mpf;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      AIUser currentUser = session.getUser();
      MetricTemplateInstanceImportTask importTask = new MetricTemplateInstanceImportTask(convFile,
          currentUser,
          category, iTemplateDataImportService);
      Thread t = new Thread(importTask);
      t.start();
    }
  }

  @PostMapping(value = "/{companyId}/{category}/review")
  public void importReviewsFile(@PathVariable Long companyId, @PathVariable String category,
      MetricFilterDto filter,
      MultipartHttpServletRequest request, HttpServletResponse response)

      throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MetricFilterDto filterDto = new MetricFilterDto();
    JSONObject jsonObject = new JSONObject(request.getParameter("filter"));
    if (jsonObject.getJSONArray("templates").length() != 0) {
      Set<TemplateDto> templates = new HashSet<>();
      for (int i = 0; i < jsonObject.getJSONArray("templates").length(); i++) {
        TemplateDto templateDto = new TemplateDto();
        templateDto.setId(jsonObject.getJSONArray("templates").getJSONObject(i).getLong("id"));
        filterDto.getTemplates().add(templateDto);
      }
    }
    for (int i = 0; i < jsonObject.getJSONArray("years").length(); i++) {
      filterDto.getYears().add(jsonObject.getJSONArray("years").getInt(i));
    }

    for (int i = 0; i < jsonObject.getJSONArray("scenario").length(); i++) {
      OrderedParameterDto dto = new OrderedParameterDto();
      dto.setId(jsonObject.getJSONArray("scenario").getJSONObject(i).getLong("id"));
      filterDto.getScenario().add(dto);
    }
    for (int i = 0; i < jsonObject.getJSONArray("periodicity").length(); i++) {

      filterDto.getPeriodicity()
          .add(PeriodTypeEnum.valueOf(jsonObject.getJSONArray("periodicity").getString(i)));
    }
    if (jsonObject.get("entreeDate") != JSONObject.NULL) {
      filterDto.setEntreeDate(new Date(jsonObject.getLong("entreeDate")));
    }
    MultipartFile mpf = null;
    mpf = request.getFile(itr.next());
    String filePath = importPath + mpf.getOriginalFilename();
    File convFile = new File(filePath);
    mpf.transferTo(convFile);
    AIUser currentUser = session.getUser();
    importMetricTemplateInstanceReviews.importMetricTemplateInstanceReviews(convFile, currentUser, category,
        companyId, filterDto);
  }

  @PostMapping(value = "/{companyId}/{category}/excel-like")
  public void importExcelLikeFile(@PathVariable Long companyId, @PathVariable String category,
      MetricFilterDto filter,
      MultipartHttpServletRequest request, HttpServletResponse response)

      throws IllegalStateException, IOException {
    Iterator<String> itr = request.getFileNames();
    MetricFilterDto filterDto = new MetricFilterDto();
    JSONObject jsonObject = new JSONObject(request.getParameter("filter"));
    if (jsonObject.getJSONArray("templates").length() != 0) {
      for (int i = 0; i < jsonObject.getJSONArray("templates").length(); i++) {
        TemplateDto templateDto = new TemplateDto();
        templateDto.setId(jsonObject.getJSONArray("templates").getJSONObject(i).getLong("id"));
        filterDto.getTemplates().add(templateDto);
      }
    }
    for (int i = 0; i < jsonObject.getJSONArray("years").length(); i++) {
      filterDto.getYears().add(jsonObject.getJSONArray("years").getInt(i));
    }
    for (int i = 0; i < jsonObject.getJSONArray("scenario").length(); i++) {
      OrderedParameterDto dto = new OrderedParameterDto();
      dto.setId(jsonObject.getJSONArray("scenario").getJSONObject(i).getLong("id"));
      filterDto.getScenario().add(dto);
    }
    for (int i = 0; i < jsonObject.getJSONArray("periodicity").length(); i++) {

      filterDto.getPeriodicity()
          .add(PeriodTypeEnum.valueOf(jsonObject.getJSONArray("periodicity").getString(i)));
    }

    MultipartFile mpf;
    while (itr.hasNext()) {
      mpf = request.getFile(itr.next());
      String filePath = importPath + mpf.getOriginalFilename();
      File convFile = new File(filePath);
      mpf.transferTo(convFile);
      AIUser currentUser = session.getUser();
      TemplateDataImportTask metricTask = new TemplateDataImportTask(convFile, currentUser,
          iTemplateDataImportService, category, companyId, filterDto);
      Thread t = new Thread(metricTask);
      t.start();

    }
  }
}
