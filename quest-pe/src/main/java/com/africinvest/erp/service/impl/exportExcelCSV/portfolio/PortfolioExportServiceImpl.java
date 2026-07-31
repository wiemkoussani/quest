package com.africinvest.erp.service.impl.exportExcelCSV.portfolio;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.PortfolioPerformanceSimulation;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.PortfolioExportDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.PortfolioExportParamDto;
import com.africinvest.erp.dto.fund.PortfolioPerformanceSimulationIRR;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.DataFetchModeEnum;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.portfolio.IPortfolioExportService;
import com.africinvest.erp.service.impl.exportExcelCSV.DealPortfolioWithPerformanceSimulation;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioExportServiceImpl implements IPortfolioExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DealRepository dealRepository;
  private final FundRepository fundRepository;
  private final SessionBean sessionBean;
  private final DocumentRepository documentRepository;
  private final IPortfolioPerformanceSimulator portfolioSimulator;
  private final InvestorPortalSession investorSessionBean;
  private final IWorkflowService workflowService;
  private final IPortfolioService portfolioService;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DocumentMapper documentMapper;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final ICellBuilder<DealPortfolioWithPerformanceSimulation> cellBuilder;
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  private final SpecificationUtilsService specificationUtilsService;


  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Value("${application.globalFundBehavior}")
  private boolean isGlobalFundBehavior;

  @Value("${application.client}")
  private String client;

  @Transactional
  public DocumentDto constructDealRecords(
      List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance,
      List<ExportVisibilityDto> exportVisibilityDtoList)
      throws IOException {
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = exportPath + uniqueName + ".csv";
    Locale.setDefault(Locale.FRANCE);

    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.US);
    NumberFormat nf = NumberFormat.getPercentInstance(Locale.US);
    try (BufferedWriter writer =
        new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8));
        CSVPrinter csvPrinter =
            new CSVPrinter(writer, CSVFormat.EXCEL.withDelimiter(';'));) {
      writer.write('\ufeff');
      printDealRecord(csvPrinter, dealsWithPerformance, df, nf, exportVisibilityDtoList);
      Document document = new Document("exportPortfolios.csv", uniqueName + ".csv", filePath);
      DocumentDto documentDto =
          documentMapper.documentToDocumentDto(documentRepository.save(document));
      return documentDto;
    }
  }

  @Transactional
  public void printDealRecord(
      CSVPrinter csvPrinter,
      List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance,
      DecimalFormat df,
      NumberFormat nf,
      List<ExportVisibilityDto> exportVisibilityDtoList)
      throws IOException {
    csvPrinter.printRecord(this.cellBuilder.createCellsHeader(exportVisibilityDtoList));
    for (DealPortfolioWithPerformanceSimulation dealWithPerformance : dealsWithPerformance) {
      csvPrinter.printRecord(
          this.cellBuilder.createCellsValue(dealWithPerformance, exportVisibilityDtoList));
    }
    csvPrinter.flush();
  }

  @Override
  @Transactional
  public DocumentDto exportAllDeals(
      HttpServletRequest request, HttpServletResponse response, PortfolioExportParamDto dateAndFcy)
      throws DocumentNotFoundException, IllegalStatementException {
    List<Status> allPortfolioAndExited = workflowService.getAllPortfolioAndExitedStatus();
    List<Deal> deals =
        (List<Deal>) dealRepository.findPortfolio(allPortfolioAndExited, sessionBean.getUser());
    DocumentDto documentDto = new DocumentDto();
    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance =
        new ArrayList<DealPortfolioWithPerformanceSimulation>();
    for (Deal deal : deals) {
      PortfolioPerformanceSimulation performance = new PortfolioPerformanceSimulation();

      if (portfolioSimulator.simulatePortfolioPerformance(
          deal, dateAndFcy.getDate(), dateAndFcy.getFcy(), DataFetchModeEnum.DB)
          != null
          && portfolioSimulator
          .simulatePortfolioPerformance(
              deal, dateAndFcy.getDate(), dateAndFcy.getFcy(), DataFetchModeEnum.DB)
          .getPortfolioPerformance()
          != null) {
        performance =
            portfolioSimulator
                .simulatePortfolioPerformance(
                    deal, dateAndFcy.getDate(), dateAndFcy.getFcy(), DataFetchModeEnum.DB)
                .getPortfolioPerformance();
      }
      DealPortfolioWithPerformanceSimulation dealWithPerformance =
          new DealPortfolioWithPerformanceSimulation(deal, performance);
      dealsWithPerformance.add(dealWithPerformance);
    }
    try {
      documentDto = constructDealRecords(dealsWithPerformance, List.of());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportFiltredDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      PortfolioExportParamDto dateAndFcyAndFilter)
      throws DocumentNotFoundException, IllegalStatementException {
    List<Long> funds = new ArrayList<Long>();
    List<Office> offices = new ArrayList<Office>();
    DocumentDto documentDto = new DocumentDto();
    DealPortfolioFilterDto filter = dateAndFcyAndFilter.getFilter();
    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance =
        new ArrayList<DealPortfolioWithPerformanceSimulation>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    List<Long> africinvestSector = new ArrayList<Long>();
    for (ParameterDto dto : filter.getAfricinvestSector()) {
      africinvestSector.add(dto.getId());
    }
    List<Long> locationIds = new ArrayList<Long>();
    for (RegionDto dto : filter.getCountries()) {
      locationIds.add(dto.getId());
    }
    List<Long> locationFilter = new ArrayList<Long>();
    locationFilter = specificationUtilsService.getLocationFilter(locationIds);
    List<Long> sectorIds = new ArrayList<Long>();
    for (SectorDto dto : filter.getSector()) {
      sectorIds.add(dto.getId());
    }
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(sectorIds);
    for (OfficeDto dto : filter.getOffices()) {
      offices.add(dealCompanyParametersMapper.officeDtoToOffice(dto));
    }
    List<Deal> deals =
        (List<Deal>)
            dealRepository
                .findDealPortfolioCustom(
                    sectorFilter,
                    funds,
                    offices,
                    locationFilter,
                    filter.getStartInvestDate(),
                    filter.getEndInvestDate(),
                    filter.getStartExitDate(),
                    filter.getEndExitDate(),
                    africinvestSector,
                    null,
                    false)
                .getResults();
    for (Deal deal : deals) {

      PortfolioPerformanceSimulation performance =
          portfolioSimulator
              .simulatePortfolioPerformance(
                  deal,
                  dateAndFcyAndFilter.getDate(),
                  dateAndFcyAndFilter.getFcy(),
                  DataFetchModeEnum.DB)
              .getPortfolioPerformance();
      DealPortfolioWithPerformanceSimulation dealWithPerformance =
          new DealPortfolioWithPerformanceSimulation(deal, performance);
      dealsWithPerformance.add(dealWithPerformance);
    }
    try {
      documentDto = constructDealRecords(dealsWithPerformance, List.of());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  @Transactional
  public DocumentDto exportFiltredDealsByFund(Long fundId)
      throws DocumentNotFoundException, IllegalStatementException {
    DocumentDto documentDto = new DocumentDto();
    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance =
        new ArrayList<DealPortfolioWithPerformanceSimulation>();
    List<Deal> deals = portfolioService.findPortfolioByFundId(fundId, sessionBean.getUser());
    for (Deal deal : deals) {
      PortfolioPerformanceSimulation performance =
          portfolioSimulator
              .simulatePortfolioPerformance(deal, new Date(), 1, DataFetchModeEnum.DB)
              .getPortfolioPerformance();
      DealPortfolioWithPerformanceSimulation dealWithPerformance =
          new DealPortfolioWithPerformanceSimulation(deal, performance);
      dealsWithPerformance.add(dealWithPerformance);
    }
    try {
      documentDto = constructDealRecords(dealsWithPerformance, List.of());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  public DocumentDto exportFiltredInvestorPortfolios(
      HttpServletRequest request,
      HttpServletResponse response,
      PortfolioExportParamDto dateAndFcyAndFilter)
      throws IllegalStatementException {
    DealPortfolioFilterDto filter = dateAndFcyAndFilter.getFilter();
    if (filter.getFund().isEmpty()) {
      List<Fund> funds = new ArrayList<Fund>();
      Long investorId = investorSessionBean.getActiveInvestor().getId();
      funds = fundRepository.findFundsByInvestor(investorId);
      for (Fund fund : funds) {
        filter.getFund().add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(fund));
      }
    }
    List<Long> funds = new ArrayList<Long>();
    List<Office> offices = new ArrayList<Office>();
    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    List<Long> africinvestSector = new ArrayList<Long>();
    for (ParameterDto dto : filter.getAfricinvestSector()) {
      africinvestSector.add(dto.getId());
    }
    List<Long> locationIds = new ArrayList<Long>();
    for (RegionDto dto : filter.getCountries()) {
      locationIds.add(dto.getId());
    }
    List<Long> locationFilter = new ArrayList<Long>();
    locationFilter = specificationUtilsService.getSectorFilter(locationIds);
    List<Long> sectorIds = new ArrayList<Long>();
    for (SectorDto dto : filter.getSector()) {
      sectorIds.add(dto.getId());
    }
    List<Long> sectorFilter = specificationUtilsService.getSectorFilter(sectorIds);

    for (OfficeDto dto : filter.getOffices()) {
      offices.add(dealCompanyParametersMapper.officeDtoToOffice(dto));
    }
    ResultListWrapper<Deal> deals =
        dealRepository.findInvestorDealPortfolioCustom(
            sectorFilter,
            funds,
            offices,
            locationFilter,
            filter.getStartInvestDate(),
            filter.getEndInvestDate(),
            filter.getStartExitDate(),
            filter.getEndExitDate(),
            africinvestSector,
            null,
            false);
    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance =
        new ArrayList<DealPortfolioWithPerformanceSimulation>();
    for (Deal deal : deals.getResults()) {
      PortfolioPerformanceSimulationIRR simulation =
          portfolioSimulator.simulatePortfolioPerformance(
              deal,
              dateAndFcyAndFilter.getDate(),
              dateAndFcyAndFilter.getFcy(),
              DataFetchModeEnum.DB);
      DealPortfolioWithPerformanceSimulation dealWithPerformance =
          new DealPortfolioWithPerformanceSimulation(deal, simulation.getPortfolioPerformance());
      dealsWithPerformance.add(dealWithPerformance);
    }
    DocumentDto documentDto = new DocumentDto();
    try {
      documentDto = constructDealRecords(dealsWithPerformance, List.of());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }

  @Override
  public DocumentDto exportPortfolioDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      PortfolioExportDto portfolioExportDto,
      SpecificationConfig specificationConfig,
      int fcy,
      Date date,
      String displayedFollowOn,
      String portfolioType)
      throws IllegalStatementException {
    Specification<Deal> specification =
        Specification.where(
            new EntitySpecification<>(
                this.portfolioSpecificationProvider.getInPortfolioDealSpecification(
                    portfolioExportDto.getFilterDto(),
                    displayedFollowOn,
                    portfolioType,
                    specificationConfig),
                specificationConfig));

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.PIPELINE, PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), PrivilegeLevelsConstants.LIST_ACCESS,
            AccessRightsModuleEnum.PIPELINE));
    List<Deal> deals = dealRepository.findAll(accessRightsDealSpecification.and(specification));
    DocumentDto documentDto = new DocumentDto();
    List<DealPortfolioWithPerformanceSimulation> dealsWithPerformance =
        new ArrayList<DealPortfolioWithPerformanceSimulation>();
    for (Deal deal : deals) {
      PortfolioPerformanceSimulation performance = new PortfolioPerformanceSimulation();
      if (portfolioSimulator.simulatePortfolioPerformance(deal, date, fcy, DataFetchModeEnum.DB)
          != null
          && portfolioSimulator
          .simulatePortfolioPerformance(deal, date, fcy, DataFetchModeEnum.DB)
          .getPortfolioPerformance()
          != null) {
        performance =
            portfolioSimulator
                .simulatePortfolioPerformance(deal, date, fcy, DataFetchModeEnum.DB)
                .getPortfolioPerformance();
      }
      DealPortfolioWithPerformanceSimulation dealWithPerformance =
          new DealPortfolioWithPerformanceSimulation(deal, performance);
      dealsWithPerformance.add(dealWithPerformance);
    }
    try {
      documentDto =
          constructDealRecords(
              dealsWithPerformance, portfolioExportDto.getExportVisibilityListDto());
    } catch (IOException e) {
      logger.error("An error occurred", e);
    }
    return documentDto;
  }
}
