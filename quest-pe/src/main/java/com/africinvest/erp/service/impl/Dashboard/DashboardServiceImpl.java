package com.africinvest.erp.service.impl.Dashboard;

import com.africinvest.erp.converters.mappers.DashboardMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.dashboard.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.dashboard.DashboardLastPipelineChangesDto;
import com.africinvest.erp.dto.dashboard.DashboardMapPipelineCompaniesDto;
import com.africinvest.erp.dto.dashboard.DashboardPtfCompaniesDataDto;
import com.africinvest.erp.dto.dashboard.DashboardStatisticDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorPortalFundPerformance;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.dashboard.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.service.Dashboard.IDashboardService;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.FileUtils;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

  public static final int DEFAULT_PAGE_SIZE = 4;
  public static final int FUND_PERFORMANCE_PAGE_SIZE = 20;
  public static final int PERCENTAGE_DIVISOR = 100;
  private static final CalculationKey calculationKey = CalculationKey.INVESTOR_PORTALS_MODE;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DashboardStatisticRepository dashboardStatisticRepository;
  private final DashboardPtfCompaniesDataRepository dashboardPtfCompaniesDataRepository;
  private final DashboardLastPipelineChangesRepository dashboardLastPipelineChangesRepository;
  private final DashboardMapPipelineCompaniesRepository dashboardMapPipelineCompaniesRepository;
  private final DashboardChartRepository dashboardChartRepository;
  private final IParameterService parameterService;
  private final DocumentRepository documentRepository;
  private final IFundPerformanceService fundPerformanceService;
  private final DashboardMapper dashboardMapper;
  private final DocumentMapper documentMapper;
  private final IQuestConfigService questConfigService;
  @Value("${application.temporaryFileImport}")
  private String exportPath;
  @Value("${application.client}")
  private String client;
  private List<String> investorAccountRowFields = new ArrayList<>() {
    {
      add("Year");
      add("Currency");
      add("Fund Size");
      add("Committed Capital");
      add("% held");
      add("Paid-In Capital");
      add("% Paid-In");
      add("Uncalled Capital");
      add("Distributed Capital");
      add("Residual Value");
      add("Total Value");
      add("DPI");
      add("RVPI");
      add("TVPI");
      add("Gross IRR");
      add("Net IRR");
    }
  };
  private List<String> mcpInvestorAccountRowFields = new ArrayList<String>() {
    {
      add("Year");
      add("Currency");
      add("Fund Size");
      add("Committed Capital");
      add("% Ownership");
      add("Total Contributions");
      add("% Paid-In");
      add("Uncalled Capital");
      add("Distributed Capital");
      add("Residual Value");
      add("Total Value");
      add("DPI");
      add("RVPI");
      add("TVPI");
      add("Gross IRR");
      add("Net IRR");
    }
  };

  @Override
  public DashboardStatisticDto getDashboard() {
    Calendar calendar = Calendar.getInstance();
    calendar.add(Calendar.MONTH, -7);
    DashboardStatistic dashboardStatistic = dashboardStatisticRepository.findByMaxValuationDate();

    List<DashboardPtfCompaniesData> dashboardPtfCompanies = dashboardPtfCompaniesDataRepository
        .findListPtfCompanies(PageRequest.of(0, DEFAULT_PAGE_SIZE));
    List<DashboardPtfCompaniesDataDto> listPtfCompaniesDto = new ArrayList<>();

    List<DashboardLastPipelineChanges> dashboardLastPipelineChanges = CollectionUtils
        .toList(dashboardLastPipelineChangesRepository.findAll());
    List<DashboardLastPipelineChangesDto> dashboardLastPipelineChangesDto = new ArrayList<>();

    List<DashboardChart> dashboardChart = CollectionUtils
        .toList(dashboardChartRepository.findDashboardChart(calendar.getTime()));
    List<DashboardMapPipelineCompanies> dashboardMapPipelineCompanies = CollectionUtils
        .toList(dashboardMapPipelineCompaniesRepository.findAll());
    List<DashboardMapPipelineCompaniesDto> dashboardMapPipelineCompaniesDto = new ArrayList<>();

    for (DashboardPtfCompaniesData ptfCompany : dashboardPtfCompanies) {
      System.out.println("ptfNumber :" + ptfCompany.getPtfNumber());
      listPtfCompaniesDto.add(
          dashboardMapper.dashboardPtfCompaniesDataToDashboardPtfCompaniesDataDto(ptfCompany));
    }

    for (DashboardLastPipelineChanges pipeline : dashboardLastPipelineChanges) {
      dashboardLastPipelineChangesDto.add(
          dashboardMapper.DashboardLastPipelineChangesToDashboardLastPipelineChangesDto(pipeline));
    }

    for (DashboardMapPipelineCompanies map : dashboardMapPipelineCompanies) {
      dashboardMapPipelineCompaniesDto.add(
          dashboardMapper.dashboardMapPipelineCompaniesToDashboardMapPipelineCompaniesDto(map));
    }

    DashboardStatisticDto dashboardDto = dashboardMapper.dashboardStatisticToDashboardStaticDto(
        dashboardStatistic);
    dashboardDto.setListPtfCompanies(listPtfCompaniesDto);
    dashboardDto.setDashboardLastPipelineChangesDto(dashboardLastPipelineChangesDto);
    dashboardDto.setDashboardChartDto(
        dashboardMapper.dashboardChartListToDashboardChartDto(dashboardChart));
    dashboardDto.setDashboardMapPipelineCompanies(dashboardMapPipelineCompaniesDto);
    return dashboardDto;
  }

  @Override
  public DocumentDto exportInvestorCapitalAccount(Long... investorId) throws DocumentNotFoundException {
    ResultListWrapper<InvestorPortalFundPerformance> investorCapitalAccount = fundPerformanceService
        .getFundsPerformanceByInvestor(1, new Date(), FUND_PERFORMANCE_PAGE_SIZE, investorId);
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructCapitalAccountRecords(investorCapitalAccount);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  private DocumentDto constructCapitalAccountRecords(
      ResultListWrapper<InvestorPortalFundPerformance> investorCapitalAccount) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);
    List<InvestorPortalFundPerformance> fundPerformanceList = (List<InvestorPortalFundPerformance>) investorCapitalAccount
        .getResults();
    Collections.sort(fundPerformanceList, Collections.reverseOrder());
    HashMap<String, Object> rowTotalValues = new HashMap<>();
    List<String> excludedTotalFields = new ArrayList<String>() {
      {
        add("Year");
        add("Currency");
        add("Gross IRR");
        add("Net IRR");
      }
    };
    List<String> fields =
        questConfigService.isApplicableValue(calculationKey, CalculationMode.LIMITED_DATA) ? mcpInvestorAccountRowFields
            : investorAccountRowFields;
    for (String field : fields) {
      if (!excludedTotalFields.contains(field)) {
        rowTotalValues.put(field, null);
      }
    }
    rowTotalValues = constructRowTotalsMap(rowTotalValues, investorCapitalAccount.getTotals());
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      List<String> fundNames = new ArrayList<String>() {
        {
          add("Funds");
        }
      };
      for (InvestorPortalFundPerformance fundPerformance : fundPerformanceList) {
        fundNames.add(fundPerformance.getFundShortName());
      }
      fundNames.add("Total");
      for (String field : fundNames) {
        csvPrinter.print(field);
      }
      csvPrinter.println();

      for (String field : fields) {
        csvPrinter.print(field);
        for (Object value : constructRowDocumentFromBasedOnField(field, fundPerformanceList)) {
          csvPrinter.print(value);
        }
        csvPrinter.print((rowTotalValues.get(field) != null) ? rowTotalValues.get(field) : "");
        csvPrinter.println();
      }
      csvPrinter.flush();
      Document document = new Document("exportCashflows.csv", uniqueName + ".csv", filePath);
      return documentMapper.documentToDocumentDto(
          documentRepository.save(document));
    }

  }

  private List<Object> constructRowDocumentFromBasedOnField(String field,
      List<InvestorPortalFundPerformance> fundPerformanceList) {
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    NumberFormat nf = NumberFormat.getPercentInstance(Locale.US);
    List<Object> result = new ArrayList<>();
    switch (field) {
      case "Year": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getYear).forEach(result::add);
        break;
      }
      case "Currency": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getCurrency).forEach(result::add);
        break;
      }
      case "Fund Size": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getFundSize).map(df::format).forEach(result::add);
        break;
      }
      case "Committed Capital": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getInvestorCommitments).map(df::format).forEach(result::add);
        break;
      }
      case "% held":
      case "% Ownership": {
        fundPerformanceList.stream().map(fundPerformance -> fundPerformance.getHeldPercentage() / PERCENTAGE_DIVISOR).map(nf::format)
            .forEach(result::add);
        break;
      }
      case "Paid-In Capital":
      case "Total Contributions": {
        fundPerformanceList.stream()
            .map(fundPerformance -> questConfigService.isApplicableValue(calculationKey, CalculationMode.LIMITED_DATA) ?
                Math.abs(fundPerformance.getPaidInCapital()) : fundPerformance.getPaidInCapital()).map(df::format).forEach(result::add);

        break;
      }
      case "Uncalled Capital": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getUncalledCapital).map(df::format).forEach(result::add);

        break;
      }
      case "Total Value": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getTotalValue).map(df::format).forEach(result::add);
        break;
      }
      case "Gross IRR": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getGrossIRR).map(value -> formatDoubleValue(nf, value))
            .forEach(result::add);
        break;
      }
      default: {
        System.out.println("Unrecognized field :" + field);
        break;
      }
    }
    addNetPerformanceFields(field, fundPerformanceList, nf, result, df);
    return result;
  }

  public void addNetPerformanceFields(String field, List<InvestorPortalFundPerformance> fundPerformanceList, NumberFormat nf,
      List<Object> result,
      DecimalFormat df) {
    switch (field) {
      case "% Paid-In": {
        fundPerformanceList.stream().map(fundPerformance -> fundPerformance.getPaidInPercentage() / PERCENTAGE_DIVISOR).map(nf::format)
            .forEach(result::add);
        break;
      }
      case "Distributed Capital": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getDistributedCapital).map(df::format).forEach(result::add);
        break;
      }
      case "Residual Value": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getResidualValue).map(value -> formatDoubleValue(df, value))
            .forEach(result::add);
        break;
      }
      case "DPI": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getDpi).map(df::format).forEach(result::add);
        break;
      }
      case "RVPI": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getRvpi).map(df::format).forEach(result::add);
        break;
      }
      case "TVPI": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getTvpi).map(df::format).forEach(result::add);
        break;
      }
      case "Net IRR": {
        fundPerformanceList.stream().map(InvestorPortalFundPerformance::getNetIRR).map(value -> formatDoubleValue(nf, value))
            .forEach(result::add);
        break;
      }
      default: {
        System.out.println("Unrecognized field :" + field);
        break;
      }
    }
  }

  public String formatDoubleValue(NumberFormat numberFormat, Double value) {
    if (value == null) {
      return "";
    }
    return numberFormat.format(value);
  }

  private HashMap<String, Object> constructRowTotalsMap(HashMap<String, Object> rowTotalValues,
      Map<String, Object> totals) {
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    NumberFormat nf = NumberFormat.getPercentInstance(Locale.US);
    for (Map.Entry<String, Object> entry : rowTotalValues.entrySet()) {
      switch (entry.getKey()) {
        case "Fund Size": {
          entry.setValue((totals.get("fundSize") != null) ? df.format(totals.get("fundSize")) : "");
          break;
        }
        case "Committed Capital": {
          entry.setValue((totals.get("investorCommitments") != null) ? df.format(totals.get("investorCommitments")) : "");
          break;
        }
        case "% held":
        case "% Ownership": {
          entry.setValue(
              (totals.get("heldPercentage") != null) ? nf.format(
                  Double.valueOf(totals.get("heldPercentage").toString()) / PERCENTAGE_DIVISOR) : "");
          break;
        }
        case "Paid-In Capital":
        case "Total Contributions": {
          entry.setValue(
              (totals.get("paidInCapital") != null) ? (questConfigService.isApplicableValue(calculationKey, CalculationMode.LIMITED_DATA) ?
                  df.format(Math.abs(Double.valueOf(totals.get("paidInCapital").toString()))) : df.format(totals.get("paidInCapital")))
                  : "");
          break;
        }
        case "% Paid-In": {
          entry.setValue(
              (totals.get("paidInPercentage") != null) ? nf.format(
                  Double.valueOf(totals.get("paidInPercentage").toString()) / PERCENTAGE_DIVISOR) : "");
          break;
        }
        case "Uncalled Capital": {
          entry.setValue(
              (totals.get("uncalledCapital") != null) ? df.format(totals.get("uncalledCapital")) : "");
          break;
        }
        case "Distributed Capital": {
          entry.setValue(
              (totals.get("distributedCapital") != null) ? df.format(totals.get("distributedCapital")) : "");
          break;
        }
        case "Residual Value": {
          entry.setValue(
              (totals.get("residualValue") != null) ? df.format(totals.get("residualValue")) : "");
          break;
        }
        case "Total Value": {
          entry.setValue(
              (totals.get("totalValue") != null) ? df.format(totals.get("totalValue")) : "");
          break;
        }
        case "DPI": {
          entry.setValue((totals.get("dpi") != null) ? df.format(totals.get("dpi")) : "");
          break;
        }
        case "RVPI": {
          entry.setValue((totals.get("rvpi") != null) ? df.format(totals.get("rvpi")) : "");
          break;
        }
        case "TVPI": {
          entry.setValue((totals.get("tvpi") != null) ? df.format(totals.get("tvpi")) : "");
          break;
        }
        default: {
          System.out.println("Unrecognized key :" + entry.getKey());
          break;
        }
      }
    }
    return rowTotalValues;
  }

}
