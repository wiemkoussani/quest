package com.africinvest.erp.service.impl.exportExcelCSV.actionPlan;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.actionPlan.ActionPlanExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.service.ESG.IESGActionPlanSpecificationProvider;
import com.africinvest.erp.service.exportExcelCSV.esg.IESGActionPlanExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.jsoup.Jsoup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ESGActionPlanExportServiceImpl implements IESGActionPlanExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final ESGActionPlanRepository esgActionPlanRepository;
  private final DocumentRepository documentRepository;
  private final ESGActionPlanRepository actionPlanRepository;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<ESGActionPlan> cellBuilder;
  private final IESGActionPlanSpecificationProvider esgActionPlanSpecificationProvider;
  private final GenericExportService genericExportService;


  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Transactional
  public DocumentDto ConstructESGActionPlan(List<ESGActionPlan> ESGActionPlans) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";

    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.EXCEL);) {
      csvPrinter.printRecord("Company Name", "Item", "Corrective Action", "Severity", "Progress",
          "Responsible", "Completion indicator", "Planned Start Date", "Planned Completion Date",
          "Last Review Date", "Comment");
      for (ESGActionPlan esgActionPlan : ESGActionPlans) {

        String correctiveAction = "";
        if (esgActionPlan.getCorrectiveAction() != null) {
          org.jsoup.nodes.Document doc = Jsoup.parse(esgActionPlan.getCorrectiveAction());
          correctiveAction = doc.text().replaceAll(RegexConstants.NEWLINE, "");

        }
        String comment = "";
        if (esgActionPlan.getComment() != null) {
          org.jsoup.nodes.Document doc = Jsoup.parse(esgActionPlan.getComment());
          comment = doc.text().replaceAll(RegexConstants.NEWLINE, "");

        }
        csvPrinter.printRecord(
            (esgActionPlan.getCompany() == null || esgActionPlan.getCompany().getName() == null)
                ? ""
                : ExportUtils.csvInjectionProtection(esgActionPlan.getCompany().getName()),
            esgActionPlan.getStandardPerformance() == null ? ""
                : ExportUtils.csvInjectionProtection(
                    esgActionPlan.getStandardPerformance().getValue()),
            correctiveAction,
            esgActionPlan.getSeverity() == null ? "" : esgActionPlan.getSeverity().getValue(),
            esgActionPlan.getProgress(), esgActionPlan.getOtherResponsible(),
            esgActionPlan.getCompletionIndicator() == null ? ""
                : esgActionPlan.getCompletionIndicator().getValue(),
            esgActionPlan.getPlannedStartDate(), esgActionPlan.getPlannedCompletionDate(),
            esgActionPlan.getReviewDate(), comment);
      }
      csvPrinter.flush();
      Document document = new Document("exportESGActionPlan.csv", uniqueName + ".csv", filePath);
      return documentMapper.documentToDocumentDto(
          documentRepository.save(document));
    }

  }

  @Override
  @Transactional
  public DocumentDto exportAllESGActionPlans(HttpServletRequest request,
      HttpServletResponse response)
      throws DocumentNotFoundException {
    List<ESGActionPlan> ESGActionPlans = esgActionPlanRepository.findActionPlans();
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = ConstructESGActionPlan(ESGActionPlans);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  public DocumentDto exportEnhancedActionPlans(
      HttpServletRequest request,
      HttpServletResponse response,
      ActionPlanExportDto actionPlanExportDto,
      SpecificationConfig specificationConfig) {
    Specification<ESGActionPlan> specification =
        Specification.where(
            new EntitySpecification<>(
                this.esgActionPlanSpecificationProvider.getActionPlanSpecification(actionPlanExportDto.getFilterDto(), specificationConfig),
                specificationConfig));
    List<ESGActionPlan> ESGActionPlans = actionPlanRepository.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
      documentDto = genericExportService.createAndSaveExportDocument(
              actionPlanExportDto, ESGActionPlans, this.cellBuilder, "exportESGActionPlan.xlsx");

      return documentDto;
  }


}
