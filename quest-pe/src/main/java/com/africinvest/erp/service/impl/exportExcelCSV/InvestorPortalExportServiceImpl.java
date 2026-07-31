package com.africinvest.erp.service.impl.exportExcelCSV;

import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.FundPerformanceSimulationDto;
import com.africinvest.erp.dto.fundRaising.FundShareholdingDto;
import com.africinvest.erp.dto.shareholding.ShareholdingStats;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.service.Fund.IFundPerformanceService;
import com.africinvest.erp.service.Fund.IFundPerformanceSimulator;
import com.africinvest.erp.service.Fund.IFundShareholdingService;
import com.africinvest.erp.service.exportExcelCSV.IInvestorPortalExportService;
import com.africinvest.erp.service.impl.Fund.FundPerformanceTask;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.formatters.NumericFormatter;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorPortalExportServiceImpl implements IInvestorPortalExportService {

  public static final int PERCENTAGE_BASE = 100;
  public static final int PERCENTAGE_FACTOR = 100;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final InvestorPortalSession investorPortalSession;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final DocumentRepository documentRepository;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final IFundShareholdingService fundShareholdingService;
  private final FundRepository fundRepository;
  private final FundMapper fundMapper;
  private final InvestorPortalSession sessionBean;
  private final IFundPerformanceSimulator fundSimulator;
  private final IPortfolioService portfolioService;
  private final DocumentMapper documentMapper;
  private final IFundPerformanceService fundPerformanceService;
  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  @Transactional
  public DocumentDto exportPortfolioByInvestorByFundId(Long fundId, Date calculationDate, int lfcy,
      String searchTerm)
      throws IOException, IllegalStatementException {
    searchTerm = "%" + searchTerm + "%";
    Long investorId = investorPortalSession.getActiveInvestor().getId();
    List<Deal> deals = portfolioService.findPortfolioByInvestorAndFund(investorId, fundId,
        searchTerm);

    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance = new ArrayList<DealPortfolioWithPerformanceSimulation>();
    for (Deal deal : deals) {
      PortfolioPerformanceSimulation performance = portfolioSimulator
          .simulatePortfolioPerformance(deal, calculationDate, lfcy, DataFetchModeEnum.DB)
          .getPortfolioPerformance();
      DealPortfolioWithPerformanceSimulation dealWithPerformance = new DealPortfolioWithPerformanceSimulation(
          deal, performance);
      dealsWithPerformance.add(dealWithPerformance);
    }
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructDealRecords(dealsWithPerformance);

    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public DocumentDto constructDealRecords(
      List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);

    // DecimalFormat df = new DecimalFormat(",###");
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    NumberFormat nf = NumberFormat.getPercentInstance(Locale.US);
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Company", "Inv.Date", "Ex/Val.Date", "Inv.Eq", "Inv.Debt", "Tot.Inv",
          "%Held",
          "%div", "Cap.Gain", "Cost.Mult", "Gross IRR", "Unrealized Cap.Gain",
          "Unrealized Cost.Mult",
          "Unrealized IRR", "Overall Cap.Gain", "Overall Cost.Mult", "Overall IRR");
      for (DealPortfolioWithPerformanceSimulation dealWithPerformance : dealsWithPerformance) {
        Deal deal = dealWithPerformance.getDeal();
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        PortfolioPerformanceSimulation performance = dealWithPerformance.getPerformance();

        csvPrinter.printRecord(
            deal.getCompany() == null ? ""
                : ExportUtils.csvInjectionProtection(deal.getCompany().getShortName()),
            performance.getFirstInvestmentDate() == null ? ""
                : format.format(performance.getFirstInvestmentDate()),
            performance.getLastDivestmentValoDate() == null ? ""
                : format.format(performance.getLastDivestmentValoDate()),
            df.format(performance.getInvestedInEquity()),
            df.format(performance.getInvestedInDebt()),
            df.format(performance.getTotalInvested()), nf.format(performance.getHeld() / PERCENTAGE_BASE),
            nf.format(performance.getDivested() / PERCENTAGE_BASE), nf.format(performance.getCapitalGain()),
            df.format(performance.getCostMultiple()),
            performance.getGrossIrr() == null ? "-" : nf.format(performance.getGrossIrr() / PERCENTAGE_BASE),
            df.format(performance.getUnrealizedCapitalGain()),
            performance.getUnrealizedCostMultiple(),
            performance.getUnrealizedGrossIrr() == null ? "-"
                : nf.format(performance.getUnrealizedGrossIrr() / PERCENTAGE_BASE),
            df.format(performance.getOverallCapitalGain()), performance.getOverallCostMultiple(),
            performance.getOverallGrossIrr() == null ? "-"
                : nf.format(performance.getOverallGrossIrr() / PERCENTAGE_BASE));
      }
      csvPrinter.flush();
      Document document = new Document("fundPortfolios.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(document));
      return documentDto;
    }
  }

  @Override
  @Transactional
  public DocumentDto exportShareholdingsByFund(Long fundId, String searchTerm)
      throws DocumentNotFoundException {
    HashMap<Investor, ShareholdingStats> shareholdingStats = new HashMap<>();
    List<FundShareholding> fundShareholdings = fundShareholdingRepository
        .findByFundIdAndInvestorInvestorEntityNameIgnoreCaseContaining(fundId, searchTerm);
    Date calculationDate = new Date();
    Fund fund = fundRepository.findById(fundId).orElse(null);
    for (CapitalCallAndDist capCallDist : fund.getCapitalCallsAndDistributions()) {
      if (capCallDist.getDate().getTime() <= calculationDate.getTime()) {
        ShareholdingStats stats = fundShareholdingService.getShareholdingStats(capCallDist,
            shareholdingStats.get(capCallDist.getInvestor()));
        shareholdingStats.put(capCallDist.getInvestor(), stats);
      }
    }

    List<FundShareholdingDto> fundShareholdingDtoList = new ArrayList<FundShareholdingDto>();
    double totalCommitments = 0;
    for (FundShareholding shareholding : fundShareholdings) {
      totalCommitments += shareholding.getCommitment();
      if (shareholding.getClosingDate().getTime() <= calculationDate.getTime()) {
        FundShareholdingDto shareholdingDto = fundMapper.fundShareholdingToFundShareholdingDto(
            shareholding);
        ShareholdingStats investorShareholdingStats = shareholdingStats.get(
            shareholding.getInvestor());
        if (investorShareholdingStats != null) {
          investorShareholdingStats.setTotalCommitment(
              investorShareholdingStats.getTotalCommitment() + shareholding.getCommitment());
        } else {
          investorShareholdingStats = new ShareholdingStats();
          investorShareholdingStats.setTotalCommitment(shareholding.getCommitment());
        }
        shareholdingDto.setStats(investorShareholdingStats);
        fundShareholdingDtoList.add(shareholdingDto);

      }
    }
    // calculate commitment portions
    float dpi, rvpi, tvpi;
    double paidInCapital;
    if (Math.abs(totalCommitments) > 0) {
      for (FundShareholdingDto fundShareholdingDto : fundShareholdingDtoList) {
        ShareholdingStats fundShareholdingStats = fundShareholdingDto.getStats();
        if (fundShareholdingStats != null) {
          fundShareholdingStats.setTotalCommitmentPortion(NumericFormatter
              .formatRateFloat(
                  fundShareholdingStats.getTotalCommitment() / totalCommitments * PERCENTAGE_FACTOR));
          // calculate dpi, rvpi, tvpi
          if ((paidInCapital = Math.abs(fundShareholdingStats.getPaidIn())) > 0) {
            dpi = (float) Math.abs(fundShareholdingStats.getDistributed() / paidInCapital);
            rvpi = (float) Math.abs(fundShareholdingStats.getResidualValue() / paidInCapital);
            tvpi = dpi + rvpi;
            fundShareholdingStats.setDpi(dpi);
            fundShareholdingStats.setRvpi(rvpi);
            fundShareholdingStats.setTvpi(tvpi);
          }
        }
      }
    }
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructSharholdingRecords(fundShareholdingDtoList);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Transactional
  public DocumentDto constructSharholdingRecords(List<FundShareholdingDto> fundShareholdings)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);

    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    NumberFormat nf = NumberFormat.getPercentInstance(Locale.US);
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Investor name", "Date", "Closing type", "Commitment(Fcy)",
          "%Commitment",
          "Paid In(Fcy)", "Distributed(Fcy)", "Residual value", "DPI", "RVPI", "TVPI");
      for (FundShareholdingDto fundShareholding : fundShareholdings) {
        SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
        ShareholdingStats stats = fundShareholding.getStats();
        csvPrinter.printRecord(fundShareholding.getInvestor().getInvestorEntity().getName(),
            fundShareholding.getClosingDate() == null ? ""
                : format.format(fundShareholding.getClosingDate()),
            fundShareholding.getClosingType() == null ? ""
                : fundShareholding.getClosingType().getValue(),
            df.format(fundShareholding.getCommitment()),
            df.format(stats.getTotalCommitmentPortion()) + "%",
            df.format(stats.getPaidIn()), df.format(stats.getDistributed()),
            df.format(stats.getResidualValue()), df.format(stats.getDpi()),
            df.format(stats.getRvpi()),
            df.format(stats.getTvpi()));
      }
      csvPrinter.flush();
      Document document = new Document("FundShareholdings.csv", uniqueName + ".csv", filePath);
      return documentMapper.documentToDocumentDto(
          documentRepository.save(document));
    }
  }

  @Override
  @Transactional
  public DocumentDto exportFundsByInvestor(String searchTerm, Date calculationDate) throws DocumentNotFoundException {
    Long investorId = sessionBean.getActiveInvestor().getId();
    List<Fund> funds = getFundsByInvestorIdWhereClosingDateBeforeCurrentDateAndFundshortNamelike(investorId, searchTerm);
    List<Long> fundsIds = funds.stream().map(Fund::getId).toList();
    FundPerformanceUsefulCollectionsWrapper usefulCollectionsWrapper = new FundPerformanceUsefulCollectionsWrapper();
    //Vector<FundGridDto> fundsDto = new Vector<FundGridDto>();
    Vector<FundGridDto> fundsDto = new Vector<>(Collections.nCopies(fundsIds.size(), null));

    PartialCashflow investorCashflow = null;

    List<Thread> fundPerformanceTasks = new ArrayList<Thread>();
    int fundIndex = 0;
    for (Long fundId : fundsIds) {
      FundPerformanceTask fundPerformanceTask = new FundPerformanceTask(
          calculationDate,
          usefulCollectionsWrapper,
          fundsDto,
          fundId,
          fundIndex,
          investorCashflow,
          fundSimulator
      );

      fundIndex++;
      Thread thread = new Thread(fundPerformanceTask);
      fundPerformanceTasks.add(thread);
      thread.start();

    }

    for (Thread thread : fundPerformanceTasks) {
      try {
        thread.join();
      } catch (InterruptedException e) {
        // TODO Auto-generated catch block
        logger.error("An error occurred", e);
      }
    }
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructFundRecords(fundsDto);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  private List<Fund> getFundsByInvestorIdWhereClosingDateBeforeCurrentDateAndFundshortNamelike(Long investorId, String searchTerm) {
    Set<Fund> fundsByInvestorIdWhereClosingDateBeforeCurrentDate = fundPerformanceService.getFundsByInvestorIdWhereClosingDateBeforeCurrentDate(
        investorId);
    return fundsByInvestorIdWhereClosingDateBeforeCurrentDate
        .stream()
        .filter(fund -> fund.getShortName().toUpperCase().contains(searchTerm.toUpperCase()))
        .toList();
  }

  @Transactional
  public DocumentDto constructFundRecords(List<FundGridDto> fundsGrid) throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));

        CSVPrinter csvPrinter = new CSVPrinter(writer,
            CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      csvPrinter.printRecord("Name", "Fund Commitment", "Paid In", "Distributed", "Residual Value",
          "DPI", "RVPI",
          "TVPI", "Net IRR", "Invested Capital", "Realized Value", "Unrealized Value",
          "Total Value",
          "Gross IRR");
      for (FundGridDto fundGrid : fundsGrid) {
        FundPerformanceSimulationDto performance = fundGrid.getFundPerformance();
        csvPrinter.printRecord(fundGrid.getName(),
            formatDecimalNumbersWithPoint(df.format(fundGrid.getTotalCommitment())),
            performance.getPaidIn() == null ? 0 : formatDecimalNumbersWithPoint(df.format(performance.getPaidIn().doubleValue())),
            performance.getDistributed() == null ? 0
                : formatDecimalNumbersWithPoint(df.format(performance.getDistributed().doubleValue())),
            performance.getResidualValue() == null ? 0
                : formatDecimalNumbersWithPoint(df.format(performance.getResidualValue().doubleValue())),
            performance.getDpi() == null ? 0 : formatDecimalNumbersWithPoint(df.format(performance.getDpi().doubleValue())),
            performance.getRvpi() == null ? 0 : formatDecimalNumbersWithPoint(df.format(performance.getRvpi().doubleValue())),
            performance.getTvpi() == null ? 0 : formatDecimalNumbersWithPoint(df.format(performance.getTvpi().doubleValue())),
            fundGrid.getNetIrr() == null ? 0 + "%"
                : formatDecimalNumbersWithPoint(df.format(fundGrid.getNetIrr().doubleValue())) + "%",
            fundGrid.getInvestedCapital() == null ? 0 : formatDecimalNumbersWithPoint(df.format(fundGrid.getInvestedCapital())),
            formatDecimalNumbersWithPoint(df.format(fundGrid.getRealizedValue())),
            formatDecimalNumbersWithPoint(df.format(fundGrid.getUnrealizedValue())),
            formatDecimalNumbersWithPoint(df.format(fundGrid.getTotalValue())),
            fundGrid.getGrossIrr() == null ? 0 + "%"
                : formatDecimalNumbersWithPoint(df.format(fundGrid.getGrossIrr().doubleValue()) + "%"));
      }
      csvPrinter.flush();
      Document document = new Document("funds.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(document));
      return documentDto;
    }
  }

  private String formatDecimalNumbersWithPoint(String decimalNumber) {
    return decimalNumber.replace(",", "");
  }
}
