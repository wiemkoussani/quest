package com.africinvest.erp.service.impl.exportExcelCSV.fees;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.dto.commons.FeesDto;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesExportDto;
import com.africinvest.erp.dto.exportCSVExcel.fees.FeesHistoryExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.service.Commons.IFeesSpecificationProvider;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.fees.IFeesExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
public class FeesExportServiceImpl implements IFeesExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IForexService forexService;
  private final DealRepository dealRepository;
  private final FeesRepository feesRepository;
  private final DocumentRepository documentRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<Fees> cellBuilder;
  private final ICellBuilder<FeesHistory> feesHistoryCellBuilder;
  private final IFeesSpecificationProvider feesSpecificationProvider;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final GenericExportService genericExportService;


  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  @Transactional
  public DocumentDto exportFiltredFees(HttpServletRequest request, HttpServletResponse response,
      FeesFilterDto feesFilterDto) throws DocumentNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    List<Long> funds = new ArrayList<Long>();
    List<String> classifications = new ArrayList<String>();
    List<Long> companies = new ArrayList<Long>();
    List<Long> advisors = new ArrayList<Long>();

    for (AfricinvestEntityDto dto : feesFilterDto.getFunds()) {
      funds.add(dto.getId());
    }
    for (ParameterDto dto : feesFilterDto.getClassifications()) {
      classifications.add(dto.getValue());
    }

    for (AfricinvestEntityDto dto : feesFilterDto.getCompanies()) {
      companies.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : feesFilterDto.getAdvisors()) {
      advisors.add(dto.getId());
    }

    ResultListWrapper<Fees> fees = feesRepository.findFeesCustom(funds, companies, advisors,
        classifications, null,
        false);
    try {
      documentDto = constructFeesRecords((List<Fees>) fees.getResults());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportFiltredRegisterFees(HttpServletRequest request,
      HttpServletResponse response,
      FeesFilterDto feesFilterDto) throws DocumentNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    List<Long> funds = new ArrayList<Long>();
    List<String> classifications = new ArrayList<String>();
    List<Long> companies = new ArrayList<Long>();
    List<Long> advisors = new ArrayList<Long>();

    for (AfricinvestEntityDto dto : feesFilterDto.getFunds()) {
      funds.add(dto.getId());
    }
    for (ParameterDto dto : feesFilterDto.getClassifications()) {
      classifications.add(dto.getValue());
    }

    for (AfricinvestEntityDto dto : feesFilterDto.getCompanies()) {
      companies.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : feesFilterDto.getAdvisors()) {
      advisors.add(dto.getId());
    }

    ResultListWrapper<Fees> fees = feesRepository.findFeesCustom(funds, companies, advisors,
        classifications, null,
        false);
    try {
      documentDto = constructRegisterFeesRecords((List<Fees>) fees.getResults());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public DocumentDto constructFeesRecords(List<Fees> fees) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Company", "Fund", "Advisor", "Scope of service", "Classification",
          "Approved budget(Lcy)", "Invoiced(Lcy)", "Paid(Lcy)", "Paid(Fcy)", "Re-invoiced Amount",
          "To");
      for (Fees fee : fees) {
        FeesDto feesDto = calculateHistoryPaidIn(fee);
        csvPrinter.printRecord(
            fee.getDeal().getCompany() == null ? ""
                : ExportUtils.csvInjectionProtection(fee.getDeal().getCompany().getShortName()),
            fee.getDeal().getFirstInvestment().getInvestmentEntity() == null ? ""
                : ExportUtils.csvInjectionProtection(
                    fee.getDeal().getFirstInvestment().getInvestmentEntity().getShortName()),
            fee.getAdvisor() == null ? ""
                : ExportUtils
                    .csvInjectionProtection(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fee.getAdvisor()).getName()),
            (fee.getScopeOfServices() == null) ? ""
                : ExportUtils.csvInjectionProtection(fee.getScopeOfServices()),
            (fee.getClassification() == null) ? ""
                : ExportUtils.csvInjectionProtection(fee.getClassification().getValue()),
            df.format(fee.getApprovedBudgetInLcy()), df.format(feesDto.getInvoiced()),
            df.format(feesDto.getPaid()), df.format(feesDto.getPaidFcy()),
            (fee.getAmountToBeReInvoiced()) == null ? "" : fee.getAmountToBeReInvoiced().toString(),
            (fee.getProvider() == null) ? ""
                : africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fee.getProvider()).getName());
      }
      csvPrinter.flush();
      Document document = new Document("exportFees.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(document));
      return documentDto;
    }
  }


  @Transactional
  public FeesDto calculateHistoryPaidIn(Fees fees) {
    FeesDto feesDto = new FeesDto();
    if (fees.getHistory() != null) {
      List<FeesHistory> histories = fees.getHistory();
      Double paid = 0.0;
      Double paidFcy = 0.0;
      Double invoiced = 0.0;
      for (FeesHistory history : histories) {
        if (history.getPaidInLcy() != null) {
          paid += history.getPaidInLcy();
        }
        if (history.getPaidInFcy() != null) {
          paidFcy += history.getPaidInFcy();
        }
        if (history.getInvoicedInLcy() != null) {
          invoiced += history.getInvoicedInLcy();
        }
      }
      feesDto.setPaid(paid);
      feesDto.setPaidFcy(paidFcy);
      feesDto.setInvoiced(invoiced);
    }
    return feesDto;
  }

  @Override
  @Transactional
  public DocumentDto exportAllFees(HttpServletRequest request, HttpServletResponse response)
      throws DocumentNotFoundException {
    List<Fees> fees = feesRepository.findAllByOrderByCreationDateDesc();
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructFeesRecords(fees);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportRegisterFees(Long feesId) throws DocumentNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    List<Fees> fees = new ArrayList<Fees>();
    fees.add(feesRepository.findById(feesId).orElse(null));
    try {
      documentDto = constructRegisterFeesRecords(fees);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportAllRegisterFees() throws DocumentNotFoundException {
    DocumentDto documentDto = new DocumentDto();
    List<Fees> fees = feesRepository.findAll();
    try {
      documentDto = constructRegisterFeesRecords(fees);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public DocumentDto constructRegisterFeesRecords(List<Fees> feesList) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);

    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Company", "Fund", "Advisory", "Scope of service", "Date",
          "Invoiced(Lcy)",
          "Paid(Lcy)", "Paid(Fcy)", "Description");
      for (Fees fees : feesList) {
        for (FeesHistory feesHistory : fees.getHistory()) {
          String date = null;
          SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
          if (feesHistory.getDate() != null) {
            date = format.format(feesHistory.getDate());
          }
          String description = "";
          if (feesHistory.getDescription() != null) {
            org.jsoup.nodes.Document doc = Jsoup.parse(feesHistory.getDescription());
            description = doc.text().replaceAll(RegexConstants.NEWLINE, "");

          }
          csvPrinter
              .printRecord(
                  fees.getDeal().getCompany() == null ? ""
                      : ExportUtils
                          .csvInjectionProtection(fees.getDeal().getCompany().getShortName()),
                  fees.getDeal().getFirstInvestment().getInvestmentEntity() == null ? ""
                      : ExportUtils.csvInjectionProtection(fees.getDeal().getFirstInvestment()
                          .getInvestmentEntity().getShortName()),
                  fees.getAdvisor() == null ? ""
                      : ExportUtils.csvInjectionProtection(
                          africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fees.getAdvisor()).getName()),
                  (fees.getScopeOfServices() == null) ? ""
                      : ExportUtils.csvInjectionProtection(fees.getScopeOfServices()),
                  date, df.format(feesHistory.getInvoicedInLcy()),
                  df.format(feesHistory.getPaidInLcy()), df.format(feesHistory.getPaidInFcy()),
                  description);
        }
      }
      csvPrinter.flush();
      Document document = new Document("exportRegisterFees.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(document));
      return documentDto;
    }
  }

  @Override
  public DocumentDto exportEnhancedFees(
      HttpServletRequest request,
      HttpServletResponse response,
      FeesExportDto exportDto,
      SpecificationConfig specificationConfig) {
    Specification<Fees> specification =
        Specification.where(
            new EntitySpecification<>(
                this.feesSpecificationProvider.getFeesSpecification(
                    exportDto.getFilterDto(), specificationConfig),
                specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getFeesSpecification());
    List<Fees> fees = feesRepository.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
      documentDto =  genericExportService.createAndSaveExportDocument(
              exportDto, fees, this.cellBuilder, "exportFees.xlsx");
      return documentDto;
  }

  @Override
  public DocumentDto exportFeesHistory(HttpServletRequest request, HttpServletResponse response, FeesHistoryExportDto feesHistoryExportDto,
      Long feeID) {
    DocumentDto documentDto = new DocumentDto();
    List<Fees> fees = new ArrayList<Fees>();
    fees.add(feesRepository.findById(feeID).orElse(null));
      documentDto =genericExportService.createAndSaveExportDocument(
              feesHistoryExportDto, fees, this.cellBuilder, "exportFeesHistory.xlsx");
      return documentDto;
  }

}
