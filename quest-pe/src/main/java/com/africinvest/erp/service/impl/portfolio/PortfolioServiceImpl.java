package com.africinvest.erp.service.impl.portfolio;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.portfolio.*;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.converters.mappers.PortfolioMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.CustomChecklistMapper;
import com.africinvest.erp.converters.mappers.FicheESGMapper;
import com.africinvest.erp.converters.mappers.PostMapper;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
// ── Profile section mappers ──
import com.africinvest.erp.converters.mappers.ActivityMapper;
import com.africinvest.erp.converters.mappers.MeetingMapper;
import com.africinvest.erp.converters.mappers.DealStakeholderMapper;
import com.africinvest.erp.converters.mappers.ProcessMapper ;
import com.africinvest.erp.converters.mappers.ShareholdingMapper;
import com.africinvest.erp.converters.mappers.AffiliateMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.document.DisbursementSheetAttachement;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.checklist.BriefChecklistInstanceDto;
import com.africinvest.erp.agentic.model.deal.CommitteeMeetingModelDTO;
import com.africinvest.erp.dto.commons.FeesFilterDto;
import com.africinvest.erp.agentic.model.deal.FeesModelDTO;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.dto.followUp.FollowUpDto;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.agentic.model.deal.FollowUpSummaryModelDTO;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.agentic.model.deal.TeamMemberModelDTO;
import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import com.africinvest.erp.agentic.model.deal.FicheESGModelDTO;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.parameter.Region;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.CashflowTypeEnum;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.exception.custom.DealSpecificationException;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.portfolio.IPortfolioAlertsService;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.domain.fund.MultiCurrencyAmount;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.repository.specification.PostSpecification;
import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.service.Fund.IFundPortfolioService;
import com.africinvest.erp.service.Workflow.ITeamWorkflowService;
import com.africinvest.erp.service.process.IDealProcessInstanceService;
import com.africinvest.erp.service.financialInstrument.IInstrumentInfoService;
import com.africinvest.erp.service.Commons.IFeesService;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.checklist.IChecklistInstanceService;
import com.africinvest.erp.service.FollowUp.IFollowUpService;
import com.africinvest.erp.service.ESG.IESGActionPlanService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
// ── Profile section services ──
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyStakeholdersService;
import com.africinvest.erp.service.Company.ICompanyGovernanceAndCommitteeService;
import com.africinvest.erp.service.Company.ICompanyShareholdingService;
import com.africinvest.erp.service.Deal.IDealCoInvestorService;
import com.africinvest.erp.service.Company.ICompanyAffiliateService;
import com.africinvest.erp.service.Company.ICompanyActionService;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
// ── Profile section DTOs ──
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.agentic.model.deal.StakeholderModelDTO;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.agentic.model.deal.ActivityDealModelDTO;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.agentic.model.deal.MeetingModelDTO ;
import com.africinvest.erp.agentic.model.deal.StakeholdersByRoleModelDTO ;
import com.africinvest.erp.dto.deal.RelatedDealsDto;

import com.africinvest.erp.agentic.model.deal.GovernanceViewModelDTO ;
import com.africinvest.erp.dto.shareholding.ShareholdingStatsModelDTO;
import com.africinvest.erp.agentic.model.deal.ShareholderModelDTO;
import com.africinvest.erp.agentic.model.deal.ShareholdingModelDTO;
import com.africinvest.erp.agentic.model.deal.CoInvestorModelDTO ;
import com.africinvest.erp.dto.company.AffiliateDto;
import com.africinvest.erp.dto.company.AffiliateModelDto;
import com.africinvest.erp.agentic.model.deal.ActionModelDTO;
import com.africinvest.erp.dto.deal.DealCompanyOverviewDto;
import com.africinvest.erp.dto.deal.overview.OverviewCompanyProfileDto;
import jakarta.annotation.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.security.Principal;
import java.util.Map;
import java.util.Set;
import com.africinvest.erp.service.Commons.IPdfGeneratorService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.portfolio.IPortfolioService;
import com.africinvest.erp.service.portfolio.IPortfolioPerformanceSimulator;
import com.africinvest.utils.FileUtils;
import com.africinvest.utils.PdfCell;
import com.africinvest.utils.PdfParagraph;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.RegexConstants;
import java.util.stream.Collectors;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PortfolioServiceImpl implements IPortfolioService {

  public static final float DEFAULT_IMAGE_WIDTH = 100f;
  public static final int LIGHT_GREY_RED_COMPONENT = 253;
  public static final int LIGHT_GREY_GREEN_COMPONENT = 253;
  public static final int LIGHT_GREY_BLUE_COMPONENT = 253;
  public static final int BLACK_COMPONENT = 0;
  public static final float COLUMN_WIDTH_EXTRA_WIDE = 700F;
  public static final float COLUMN_WIDTH_MEDIUM = 300F;
  public static final float COLUMN_WIDTH_SLIT_NARROW = 255F;
  public static final float COLUMN_WIDTH_NARROW = 200F;
  public static final float CHARACTER_SPACING_DEFAULT = 2f;
  public static final int INSERT_PHASE_HISTORY_INDEX = 10;
  public static final int INSERT_IC_APPROVAL_INDEX = 11;
  public static final int INSERT_DEAL_TEAM_TABLES_INDEX = 14;
  public static final float FONT_SIZE_NORMAL = 10F;
  private final DealRepository dealRepository;
  @Autowired @Lazy
  private IFundPortfolioService fundPortfolioService;
  private final IWorkflowService workflowService;
  @Autowired @Lazy
  private IPortfolioPerformanceSimulator portfolioSimulator;
  private final FundCashflowRepository fundCashflowRepo;
  private final IPdfGeneratorService pdfGeneratorService;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final LocationMapper locationMapper;
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  @Autowired @Lazy
  private PortfolioMapper portfolioMapper;
  private final LoanRepository loanRepository;
  private final PositionRepository positionRepository;
  private final com.africinvest.erp.repository.parameter.OfficeRepository officeRepository;
  private final com.africinvest.erp.repository.parameter.SectorRepository sectorRepository;
  private final com.africinvest.erp.repository.parameter.RegionRepository regionRepository;
  private final com.africinvest.erp.repository.parameter.ParameterRepository parameterRepository;
  private final ITeamWorkflowService teamWorkflowService;
  private final IDealProcessInstanceService dealProcessInstanceService;
  private final IInstrumentInfoService instrumentInfoService;
  private final IFeesService feesService;
  private final IChecklistInstanceService checklistInstanceService;
  @Autowired @Lazy
  private IFollowUpService followUpService;
  private final IESGActionPlanService esgActionPlanService;
  private final ICompanyDealService companyDealService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final PostRepository postRepository;
  private final CommitteeMapper committeeMapper;
  private final CompanyMapper companyMapper;
  private final CustomChecklistMapper customChecklistMapper;
  @Autowired @Lazy
  private final IReceivableService receivableService;
  private final ReceivableRepository receivableRepository;
  private final AlertRepository alertRepository;
  private final ComplianceAlertRepository complianceAlertRepository;
  private final IPortfolioAlertsService portfolioAlertsService;
  private final FicheESGMapper ficheESGMapper;
  private final FollowUpMapper followUpMapper;
  private final PostMapper postMapper;
  private final com.africinvest.erp.repository.esg.ESGActionPlanRepository actionPlanRepository;

  @Autowired @Lazy
  private IActivityService activityService;
  private final ActivityMapper activityMapper;
  private final ICompanyMeetingService companyMeetingService;
  private final MeetingMapper meetingMapper;
  private final IDealCompanyStakeholdersService dealCompanyStakeholdersService;
  private final DealStakeholderMapper dealStakeholderMapper;
  private final ICompanyGovernanceAndCommitteeService companyGovernanceAndCommitteeService;
  @Autowired @Lazy
  private ICompanyService companyService;

  private final ICompanyShareholdingService companyShareholdingService;
  private final ShareholdingMapper shareholdingMapper;
  private final IDealCoInvestorService dealCoInvestorService;
  private final ICompanyAffiliateService companyAffiliateService;
  private final AffiliateMapper affiliateMapper;
  private final ICompanyActionService companyActionService;
  private final ProcessMapper processMapper;
  @Value("${application.fileUploadPath}")
  private String uploadPath;

  @Override
  @Transactional
  public List<Deal> findPortfolioByFundId(Long fundId) {
    List<Status> allPortfolioAndExitedStatusList = workflowService.getAllPortfolioAndExitedStatus();
    return dealRepository.findPortfolioByFundId(allPortfolioAndExitedStatusList, fundId);
  }

  @Override
  @Transactional
  public Page<Deal> findPortfolioByInvestor(Long investorId, int pageNumber, int itemPerPage) {
    return dealRepository.findPortfolioByInvestor(workflowService.getAllPortfolioAndExitedStatus(),
        investorId,
        PageRequest.of(pageNumber - 1, itemPerPage));
  }

  @Override
  @Transactional
  public Long countPortfolioByInvestor(Long investorId) {
    return dealRepository.countPortfolioByInvestor(workflowService.getAllPortfolioAndExitedStatus(),
        investorId);
  }

  @Override
  @Transactional
  public List<Deal> findAllPortfoliosByInvestor(Long investorId) {
    List<Status> allPortfolioStatus = workflowService.getAllPortfolioStatus();
    return dealRepository.findAllPortfoliosByInvestor(allPortfolioStatus, investorId);
  }

  @Override
  @Transactional
  public List<Deal> findPortfolioByFundId(Long fundId, AIUser user) {
    List<Status> allPortfolioAndExitedStatusList = workflowService.getAllPortfolioAndExitedStatus();
    return dealRepository.findPortfolioByFundId(allPortfolioAndExitedStatusList, fundId, user);
  }

  @Override
  @Transactional
  public List<Deal> findPortfolioByInvestor(Long investorId) {
    List<Status> allPortfolioAndExitedStatusList = workflowService.getAllPortfolioAndExitedStatus();
    return dealRepository.findPortfolioByInvestor(allPortfolioAndExitedStatusList, investorId);
  }

  @Override
  @Transactional
  public List<Deal> findPortfolioByInvestorAndFund(Long investorId, Long fundId,
      String searchTerm) {
    return dealRepository.findPortfolioByInvestorAndFund(
        workflowService.getAllPortfolioAndExitedStatus(),
        investorId, fundId, searchTerm);
  }


  @Override
  public List<String> getAllPortfolioSectors() {
    return sectorRepository.findByActiveTrueOrderBySortRankAsc()
            .stream()
            .map(Sector::getName)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .toList();
  }

  @Override
  public List<String> getAllPortfolioCountries() {
    return regionRepository.findByActiveTrueOrderBySortRankAsc()
            .stream()
            .map(Region::getName)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .toList();
  }

  @Override
  public List<String> getAllPortfolioOffices() {
    return officeRepository.findByActiveTrueOrderBySortRankAsc()
            .stream()
            .map(Office::getOfficeName)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .toList();
  }

  @Override
  public List<String> getAllPortfolioAfricinvestSectors() {
    return parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.AFRICINVEST_SECTOR)
            .stream()
            .map(Parameter::getValue)
            .filter(value -> value != null && !value.isBlank())
            .distinct()
            .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<String> getAllPortfolioDealNamesForModel() {
    DealPortfolioFilterDto filter = new DealPortfolioFilterDto();

    return getPortfolioDealsForModel(filter)
            .stream()
            .map(Deal::getDealName)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .toList();
  }

  private List<Deal> getPortfolioDealsForModel(@Nullable DealPortfolioFilterDto filter) {
    Specification<Deal> specification = buildPortfolioSpecificationForModel(filter);
    try {
      return dealRepository.findAll(specification).stream().toList();
    } catch (Exception e) {
      throw new DealSpecificationException("Failed to execute portfolio deal query using specifications.", e);
    }
  }

  private Specification<Deal> buildPortfolioSpecificationForModel(@Nullable DealPortfolioFilterDto filter) {
    if (filter == null) {
      filter = new DealPortfolioFilterDto();
    }

    String displayedFollowOn = "false";
    String portfolioType = "all";

    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC");

    return Specification.where(
            new EntitySpecification<>(
                    portfolioSpecificationProvider.getInPortfolioDealSpecification(
                            filter, displayedFollowOn, portfolioType, specificationConfig),
                    specificationConfig));
  }


  @Override
  @Transactional(readOnly = true)
  public List<String> getAllPortfolioDealNamesSystemWide() {
    List<Status> portfolioStatuses = workflowService.getAllPortfolioAndExitedStatus();
    List<String> statusLabels = portfolioStatuses.stream()
            .map(Status::getLabel)
            .toList();

    return dealRepository.findAllInPortfolioEagerByStatuses(statusLabels)
            .stream()
            .map(Deal::getDealName)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<PortfolioPerformanceMetricsDto> getPortfolioPerformanceKpisSystemWide(Deal deal) {
    if (deal == null) return List.of();
    try {
      java.util.Collection<DealPortfolioWithPerformanceSimulationDto> results =
          fundPortfolioService.calculateDealPortfolio(List.of(deal), 1, new Date(), d -> {
            DealPortfolioWithPerformanceSimulationDto dto = new DealPortfolioWithPerformanceSimulationDto();
            dto.setId(d.getId());
            return dto;
          }).getResults();
      if (results == null) return List.of();
      return results.stream()
          .filter(d -> d.getId().equals(deal.getId()))
          .map(d -> portfolioMapper.portfolioPerformanceSimulationToPortfolioPerformanceMetricsDto(
              d.getPortfolioSimulation()))
          .toList();
    } catch (Exception e) {
      log.warn("[Portfolio] getPortfolioPerformanceKpisSystemWide failed for deal id={} — {}", deal.getId(), e.getMessage());
      return List.of();
    }
  }

  @Override
  @Transactional(readOnly = true)
  public List<ESGActionPlanDto> getPortfolioDealValueCreationPlanSystemWide(Deal deal) {
    if (deal == null || deal.getCompany() == null) return List.of();
    try {
      return actionPlanRepository.findByCompanyId(deal.getCompany().getId())
          .stream()
          .map(companyMapper::esgActionPlanToESGActionPlanDto)
          .toList();
    } catch (Exception e) {
      log.warn("[Portfolio] getPortfolioDealValueCreationPlanSystemWide failed for deal id={} — {}", deal.getId(), e.getMessage());
      return List.of();
    }
  }

  @Override
  @Transactional
  public Long countPortfolioByInvestorAndFund(Long investorId, Long fundId) {
    return dealRepository.countPortfolioByInvestorAndFund(
        workflowService.getAllPortfolioAndExitedStatus(),
        investorId, fundId);
  }

  @Override
  @Transactional
  public List<DealPortfolioWithPerformanceSimulationDto> findPortfolioByFilterWithMetrics(
      DealPortfolioFilterDto filter, int lfcy, Date calculationDate) {
    if (filter == null) {
      filter = new DealPortfolioFilterDto();
    }
    if (calculationDate == null) {
      calculationDate = new Date();
    }

    try {
      SpecificationConfig specificationConfig = new SpecificationConfig("creationDate", "DESC", "", "");
      ResultListWrapper<DealPortfolioWithPerformanceSimulationDto> resultPage = fundPortfolioService.getDealPortfolioPage(
          filter,
          PageRequest.of(0, 1000),
          specificationConfig,
          lfcy,
          calculationDate,
          "false",
          "all"
      );

      return resultPage != null && resultPage.getResults() != null ? new ArrayList<>(resultPage.getResults()) : new ArrayList<>();
    } catch (IllegalStatementException e) {
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional
  public DocumentDto getDealDisbursementSheet(Long dealId, DisbursementSheetAttachement attachement)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    String uniqueName = FileUtils.generateUniqueFileName();
    String filePath = uploadPath + uniqueName + ".pdf";
    if (deal != null) {
      PdfWriter writer;
      SimpleDateFormat formatNowYear = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_DASHED);
      NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);

      List<PdfParagraph> parags = new ArrayList<PdfParagraph>();
      try {
        // Fonts and Colors
        PdfFont font;
        ClassLoader classLoader = getClass().getClassLoader();
        File file = new File(classLoader.getResource("resources/fonts/calibri.ttf").getFile());

        font = PdfFontFactory.createFont(file.getPath());
        Color lightGrey = new DeviceRgb(LIGHT_GREY_RED_COMPONENT, LIGHT_GREY_GREEN_COMPONENT, LIGHT_GREY_BLUE_COMPONENT);

        // Creating File
        writer = new PdfWriter(filePath);
        PdfDocument pdfDoc = new PdfDocument(writer);
        pdfDoc.addNewPage();

        Date date = new Date();
        String todayDate = formatNowYear.format(date);
        LinkedHashMap<String, Object> paragraphMap = getDisbursementSheetParagraphMap(attachement, todayDate, deal, numberFormat, date);

        parags = pdfGeneratorService.createPdfParagraphs(paragraphMap);

        LinkedHashMap<String, Object> phaseHistoryMap = getPhaseHistoryMap(deal, formatNowYear);
        Table phaseHistoryTable = pdfGeneratorService.createPdfTable(phaseHistoryMap,
            "phaseHistory");

        LinkedHashMap<String, Object> icApprovalMap = getIcApprovalMap(numberFormat, deal);
        Table icApprovalTable = pdfGeneratorService.createPdfTable(icApprovalMap, "icApproval");

        float[] tableColumnWidth = {COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_NARROW, COLUMN_WIDTH_MEDIUM, COLUMN_WIDTH_NARROW};
        Table dealTeamTable = new Table(tableColumnWidth);
        float[] columnWidth = {COLUMN_WIDTH_SLIT_NARROW, COLUMN_WIDTH_EXTRA_WIDE};
        Table dealTeamOfficersTable = new Table(columnWidth);

        if (deal.getTeam() != null) {
          LinkedHashMap<String, Object> dreamTeamMap = getDealTeamMap(deal);

          dealTeamTable = pdfGeneratorService.createPdfTable(dreamTeamMap, "dealTeam");

          PdfCell dtc5 = new PdfCell("Investment Officers", TextAlignment.LEFT, lightGrey, font,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT),
              0);
          dealTeamOfficersTable.addCell(dtc5);

          String officers = "";
          for (AIUser user : deal.getTeam().getInvestmentOfficers()) {
            officers += user.constructFullName() + ", ";
          }
          int lastCommaIndex = officers.lastIndexOf(", ");
          officers = officers.substring(0, (lastCommaIndex > -1 ? lastCommaIndex : 0));
          PdfCell dtc6 = new PdfCell(officers, TextAlignment.RIGHT, lightGrey, null,
              new DeviceRgb(BLACK_COMPONENT, BLACK_COMPONENT, BLACK_COMPONENT),
              FONT_SIZE_NORMAL);
          dealTeamOfficersTable.addCell(dtc6);

        }

        File fileImg = new File(
            classLoader.getResource("resources/img/africinvest_logo_black.png").getFile());
        String imageFile = fileImg.getPath();
        ImageData data = ImageDataFactory.create(imageFile);
        Image img = new Image(data);
        img.setWidth(DEFAULT_IMAGE_WIDTH);
        /***************************/

        // constructing file
        generateDisbursementSheetDocument(pdfDoc, img, parags, phaseHistoryTable, icApprovalTable, dealTeamTable, dealTeamOfficersTable);
      } catch (FileNotFoundException e1) {
        // TODO Auto-generated catch block
      } catch (IOException e) {
        // TODO Auto-generated catch block
      }
      Document documentToSave = new Document("DisbursementSheet.pdf", uniqueName + ".pdf",
          filePath);
      DocumentDto documentDto = documentMapper.documentToDocumentDto(
          documentRepository.save(documentToSave));
      return documentDto;
    } else {
      throw new DealNotFoundException();
    }

  }

  public void generateDisbursementSheetDocument(PdfDocument pdfDoc, Image img, List<PdfParagraph> parags, Table phaseHistoryTable,
      Table icApprovalTable,
      Table dealTeamTable, Table dealTeamOfficersTable) {
    com.itextpdf.layout.Document document = new com.itextpdf.layout.Document(pdfDoc);
    document.setCharacterSpacing(CHARACTER_SPACING_DEFAULT);
    document.add(img);
    for (PdfParagraph parag : parags) {
      document.add(parag);
      if (parags.indexOf(parag) == INSERT_PHASE_HISTORY_INDEX) {
        document.add(phaseHistoryTable);
      }
      if (parags.indexOf(parag) == INSERT_IC_APPROVAL_INDEX) {
        document.add(icApprovalTable);
      }
      if (parags.indexOf(parag) == INSERT_DEAL_TEAM_TABLES_INDEX) {
        document.add(dealTeamTable);
        document.add(dealTeamOfficersTable);
      }
    }
    document.close();
  }

  public LinkedHashMap<String, Object> getDealTeamMap(Deal deal) {
    LinkedHashMap<String, Object> dreamTeamMap = new LinkedHashMap<>();
    dreamTeamMap.put("Executive Manager",
        deal.getTeam().getExecutiveManager().constructFullName());
    dreamTeamMap.put("Team Lead", deal.getTeam().getTeamLead().constructFullName());
    dreamTeamMap.put("Legal Officer", deal.getTeam().getLegalOfficer().constructFullName());
    dreamTeamMap.put("ESG Officer", deal.getTeam().getEsgOfficer().constructFullName());
    dreamTeamMap.put("Compliance Officer",
        deal.getTeam().getComplianceOfficer().constructFullName());
    dreamTeamMap.put("Fund Officer", deal.getTeam().getFundOfficer().constructFullName());
    return dreamTeamMap;
  }

  public LinkedHashMap<String, Object> getIcApprovalMap(NumberFormat numberFormat, Deal deal) {
    LinkedHashMap<String, Object> icApprovalMap = new LinkedHashMap<>();
    icApprovalMap.put("Equity(In K'LCY)", numberFormat.format(deal.getEqLcy()));
    icApprovalMap.put("Equity(In K'EUR)", numberFormat.format(deal.getEqFcy()));
    icApprovalMap.put("Quasi-Equity", numberFormat.format(deal.getQuasiEqLcy()));
    icApprovalMap.put("Quasi-Equity ", numberFormat.format(deal.getQuasiEqFcy()));
    Double totalLcy = deal.getEqLcy() + deal.getQuasiEqLcy();
    icApprovalMap.put("Total(In K'LCY)", numberFormat.format(totalLcy));
    Double totalFcy = deal.getEqFcy() + deal.getQuasiEqFcy();
    icApprovalMap.put("Total(In K'EUR)", numberFormat.format(totalFcy));
    return icApprovalMap;
  }

  public LinkedHashMap<String, Object> getPhaseHistoryMap(Deal deal, SimpleDateFormat formatNowYear) {
    List<DealStatusEnum> dealStatusArray = new ArrayList<>();
    dealStatusArray.add(DealStatusEnum.IDENTIFIED);
    dealStatusArray.add(DealStatusEnum.SCREENING_COMMITTEE);
    dealStatusArray.add(DealStatusEnum.TERM_SHEET);
    dealStatusArray.add(DealStatusEnum.DUE_DILIGENCE);
    dealStatusArray.add(DealStatusEnum.SIGNING);
    dealStatusArray.add(DealStatusEnum.IN_PORTFOLIO);

    LinkedHashMap<String, Object> phaseHistoryMap = new LinkedHashMap<>();
    phaseHistoryMap.put("Identified", null);
    phaseHistoryMap.put("Screening Committee", null);
    phaseHistoryMap.put("Term Sheet", null);
    phaseHistoryMap.put("Due Diligence", null);
    phaseHistoryMap.put("Signing", null);
    phaseHistoryMap.put("In Portfolio", null);

    for (DealStatusEnum statusEnum : dealStatusArray) {
      Date historyDate = deal.getProcess().getHistory().get(statusEnum);
      String dateHistory = "";
      if (historyDate == null) {
        dateHistory = "-";
      } else {
        dateHistory = formatNowYear.format(historyDate);
      }
      phaseHistoryMap.put("date " + dealStatusArray.indexOf(statusEnum), dateHistory);
    }
    return phaseHistoryMap;
  }

  public LinkedHashMap<String, Object> getDisbursementSheetParagraphMap(DisbursementSheetAttachement attachement, String todayDate,
      Deal deal, NumberFormat numberFormat, Date date) {
    LinkedHashMap<String, Object> paragraphMap = new LinkedHashMap<>();
    paragraphMap.put("Disbursement Sheet", null);
    paragraphMap.put("Date: " + todayDate, null);
    paragraphMap.put("1. Company Name: ", deal.getCompany().getShortName());
    paragraphMap.put("2. Investing Entity: ",
        deal.getFirstInvestment().getInvestmentEntity() != null
            ? deal.getFirstInvestment().getInvestmentEntity().getShortName()
            : " ");
    paragraphMap.put("3. Country: ",
        (locationMapper.locationToLocationDto(deal.getCompany().getFullAddress().getCountry())).getName());
    paragraphMap.put(
        " Deal Status on the IT system: " + deal.getProcess().getCurrentStatus().getName()
            .name(),
        null);
    paragraphMap.put("4. Amount being disbursed now: ",
        numberFormat.format(attachement.getAmount()) + " " + attachement.getCurrency()
            .getName());
    paragraphMap.put("5. Use of funds: ", null);

    org.jsoup.nodes.Document doc = Jsoup.parse(attachement.getUseOfFund());
    paragraphMap.put("Use of funds Parag", doc.text().replaceAll(RegexConstants.NEWLINE, ""));

    Double totalInvested = 0d;
    Company dealCompany = deal.getCompany();
    Fund dealFund = deal.getFirstInvestment().getInvestmentEntity();
    if (dealFund != null) {
      List<FundCashflow> cashflows = fundCashflowRepo.findByFundIdAndCompanyId(dealFund.getId(),
          dealCompany.getId());
      for (FundCashflow cashflow : cashflows) {
        if (cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.INVESTMENT)
            && cashflow.getDate().getTime() < date.getTime()) {
          totalInvested += cashflow.getAmountInFcy();
        }
      }
    }
    paragraphMap.put("6. Already disbursed in the company: ",
        (dealFund != null ? dealFund.getCurrency().getName() : "") + " "
            + numberFormat.format(totalInvested));

    paragraphMap.put("7. Phase History: ", null);
    paragraphMap.put("8. Reminder of the IC approval: ", null);
    paragraphMap.put("Description of the approved transaction: ", null);
    org.jsoup.nodes.Document docDescription = Jsoup.parse(
        deal.getDescriptionApprovedTransaction());
    paragraphMap.put("Approved transaction date", docDescription.text().replaceAll(RegexConstants.NEWLINE, ""));
    paragraphMap.put("9. Deal Team: ", null);
    return paragraphMap;
  }

  @Override
  public boolean hasAnyFilter(
          List<String> sectors,
          List<String> countries,
          List<String> offices,
          List<String> africinvestSectors,
          String startInvestDate,
          String endInvestDate,
          String startExitDate,
          String endExitDate) {
    return (sectors != null && !sectors.isEmpty()) ||
           (countries != null && !countries.isEmpty()) ||
           (offices != null && !offices.isEmpty()) ||
           (africinvestSectors != null && !africinvestSectors.isEmpty()) ||
           (startInvestDate != null && !startInvestDate.isBlank()) ||
           (endInvestDate != null && !endInvestDate.isBlank()) ||
           (startExitDate != null && !startExitDate.isBlank()) ||
           (endExitDate != null && !endExitDate.isBlank());
  }

  @Override
  public DealPortfolioFilterDto buildPortfolioFilter(
          List<String> sectors,
          List<String> countries,
          List<String> offices,
          List<String> africinvestSectors,
          String startInvestDate,
          String endInvestDate,
          String startExitDate,
          String endExitDate) {
    DealPortfolioFilterDto filter = new DealPortfolioFilterDto();

    if (offices != null && !offices.isEmpty()) {
      List<OfficeDto> officeDtos = new ArrayList<>();
      for (String officeName : offices) {
        List<Office> found = officeRepository.findByOfficeNameAndActiveTrue(officeName);
        if (!found.isEmpty()) {
          Office o = found.get(0);
          officeDtos.add(new OfficeDto(o.getId(), o.getOfficeName()));
        } else {
        }
      }
      if (officeDtos.isEmpty()) {
        return null;
      }
      filter.setOffices(officeDtos);
    }

    if (sectors != null && !sectors.isEmpty()) {
      List<SectorDto> sectorDtos = new ArrayList<>();
      for (String sectorName : sectors) {
        List<Sector> found = sectorRepository.findByNameAndActiveTrue(sectorName);
        if (!found.isEmpty()) {
          Sector s = found.get(0);
          SectorDto dto = new SectorDto();
          dto.setId(s.getId());
          dto.setName(s.getName());
          sectorDtos.add(dto);
        } else {
        }
      }
      if (sectorDtos.isEmpty()) {
        return null;
      }
      filter.setSector(sectorDtos);
    }

    if (countries != null && !countries.isEmpty()) {
      List<RegionDto> countryDtos = new ArrayList<>();
      List<Region> allRegions = regionRepository.findByActiveTrueOrderBySortRankAsc();
      for (String countryName : countries) {
        allRegions.stream()
                .filter(r -> r.getName().equalsIgnoreCase(countryName))
                .findFirst()
                .ifPresent(r -> {
                  RegionDto dto = new RegionDto();
                  dto.setId(r.getId());
                  dto.setName(r.getName());
                  countryDtos.add(dto);
                });
      }
      if (countryDtos.isEmpty()) {
        return null;
      }
      filter.setCountries(countryDtos);
    }

    if (africinvestSectors != null && !africinvestSectors.isEmpty()) {
      List<ParameterDto> paramDtos = new ArrayList<>();
      for (String paramName : africinvestSectors) {
        Parameter found = parameterRepository.findByTypeAndValueAndActiveTrue(
                ParameterTypeEnum.AFRICINVEST_SECTOR, paramName);
        if (found != null) {
          paramDtos.add(new ParameterDto(
                  found.getId(),
                  found.getType(),
                  found.getValue(),
                  found.isActive(),
                  found.getSortRank(),
                  found.isDefaultValue()));
        } else {
        }
      }
      if (paramDtos.isEmpty()) {
        return null;
      }
      filter.setAfricinvestSector(paramDtos);
    }

    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    dateFormat.setLenient(false);
    if (startInvestDate != null && !startInvestDate.isBlank()) {
      try { filter.setStartInvestDate(dateFormat.parse(startInvestDate)); }
      catch (ParseException e) { }
    }
    if (endInvestDate != null && !endInvestDate.isBlank()) {
      try { filter.setEndInvestDate(dateFormat.parse(endInvestDate)); }
      catch (ParseException e) { }
    }
    if (startExitDate != null && !startExitDate.isBlank()) {
      try { filter.setStartExitDate(dateFormat.parse(startExitDate)); }
      catch (ParseException e) { }
    }
    if (endExitDate != null && !endExitDate.isBlank()) {
      try { filter.setEndExitDate(dateFormat.parse(endExitDate)); }
      catch (ParseException e) { }
    }

    return filter;
  }

  /**
   * Since Deal.name is not the same as Deal.getDealName(), this searches all portfolio deals
   * and matches by getDealName() equality.
   */
  @Override
  @Transactional(readOnly = true)
  public Deal resolvePortfolioDealByName(String portfolioDealName) {
    return resolveDealByDealName(portfolioDealName);
  }

  private Deal resolveDealByDealName(String dealName) {
    if (dealName == null) {
      return null;
    }
    
    try {
      List<Deal> allDeals = dealRepository.findAll();
      
      // Try exact match first
      Deal found = allDeals.stream()
          .filter(d -> dealName.equals(d.getDealName()))
          .findFirst()
          .orElse(null);
      
      if (found != null) {
        return found;
      }
      
      // Try with space → underscore normalization
      String normalizedName = dealName.replace(" ", "_");
      
      found = allDeals.stream()
          .filter(d -> normalizedName.equals(d.getDealName()))
          .findFirst()
          .orElse(null);
      
      if (found != null) {
        return found;
      }
      
      // Try with accent-insensitive comparison
      String accentInsensitiveName = removeDiacritics(normalizedName);
      
      found = allDeals.stream()
          .filter(d -> {
            String dbDealNameClean = removeDiacritics(d.getDealName().trim());
            return accentInsensitiveName.equals(dbDealNameClean);
          })
          .findFirst()
          .orElse(null);
      
      if (found != null) {
        return found;
      }
      
      // Try matching against getDealShortName() format (company.shortName + fund.shortName)
      found = allDeals.stream()
          .filter(d -> {
            String dbShortName = removeDiacritics(d.getDealShortName() != null ? d.getDealShortName().trim() : "");
            dbShortName = dbShortName.replace(" ", "_");
            return accentInsensitiveName.equals(dbShortName);
          })
          .findFirst()
          .orElse(null);

      if (found != null) {
        return found;
      }

      // Case-insensitive fallback against getDealName()
      String lowerInput = dealName.toLowerCase(Locale.ROOT);
      found = allDeals.stream()
          .filter(d -> d.getDealName() != null && d.getDealName().toLowerCase(Locale.ROOT).equals(lowerInput))
          .findFirst()
          .orElse(null);

      if (found != null) {
        return found;
      }

      // Case-insensitive fallback against getDealShortName()
      found = allDeals.stream()
          .filter(d -> d.getDealShortName() != null && d.getDealShortName().toLowerCase(Locale.ROOT).equals(lowerInput))
          .findFirst()
          .orElse(null);

      if (found != null) {
        return found;
      }

      return null;
    } catch (Exception e) {
      return null;
    }
  }

  /**
   * Remove diacritical marks (accents) from a string for accent-insensitive comparison.
   * Example: "Alzà" → "Alza", "Corse" → "Corse"
   */
  private String removeDiacritics(String text) {
    if (text == null) return null;
    return java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
  }

  @Override
  public boolean isActivePortfolioDeal(Deal deal) {
    if (deal == null || deal.getDynamicLifeCycle() == null) return false;
    try {
      if (deal.getDynamicLifeCycle().getWorkflowInstance() == null) return false;
      if (deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus() == null) return false;
      return "In Portfolio".equals(deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel());
    } catch (Exception e) {
      return false;
    }
  }

  private Long getFirstFundId(Deal deal) {
    if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
      return deal.getFirstInvestment().getInvestmentEntity().getId();
    }
    return null;
  }

  @Override
  @Transactional
  public List<PortfolioTransactionSlimDto> getDealPortfolioTransactions(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }
    
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }
    
    if (!isActivePortfolioDeal(deal)) {
      return new ArrayList<>();
    }
    
    if (deal.getCompany() == null) {
      return new ArrayList<>();
    }
    
    Long fundId = getFirstFundId(deal);
    if (fundId == null) {
      return new ArrayList<>();
    }
    
    List<FundCashflow> cashflows = fundCashflowRepo.findCashflowByFundIdAndCompanyId(fundId, deal.getCompany().getId());
    
    if (cashflows == null || cashflows.isEmpty()) {
      return new ArrayList<>();
    }
    
    List<PortfolioTransactionSlimDto> result = portfolioMapper.fundCashflowsToPortfolioTransactionSlimDtos(cashflows);
    return result;
  }

  @Override
  @Transactional
  public List<PortfolioLoanSlimDto> getDealPortfolioLoans(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }
    
    if (!isActivePortfolioDeal(deal)) {
      return new ArrayList<>();
    }
    
    List<Loan> loans = loanRepository.findByDealId(deal.getId());
    
    if (loans == null || loans.isEmpty()) {
      return new ArrayList<>();
    }
    List<PortfolioLoanSlimDto> result = portfolioMapper.loansToPortfolioLoanSlimDtos(loans);
    for (int i = 0; i < result.size(); i++) {
      result.get(i).setEvaluate(i + 1);
    }
    return result;
  }

  @Override
  @Transactional
  public PortfolioPositionSlimDto getDealPortfolioPosition(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return null;
    }

    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return null;
    }

    if (!isActivePortfolioDeal(deal)) {
      return null;
    }

    java.util.Optional<FundCashflow> lastCashflow = fundCashflowRepo.findFundCashflowByDeal_IdOrderByDateDesc(deal.getId());
    if (!lastCashflow.isPresent()) {
      return null;
    }

    Position position = positionRepository.findById(lastCashflow.get().getId()).orElse(null);
    if (position == null) {
      return null;
    }

    return portfolioMapper.positionToPortfolioPositionSlimDto(position);
  }

  @Override
  @Transactional
  public List<PortfolioTransactionSlimDto> getDealPortfolioValuation(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }

    
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }
    
    if (!isActivePortfolioDeal(deal)) {
      String status = deal.getDynamicLifeCycle() != null && deal.getDynamicLifeCycle().getWorkflowInstance() != null 
        && deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus() != null
        ? deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel() : "unknown";
      return new ArrayList<>();
    }
    
    if (deal.getCompany() == null) {
      return new ArrayList<>();
    }
    
    Long fundId = getFirstFundId(deal);
    if (fundId == null) {
      return new ArrayList<>();
    }
    String fundName = deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null
      ? deal.getFirstInvestment().getInvestmentEntity().getName() : "unknown";
    
    List<FundCashflow> cashflows = fundCashflowRepo.findCashflowByFundIdAndCompanyId(fundId, deal.getCompany().getId());
    
    if (cashflows == null) {
      return new ArrayList<>();
    }
    
    if (cashflows.isEmpty()) {
      return new ArrayList<>();
    }
    
    List<FundCashflow> valuations = cashflows.stream()
        .filter(cf -> cf.getTransactionNature() != null
            && CashflowTypeEnum.VALUATION.equals(cf.getTransactionNature().getType()))
        .collect(Collectors.toList());
    

    
    List<PortfolioTransactionSlimDto> result = portfolioMapper.fundCashflowsToPortfolioTransactionSlimDtos(valuations);
    
    // ENRICH: Use sector from Deal.company.companyGroupIndustry (GICSDto.name)
    if (!result.isEmpty() && deal.getCompany() != null && deal.getCompany().getCompanyGroupIndustry() != null 
        && !deal.getCompany().getCompanyGroupIndustry().isEmpty()) {
      String sectorName = deal.getCompany().getCompanyGroupIndustry().get(0).toGICSDto().getName();
      if (sectorName != null && !sectorName.isBlank()) {
        result.forEach(dto -> dto.setSector(sectorName.trim()));
      }
    }
    
    // SANITIZE: Replace null strings with empty strings for clean output
    result.forEach(dto -> {
      if ("null".equals(dto.getSubFund())) dto.setSubFund("");
      if ("null".equals(dto.getCommittee())) dto.setCommittee("");
      if ("null".equals(dto.getInvestmentScope())) dto.setInvestmentScope("");
      if ("null".equals(dto.getDescription())) dto.setDescription("");
      if (dto.getSector() == null || "null".equals(dto.getSector())) dto.setSector("");
    });
    
    return result;
  }

  // ─── Portfolio section tools (same services as DealTool, using resolveDealByDealName) ───

  @Override
  public List<TeamMemberModelDTO> getPortfolioDealTeam(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    return teamWorkflowService.getDynamicDealTeamModelByDeal(deal.getId(), null);
  }

  @Override
  public List<ProcessInstanceSummaryModelDTO> getPortfolioDealProcesses(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    List<ProcessInstanceSummaryModelDTO> result = new ArrayList<>();
    result.addAll(dealProcessInstanceService.getProcessInstanceListModelByDealId(deal.getId(), null, null));
    return result;
  }

  @Override
  public List<FeesModelDTO> getPortfolioDealFees(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    FeesFilterDto filter = new FeesFilterDto();
    filter.setDealId(deal.getId());
    ResultListWrapper<FeesModelDTO> fees = feesService.getFeesPageModel(
        filter, PageRequest.of(0, 200),
        new SpecificationConfig("creationDate", "DESC", "", ""), 0);
    return fees != null && fees.getResults() != null ? new ArrayList<>(fees.getResults()) : List.of();
  }

  @Override
  public List<InstrumentModelDTO> getPortfolioDealInstruments(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    Long companyId = companyDealService.getDealCompanyId(deal.getId());
    return instrumentInfoService.getInstrumentInfoModelList(
        companyId, new SpecificationConfig("id", "DESC", "", ""));
  }

  @Override
  public List<CommitteeMeetingModelDTO> getPortfolioDealCommittee(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    List<CommitteeMeeting> meetings = committeeMeetingRepository.findAllByDealId(deal.getId());
    if (meetings == null) return List.of();
    return committeeMapper.committeeMeetingListToCommitteeMeetingModelDtoList(meetings);
  }

  @Override
  public FicheESGModelDTO getPortfolioDealEsg(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return null;
    try {
      FicheESG ficheESG = deal.getCompany().getFicheESG();
      if (ficheESG == null) return null;
      return ficheESGMapper.toFicheESGModelDto(ficheESG, deal);
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public List<FollowUpSummaryModelDTO> getPortfolioDealFollowUps(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    Long companyId = companyDealService.getDealCompanyId(deal.getId());
    ResultListWrapper<FollowUpDto> result = followUpService.getFollowUpPage(
        companyId, null,
        new SpecificationConfig("id", "DESC", "", ""),
        PageRequest.of(0, 200));
    if (result == null || result.getResults() == null) return List.of();
    List<FollowUp> followUps = result.getResults().stream()
        .map(followUpMapper::followUpDtoToFollowUp)
        .collect(Collectors.toList());
    return followUpMapper.FollowUpListToFollowUpSummaryModelListDto(followUps);
  }

  @Override
  public List<BriefChecklistInstanceDto> getPortfolioDealChecklists(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    try {
      Long workflowInstanceId = deal.getDynamicLifeCycle().getWorkflowInstance().getId();
      List<BriefChecklistInstanceDto> checklists = checklistInstanceService
          .getBriefChecklistInstanceListByWorkflowInstance(workflowInstanceId);
      if (checklists == null) return List.of();
      return customChecklistMapper.briefChecklistInstanceDtoListToBriefChecklistInstanceDtoNoIdList(checklists);
    } catch (Exception e) {
      return List.of();
    }
  }

  @Override
  public List<PostDto> getPortfolioDealForumPosts(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
    specificationConfig.setSearchFields(java.util.Arrays.asList("content", "title"));
    Specification<Post> specification = Specification.where(
        new EntitySpecification<>(new PostSpecification(deal.getId(), null), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getPostSpecification());
    List<Post> posts = postRepository.findAll(specification);
    return postMapper.postListToPostDtoList(posts);
  }

  @Override
  public List<ESGActionPlanDto> getPortfolioDealValueCreationPlan(String dealName, String category) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return List.of();
    ESGActionPlanFilterDto filter = new ESGActionPlanFilterDto();
    filter.setDealId(deal.getId());
    if ("ESG".equalsIgnoreCase(category)) {
      filter.setPlanCategoryEnumType(List.of(ActionPlanCategoryEnum.ESG));
    } else {
      filter.setPlanCategoryEnumType(List.of(ActionPlanCategoryEnum.ESG, ActionPlanCategoryEnum.OTHER));
    }
    ResultListWrapper<ESGActionPlanDto> wrapper = esgActionPlanService.getActionPlanPage(
        filter, PageRequest.of(0, 200),
        new SpecificationConfig("id", "DESC", "", ""), null);
    if (wrapper == null || wrapper.getResults() == null) return List.of();

    if (wrapper == null || wrapper.getResults() == null) return List.of();

    return wrapper.getResults()
            .stream()
            .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public List<PortfolioReceivableSlimDto> getDealPortfolioReceivables(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }

    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }

    if (!isActivePortfolioDeal(deal)) {
      return new ArrayList<>();
    }

    Long fundId = getFirstFundId(deal);
    if (fundId == null) {
      return new ArrayList<>();
    }

    try {
      // Query receivables by dealId AND fundId - the correct relationship (company field is deprecated)
      List<Receivable> receivables = receivableRepository.findByDealIdAndFundId(deal.getId(), fundId);

      List<PortfolioReceivableSlimDto> result = new ArrayList<>();
      if (receivables != null && !receivables.isEmpty()) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        result = receivables.stream()
          .map(receivable -> PortfolioReceivableSlimDto.builder()
            .payer(receivable.getPayer() != null && receivable.getPayer().getSummary() != null 
              ? receivable.getPayer().getSummary().getName() 
              : "N/A")
            .beneficiary(receivable.getBeneficiary() != null && receivable.getBeneficiary().getSummary() != null
              ? receivable.getBeneficiary().getSummary().getName()
              : "N/A")
            .type(receivable.getType() != null ? receivable.getType().getValue() : "N/A")
            .currency(receivable.getCurrency() != null ? receivable.getCurrency().getName() : "N/A")
            .amount(receivable.getAmount())
            .validated(receivable.getValidated())
            .paid(receivable.getPaid())
            .invoiceDate(receivable.getInvoiceDate() != null 
              ? dateFormat.format(receivable.getInvoiceDate())
              : "N/A")
            .paymentDate(receivable.getPaymentDate() != null && Boolean.TRUE.equals(receivable.getPaid())
              ? dateFormat.format(receivable.getPaymentDate())
              : "Pending")
            .description(receivable.getDescription() != null ? receivable.getDescription() : "")
            .build())
          .collect(Collectors.toList());
      }

      return result;
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  @Override
  @Transactional
  public List<PortfolioReminderSlimDto> getDealPortfolioReminders(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }

    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }

    if (!isActivePortfolioDeal(deal)) {
      return new ArrayList<>();
    }

    try {
      SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
      
      // Query alerts related to this deal's company
      List<Alert> alerts = new ArrayList<>();
      if (deal.getCompany() != null) {
        alerts = alertRepository.findAll().stream()
          .filter(alert -> alert.getRelatedTo() != null && alert.getRelatedTo().contains(deal.getCompany()))
          .collect(Collectors.toList());
      }

      List<PortfolioReminderSlimDto> result = new ArrayList<>();
      if (!alerts.isEmpty()) {
        result = alerts.stream()
          .map(alert -> {
            String cleanDescription = "";
            if (alert.getDescription() != null && !alert.getDescription().isBlank()) {
              cleanDescription = Jsoup.parse(alert.getDescription()).text();
            }
            return PortfolioReminderSlimDto.builder()
              .type(alert.getType() != null ? alert.getType().getValue() : "N/A")
              .startDate(alert.getStartDate() != null ? dateFormat.format(alert.getStartDate()) : "N/A")
              .endDate(alert.getEndDate() != null ? dateFormat.format(alert.getEndDate()) : "N/A")
              .reminderBefore(alert.getReminderBefore())
              .description(cleanDescription)
              .build();
          })
          .collect(Collectors.toList());
      }

      return result;
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }

  @Transactional
  public List<PortfolioComplianceAlertSlimDto> getDealPortfolioComplianceAlerts(String dealName) {
    if (dealName == null || dealName.isBlank()) {
      return new ArrayList<>();
    }

    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) {
      return new ArrayList<>();
    }

    if (!isActivePortfolioDeal(deal)) {
      return new ArrayList<>();
    }

    try {
      // Query compliance alerts that target this deal
      List<com.africinvest.erp.domain.complianceAlert.ComplianceAlert> complianceAlerts = 
        complianceAlertRepository.findAll().stream()
          .filter(alert -> alert.isActive() && alert.getMonitoringTargets() != null && alert.getMonitoringTargets().contains(deal.getId()))
          .collect(Collectors.toList());

      List<PortfolioComplianceAlertSlimDto> result = new ArrayList<>();
      if (!complianceAlerts.isEmpty()) {
        result = complianceAlerts.stream()
          .map(alert -> {
            String assigneeNames = "N/A";
            if (alert.getAssignees() != null && !alert.getAssignees().isEmpty()) {
              assigneeNames = alert.getAssignees().stream()
                .map(assignee -> {
                  if (assignee.getAssignee() != null) {
                    // Get name from AfricinvestEntity summary if available
                    if (assignee.getAssignee().getSummary() != null) {
                      return assignee.getAssignee().getSummary().getName();
                    }
                  }
                  // Fallback to assignee name field
                  return assignee.getName() != null ? assignee.getName() : "N/A";
                })
                .collect(Collectors.joining(", "));
            }
            
            String ruleLabel = "N/A";
            if (alert.getRule() != null && alert.getRule().getLabel() != null) {
              ruleLabel = alert.getRule().getLabel();
            }
            
            String scope = "Deal";
            if (alert.getRule() != null && alert.getRule().getScope() != null && alert.getRule().getScope().getName() != null) {
              scope = alert.getRule().getScope().getName();
            }

            return PortfolioComplianceAlertSlimDto.builder()
              .name(alert.getName() != null ? alert.getName() : "N/A")
              .scope(scope)
              .ruleOfActivation(ruleLabel)
              .assignees(assigneeNames)
              .description(alert.getDescription() != null ? alert.getDescription() : "N/A")
              .severity(alert.getAlertSeverity() != null ? alert.getAlertSeverity().toString() : "N/A")
              .build();
          })
          .collect(Collectors.toList());
      }

      return result;
    } catch (Exception e) {
      return new ArrayList<>();
    }
  }


  @Override
  public PortfolioStatusDto getPortfolioDealStatus(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null) return null;

    String status = "Unknown";
    if (deal.getDynamicLifeCycle() != null &&
        deal.getDynamicLifeCycle().getWorkflowInstance() != null &&
        deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus() != null) {
      status = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel();
    }

    String companyStatus = "Unknown";
    if (deal.getCompany() != null && deal.getCompany().getDynamicCompanyStatus() != null) {
      companyStatus = deal.getCompany().getDynamicCompanyStatus().name();
    }

    return PortfolioStatusDto.builder()
        .dealName(deal.getName())
        .status(status)
        .companyStatus(companyStatus)
        .isActivePortfolio(isActivePortfolioDeal(deal))
        .build();
  }

  // ─────────────────────────────────────────────────────────────
  // PROFILE SECTION METHODS (mirrors DealTool, using resolveDealByDealName)
  // ─────────────────────────────────────────────────────────────

  public EntityResponseModelDTO<Deal, CompanyOverviewData> getPortfolioDealCompanyOverview(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return null;
    try {
      Authentication auth = SecurityContextHolder.getContext().getAuthentication();
      Principal principal = auth::getName;
      DealCompanyOverviewDto overview = companyDealService.getDealCompanyOverview(deal.getId(), null, principal);
      OverviewCompanyProfileDto profile = companyDealService.getDealCompanyOverviewCompanyProfile(deal.getId(), null, principal);

      return new EntityResponseModelDTO<>(deal, new CompanyOverviewData(overview, profile));
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public List<ActivityDealModelDTO> getPortfolioDealActivities(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return List.of();
    try {
      Long companyId = companyDealService.getDealCompanyId(deal.getId());
      ActivityFilterDto filter = new ActivityFilterDto();
      filter.setRelatedTo(List.of(new AfricinvestEntityDto(companyId, deal.getName(), AfricinvestEntityEnumType.COMPANY)));
      List<Activity> activities = activityService.getRawActivities(filter);
      if (activities == null) return List.of();
      return activityMapper.activitiesToActivityModelDtoList(activities);
    } catch (Exception e) {
      return List.of();
    }
  }


  @Override
  public List<MeetingModelDTO> getPortfolioDealMeetings(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return List.of();
    try {
      List<MeetingModelDTO> meetings = companyMeetingService.getCompanyMeetingsModel(deal.getId());
      return meetings != null ? meetings : List.of();
    } catch (Exception e) {
      return List.of();
    }
  }

  @Override
  @Transactional
  public List<StakeholdersByRoleModelDTO> getPortfolioDealStakeholders(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return Collections.emptyList();

    try {
      List<Stakeholder> stakeholders = deal.getStakeholders();
      if (stakeholders == null || stakeholders.isEmpty()) return Collections.emptyList();

      Map<String, List<StakeholderModelDTO>> groupedByRole = stakeholders.stream()
              .map(s -> dealStakeholderMapper.stakeholderToStakeholderModelDto(s))
              .collect(Collectors.groupingBy(dto ->
                  dto.getRole() != null ? dto.getRole() : "UNKNOWN"
              ));

      return groupedByRole.entrySet().stream()
              .map(entry -> {
                StakeholdersByRoleModelDTO dto = new StakeholdersByRoleModelDTO();
                dto.setRole(entry.getKey());
                dto.setStakeholders(entry.getValue());
                return dto;
              })
              .collect(Collectors.toList());

    } catch (Exception e) {
      return Collections.emptyList();
    }
  }

  @Override
  public RelatedDealsDto getPortfolioDealRelatedDeals(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return null;
    try {
      return companyDealService.getRelatedDeals(deal.getId());
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public GovernanceViewModelDTO getPortfolioDealGovernance(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return null;
    try {
      Company company = companyService.findCompanyByEntityIdAndRevisionId(true, deal.getId(), null);
      if (company == null) return null;
      return companyMapper.companyToGovernanceViewModelDto(company);
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
  public List<DocumentModelDTO> getPortfolioDealShareholderDocuments(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) {
      return List.of();
    }

    try {
      Company company = deal.getCompany();
      if (company == null) {
        return List.of();
      }

      // Strategy 1: Cap table documents (company.capitalization.documents)
      List<Document> shareholdingDocs = null;
      if (company.getCapitalization() != null) {
        shareholdingDocs = company.getCapitalization().getDocuments();
      }

      // Strategy 2: by shareholdingCompany
      if (shareholdingDocs == null || shareholdingDocs.isEmpty()) {
        shareholdingDocs = documentRepository.findByShareholdingCompany(company);
      }

      // Strategy 3: documents directly linked to the deal
      if (shareholdingDocs == null || shareholdingDocs.isEmpty()) {
        shareholdingDocs = documentRepository.findByDeal(deal);
      }

      if (shareholdingDocs == null || shareholdingDocs.isEmpty()) {
        return List.of();
      }

      return documentMapper.documentListToDocumentModelDtoList(shareholdingDocs);
    } catch (Exception e) {
      return List.of();
    }
  }

  @Override
  public EntityResponseModelDTO<Deal, ShareholdingModelDTO> getPortfolioDealShareholding(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return null;
    try {
      Company company = deal.getCompany();
      if (company == null) return null;

      ShareholdingStatsModelDTO stats = null;
      if (company.getShareholdingStats() != null) {
        stats = companyMapper.shareholdingStatsToShareholdingStatsModelDTO(company.getShareholdingStats());
      }

      List<ShareholderModelDTO> shareholders = company.getShareholdings() != null
              ? companyMapper.shareholdingsToShareholderModelDtoList(new ArrayList<>(company.getShareholdings()))
              : List.of();

      return new EntityResponseModelDTO<>(deal, new ShareholdingModelDTO(stats, shareholders));
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  public Set<CoInvestorModelDTO> getPortfolioDealCoInvestors(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return Set.of();
    try {
      return dealCoInvestorService.getCoInvestorsModelListByDeal(deal.getId(), null);
    } catch (Exception e) {
      return Set.of();
    }
  }

  @Override
  public EntityResponseModelDTO<Deal, PortfolioDealHistory> getPortfolioDealHistory(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return null;
    try {
      PortfolioDealHistory history = new PortfolioDealHistory(
              deal.getDynamicLifeCycle().getWorkflowInstance().getHistory(),
              deal.getDynamicLifeCycle().getWorkflowDefinition()
                      .getStatusGroup().getStatus().stream()
                      .map(Status::getLabel)
                      .collect(Collectors.toList())
      );
      return new EntityResponseModelDTO<>(deal, history);
    } catch (Exception e) {
      return null;
    }
  }

  @Override
  @Transactional
  public List<DocumentModelDTO> getPortfolioDealDocuments(String dealName, String documentType) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return List.of();
    try {
      boolean isEsg = "ESG".equalsIgnoreCase(documentType);
      List<Document> documents = deal.getCompany().getDocuments().stream()
              .filter(doc -> !isEsg || (doc.getDocumentSource() != null
                      && "ESG.DOCUMENTS".equals(doc.getDocumentSource().getSectionName())))
              .collect(Collectors.toList());
      return documentMapper.documentListToDocumentModelDtoList(documents);
    } catch (Exception e) {
      return List.of();
    }
  }

  @Override
  public List<com.africinvest.erp.agentic.model.portfolio.PortfolioDealAffiliateSimpleDto> getPortfolioDealAffiliates(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return List.of();
    try {
      List<AffiliateDto> affiliates = companyAffiliateService.getAffiliatesByEntity(deal.getId(), null, true);
      if (affiliates == null) return List.of();
      List<AffiliateModelDto> affiliateModels = affiliateMapper.affiiateDtoListToAffiliateModelDtoList(affiliates);
      return portfolioMapper.affiliateModelDtoListToPortfolioDealAffiliateSimpleDtoList(affiliateModels);
    } catch (Exception e) {
      return List.of();
    }
  }

  @Override
  public List<ActionModelDTO> getPortfolioDealActions(String dealName) {
    Deal deal = resolveDealByDealName(dealName);
    if (deal == null || !isActivePortfolioDeal(deal)) return List.of();
    try {
      List<Action> actions = companyActionService.getRawActionsByEntity(deal.getId(), true);
      if (actions == null) return List.of();
      return companyMapper.actionsToActionModelDtoList(actions);
    } catch (Exception e) {
      return List.of();
    }
  }

  // ==================== POSITION MAPPING HELPERS ====================
  // These methods are used by MapStruct to transform Position domain objects to PortfolioPositionSlimDto
  // They contain complex builder logic and MultiCurrencyAmount conversions that shouldn't live in MapStruct interface

  /**
   * Converts a Position domain object to a PortfolioPositionSlimDto with comprehensive metrics
   * covering commitment, subscription, payment, exit, and revenue calculations.
   *
   * @param position the Position domain object to transform (may be null)
   * @return PortfolioPositionSlimDto with all calculated metrics, or null if position is null
   */
  public PortfolioPositionSlimDto toPortfolioPositionSlimDto(Position position) {
    if (position == null) {
      return null;
    }

    return PortfolioPositionSlimDto.builder()
        // ── Commitment Metrics ──
        .softAmountCommitted(icDouble(position.getSoftAmountCommitted()))
        .hardAmountCommitted(icDouble(position.getHardAmountCommitted()))
        .amountCalled(icDouble(position.getAmountCalled()))
        .softCommittedVsAmountCalled(subtractIc(position.getSoftAmountCommitted(), position.getAmountCalled()))
        .hardCommittedVsAmountCalled(subtractIc(position.getHardAmountCommitted(), position.getAmountCalled()))

        // ── Share Subscription & Payment ──
        .totalValueOfSharesSubscribed(sumIc(position.getOutstandingTotalValueOfSharesSubscribed(), 
                                            position.getTotalValueOfSharesSubscribedVsTotalValueOfSharesPaid()))
        .totalValueOfSharesPaid(icDouble(position.getTotalAmountPaid()))
        .totalNominalValueOfSharesPaid(icDouble(position.getTotalNominalValueOfSharesPaid()))
        .totalPremiumValueOfSharesPaid(icDouble(position.getTotalPremiumValueOfSharesPaid()))

        // ── Exited Shares - Committed ──
        .totalValueOfSharesExitedCommitted(icDouble(position.getTotalValueOfSharesExitedCommitted()))
        .totalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod(
            icDouble(position.getTotalCapitalGainOrLossOnSharesExitedCommittedTransactionMethod()))
        .totalCapitalGainOrLossOnSharesExitedCommittedWeightedCostMethod(
            icDouble(position.getTotalCapitalGainOrLossOnSharesExitedCommittedWeightedCostMethod()))

        // ── Exited Shares - Perceived ──
        .totalValueOfSharesExitedPerceived(icDouble(position.getTotalValueOfSharesExitedPerceived()))
        .totalNominalValueOfSharesExitedPerceived(icDouble(position.getTotalNominalValueOfSharesExitedPerceived()))
        .totalPremiumValueOfSharesExitedPerceived(icDouble(position.getTotalPremiumValueOfSharesExitedPerceived()))
        .totalCapitalGainOrLossOnSharesExitedPerceivedTransactionMethod(
            icDouble(position.getTotalCapitalGainOrLossBasedOnTheTransactionBasedMethod()))
        .totalCapitalGainOrLossOnSharesExitedPerceivedWeightedCostMethod(
            icDouble(position.getTotalCapitalGainOrLossBasedOnTheWeightedAverageCostMethod()))

        // ── Outstanding & Held ──
        .outstandingTotalValueOfSharesHeldAtCost(icDouble(position.getOutstandingTotalValueOfSharesHeldAtCost()))
        .totalValueOfSharesSubscribedVsTotalValueOfSharesPaid(icDouble(position.getTotalValueOfSharesSubscribedVsTotalValueOfSharesPaid()))
        .amountCalledVsTotalValueOfSharesPaid(subtractIc(position.getAmountCalled(), position.getTotalAmountPaid()))
        .hardCommittedVsTotalValueOfSharesPaid(subtractIc(position.getHardAmountCommitted(), position.getTotalAmountPaid()))
        .outstandingTotalValueOfSharesSubscribed(icDouble(position.getOutstandingTotalValueOfSharesSubscribed()))
        .averageAcquisitionValuePerSharePaid(icDouble(position.getAverageAcquisitionValuePerSharePaid()))

        // ── Due Revenues ──
        .totalCapitalGainOrLossOnSharesExitedDue(icDouble(position.getTotalCapitalGainOrLossOnSharesExitedDue()))
        .transactionFeeDue(position.getTransactionFeeDue())
        .dividendsDue(position.getDividendsDue())
        .boardAllowanceFeeDue(icDouble(position.getBoardAllowanceFeeDue()))
        .totalRevenuesDue(icDouble(position.getTotalRevenuesDue()))

        // ── Perceived Revenues ──
        .totalCapitalGainOrLossOnSharesExitedReceived(icDouble(position.getTotalCapitalGainOrLossOnSharesExitedReceived()))
        .transactionFeePerceived(icDouble(position.getTransactionFeePerceived()))
        .dividendsPerceived(icDouble(position.getDividendsPerceived()))
        .boardAllowanceFeePerceived(icDouble(position.getBoardAllowanceFeePerceived()))
        .totalRevenuesPerceived(icDouble(position.getTotalRevenuesPerceived()))

        // ── Due vs Perceived ──
        .totalCapitalGainOrLossOnSharesExitedDueVsReceived(
            icDouble(position.getTotalCapitalGainOrLossOnSharesExitedDueVsTotalCapitalGainOrLossOnSharesExitedReceived()))
        .transactionFeeDueVsTransactionFeePerceived(icDouble(position.getTransactionFeeDueVsTransactionFeePerceived()))
        .dividendsDueVsDividendsPerceived(icDouble(position.getDividendsDueVsDividendsPerceived()))
        .boardAllowanceFeeDueVsBoardAllowanceFeePerceived(icDouble(position.getBoardAllowanceFeeDueVsBoardAllowanceFeePerceived()))
        .totalRevenuesDueVsTotalRevenuesPerceived(icDouble(position.getTotalRevenuesDueVsTotalRevenuesPerceived()))

        // ── Quantity Metrics ──
        .quantityOfSharesSubscribed(position.getTotalAcquiredQuantity())
        .quantityOfSharesPaid(position.getQuantityDisbursed())
        .quantityOfSharesExitedCommitted(position.getQuantityOfSharesExitedCommitted())
        .quantityOfSharesExitedPerceived(position.getQuantityOfSharesExitedPerceived())
        .quantityOfSharesExitedCommittedVsPerceived(position.getQuantityOfSharesExitedCommittedVsQuantityOfSharesExitedPerceived())
        .outstandingQuantityOfSharesHeld(position.getOutstandingQuantityOfSharesHeld())
        .quantityOfSharesSubscribedVsQuantityOfSharesPaid(position.getQuantityOfSharesSubscribedVsQuantityOfSharesPaid())
        .outstandingQuantityOfSharesSubscribed(position.getOutstandingQuantityOfSharesSubscribed())
        .build();
  }

  /**
   * Extracts the Investment Currency (IC) double value from a MultiCurrencyAmount.
   * Returns null if the amount or its IC value is null.
   *
   * @param amount the MultiCurrencyAmount to extract from (may be null)
   * @return the IC amount as Double, or null if not available
   */
  public Double icDouble(MultiCurrencyAmount amount) {
    if (amount == null || amount.getAmountIC() == null) {
      return null;
    }
    return amount.getAmountIC().doubleValue();
  }

  /**
   * Subtracts two MultiCurrencyAmount values by their IC components.
   * Returns null if either amount is null or its IC value is null.
   *
   * @param minuend the amount to subtract from (may be null)
   * @param subtrahend the amount to subtract (may be null)
   * @return the difference (minuend - subtrahend), or null if either operand lacks IC value
   */
  public Double subtractIc(MultiCurrencyAmount minuend, MultiCurrencyAmount subtrahend) {
    Double minuendValue = icDouble(minuend);
    Double subtrahendValue = icDouble(subtrahend);
    if (minuendValue == null || subtrahendValue == null) {
      return null;
    }
    return minuendValue - subtrahendValue;
  }

  /**
   * Sums two MultiCurrencyAmount values by their IC components.
   * Returns null only if both amounts are null. If one is null, treats it as 0.0.
   *
   * @param first the first amount (may be null)
   * @param second the second amount (may be null)
   * @return the sum of the IC values, treating null as 0.0, or null if both are null
   */
  public Double sumIc(MultiCurrencyAmount first, MultiCurrencyAmount second) {
    Double firstValue = icDouble(first);
    Double secondValue = icDouble(second);
    if (firstValue == null && secondValue == null) {
      return null;
    }
    return (firstValue != null ? firstValue : 0.0) + (secondValue != null ? secondValue : 0.0);
  }

  @Override
  public void populateDealPortfolioSummaryFromRelatedDeals(com.africinvest.erp.dto.deal.RelatedDealsDto relatedDeals, com.africinvest.erp.agentic.model.portfolio.DealPortfolioSummaryDto summary) {
    if (relatedDeals == null) {
      return;
    }

    // Check deals first, then fall back to followOnDeals
    com.africinvest.erp.dto.deal.DealGridDto mainDeal = null;
    if (relatedDeals.getDeals() != null && !relatedDeals.getDeals().isEmpty()) {
      mainDeal = relatedDeals.getDeals().get(0);
    } else if (relatedDeals.getFollowOnDeals() != null && !relatedDeals.getFollowOnDeals().isEmpty()) {
      mainDeal = relatedDeals.getFollowOnDeals().get(0);
    }

    if (mainDeal == null) {
      return;
    }

    summary.setTotalDealSize(mainDeal.getTotalDealSize());
    summary.setCompanyStatus(mainDeal.getCompanyStatus());
    summary.setDealStatus(mainDeal.getDealStatus());
    // Extract only fund names, exclude subfunds
    if (mainDeal.getFunds() != null) {
      summary.setFunds(mainDeal.getFunds().stream()
          .map(fund -> {
              com.africinvest.erp.dto.fund.FundNameDto fundNameOnly = new com.africinvest.erp.dto.fund.FundNameDto();
              fundNameOnly.setName(fund.getName());
              return fundNameOnly;
          })
          .collect(Collectors.toList()));
    }
    summary.setOffice(mainDeal.getOffice());
  }

  @Override
  public void calculatePercentages(com.africinvest.erp.dto.deal.InvestmentDivestmentIndicatorDto indicator) {
    if (indicator.getTotalInvested() != null && indicator.getTotalInvested() > 0) {
      // Calculate percentHolding: (totalInvested - divested) / totalInvested * 100
      if (indicator.getDivested() != null) {
        double holding = indicator.getTotalInvested() - indicator.getDivested();
        indicator.setPercentHolding((holding / indicator.getTotalInvested()) * 100);
      } else {
        indicator.setPercentHolding(100.0);
      }

      // Calculate percentRealized: realizedProceeds / totalInvested * 100
      if (indicator.getRealizedProceeds() != null && indicator.getRealizedProceeds() > 0) {
        indicator.setPercentRealized((indicator.getRealizedProceeds() / indicator.getTotalInvested()) * 100);
      } else {
        indicator.setPercentRealized(0.0);
      }
    }
  }
}

