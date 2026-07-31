package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.financialInstrument.InstrumentInfoMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.domain.questConfig.CalculationKey;
import com.africinvest.erp.domain.questConfig.CalculationMode;
import com.africinvest.erp.dto.cashflow.CashflowFieldsLiteDto;
import com.africinvest.erp.dto.cashflow.PositionCalculationFilterDto;
import com.africinvest.erp.dto.cashflow.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.configuration.FieldConfigurationShortcutDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.*;
import com.africinvest.erp.dto.parameter.CountryParticipationTree;
import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.parameter.InvestementCashflowTypeDto;
import com.africinvest.erp.dto.position.PositionDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.enumerations.Cashflow.CalculationMethodEnum;
import com.africinvest.erp.enumerations.Cashflow.CashflowFieldTypeEnum;
import com.africinvest.erp.exception.CompanyCurrencyNotFoundException;
import com.africinvest.erp.exception.FundCurrencyNotFoundException;
import com.africinvest.erp.exception.InvestmentThresholdExceededException;
import com.africinvest.erp.exception.ReceivableRelatedCashflowException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.loan.LoanPortionRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.parameter.CashflowParametersConfigurationRepository;
import com.africinvest.erp.repository.parameter.InvestementCashflowTypeRepository;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.specification.CashflowSpecification;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.Fund.IFundCashflowService;
import com.africinvest.erp.service.Parameter.ICountryParticipationService;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.position.IPositionCalculationService;
import com.africinvest.erp.service.position.IPositionService;
import com.africinvest.erp.service.questConfig.IQuestConfigService;
import com.africinvest.utils.audit.AuditUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.javers.core.JaversBuilder.logger;

@Service
@RequiredArgsConstructor
public class FundCashflowServiceImpl implements IFundCashflowService {

  private final FundCashflowMapper fundCashflowMapper;
  private final IParameterTypesService parameterTypesService;
  private final IParameterService parameterService;
  private final FundCashflowRepository fundCashflowRepository;
  private final DocumentRepository documentRepository;
  private final CompanyRepository companRepo;
  private final DealRepository dealRepository;
  private final SessionBean sessionBean;
  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;
  private final ReceivableRepository receivableRepository;
  private final InvestorPortalSession investorSessionBean;
  private final AuditUtils auditUtils;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepo;
  private final CashflowParametersConfigurationRepository cashflowParametersConfigurationRepository;
  private final LoanPortionRepository loanPortionRepository;
  private final LoanRepository loanRepository;
  private final FundRepository fundRepository;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final FundCashflowRepository fundCashflowRepo;
  private final ICountryParticipationService countryParticipationService;
  private final IFundCashflowSpecificationProvider fundCashflowSpecificationProvider;
  private final FundShareholdingRepository fundShareholdingRepository;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IForexService forexService;
  private final RatesMapper ratesMapper;
  private final IPositionService positionService;
  private final InstrumentInfoMapper instrumentInfoMapper;
  private final IPositionCalculationService positionCalculationService;
  private final InstrumentInfoRepository instrumentInfoRepository;
  private final IDocumentService documentService;
  private final PositionRepository positionRepository;
  private final IAiInsightsService aiInsightsService;
  private final SubFundMapper subFundMapper;
  private final IQuestConfigService questConfigService;
  private final CalculationKey calculationKey = CalculationKey.CHECK_TOTAL_INVESTED_CASHFLOW_EXCEEDANCE;


  @Override
  @Transactional
  public ResultListWrapper<FundCashflowLiteDto> getCashflowPage(FundCashflowFilterDto filter, int page, int itemPerPage,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<FundCashflow> specification =
        Specification.where(
            new EntitySpecification<>(
                this.fundCashflowSpecificationProvider.getCashflowSpecification(
                    filter, specificationConfig),
                specificationConfig));
    if (filter.getValuationOnly()) {
      specification = specification.and(accessRightsSpecificationService.getPortfolioValuationSpecification());
    } else {
      specification = specification.and(accessRightsSpecificationService.getCashflowSpecification());
    }
    List<FundCashflow> fundCashflows = getCashflowListFromRepository(filter, page, itemPerPage,
        specification, revisionId);

    List<FundCashflowLiteDto> fundCashflowDtoList = new ArrayList<>();
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(fundCashflows);
    Map<Long, Long> privilegeMap;
    if (filter.getValuationOnly()) {
      privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
          AccessRightsStaticSectionEnum.PIPELINE_VALUATION, null);
    } else {
      privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
          AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
    }

    for (FundCashflow fundCashflow : fundCashflows) {
      FundCashflowLiteDto fundCashflowDto = fundCashflowMapper.fundCashflowToFundCashflowLiteDto(fundCashflow);
      fundCashflowDto.setPermissionLevel(privilegeMap.get(fundCashflow.getId()));
      fundCashflowDtoList.add(fundCashflowDto);
    }

    //Sort by Id if same Date To review
    fundCashflowDtoList.sort((a, b) -> {
      LocalDate dateA = a.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      LocalDate dateB = b.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
      if (dateA.isEqual(dateB)) {
        return b.getId().compareTo(a.getId());
      }
      return 0;
    });
    Long count = countFundCashflow(specification, filter, revisionId);

    return new ResultListWrapper<>(count, fundCashflowDtoList);
  }

  private List<FundCashflow> getCashflowListFromRepository(FundCashflowFilterDto filter, int page, int itemPerPage,
      Specification<FundCashflow> specification, Integer revisionId) {
    if (revisionId == null) {
      PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
        return fundCashflowRepository.findAll(specification, pageRequest).getContent();

    } else {
      if (filter.getValuationOnly()) {
        return fundCashflowRepository.findValuationPageAtSpecificRevision(filter.getFund().get(0).getId(),
            filter.getCompanies().get(0).getId(), revisionId, page, itemPerPage);
      } else if (!filter.getCompanies().isEmpty()) {
        return fundCashflowRepository.findDealCashflowPageAtSpecificRevision(filter.getFund().get(0).getId(),
            filter.getCompanies().get(0).getId(), revisionId, page, itemPerPage);
      } else {
        return fundCashflowRepository.findFundCashflowPageAtSpecificRevision(filter.getFund().get(0).getId(), revisionId, page,
            itemPerPage);
      }
    }
  }

  private Long countFundCashflow(Specification<FundCashflow> specification, FundCashflowFilterDto filter, Integer revisionId) {
    if (revisionId == null) {
      return fundCashflowRepository.count(specification);
    } else {
      if (filter.getValuationOnly()) {
        return fundCashflowRepository.countValuationAtSpecificRevision(filter.getFund().get(0).getId(),
            filter.getCompanies().get(0).getId(), revisionId);
      } else if (!filter.getCompanies().isEmpty()) {
        return fundCashflowRepository.countDealCashflowAtSpecificRevision(filter.getFund().get(0).getId(),
            filter.getCompanies().get(0).getId(), revisionId);
      } else {
        return fundCashflowRepository.countFundCashflowAtSpecificRevision(filter.getFund().get(0).getId(), revisionId);
      }
    }
  }


  @Override
  @Transactional
  public FundCashflowParametersDto getFundCashflowParameters(String type) {
    FundCashflowParametersDto param = new FundCashflowParametersDto();
    param.setExitType(parameterTypesService.getCollectionByType(ParameterTypeEnum.EXIT_TYPE));
    param.setInvestmentCashflowType(parameterService.getInvestementCashflowType(type));
    param.setValuationMethod(parameterTypesService.getCollectionByType(ParameterTypeEnum.VALUATION_METHOD));
    param.setCurrencies(parameterService.getCurrencies());
    param.setCashflowStages(parameterTypesService.getCollectionByType(ParameterTypeEnum.CASHFLOW_STAGE));
    param.setOptions(parameterTypesService.getCollectionByType(ParameterTypeEnum.OPTIONS_CASHFLOW));
    return param;
  }

  @Override
  @Transactional
  public FundCashflowDto saveFundCashflow(FundCashflowDto cf) {
    if (cf.getFund() != null) {
      Fund fund = fundRepository.findById(cf.getFund().getId()).orElse(null);
      fund.setAuditField(!fund.isAuditField());
      fundRepository.save(fund);
    }
    if (questConfigService.isApplicableValue(calculationKey, CalculationMode.YES))
    {
      checkInvestmentRateExceedsThreshold(cf);

    }
    FundCashflow fundCashflow;
    fundCashflow = fundCashflowMapper.fundCashflowDtoToFundCashflow(cf);
    Date divestmentDate = null;
    Date investmentDate = null;
    if (cf.getId() != null && cf.getId() != 0) {
      fundCashflow.setCreationDate(fundCashflowRepository.findByCashflowId(cf.getId()).getCreationDate());
    } else {
      fundCashflow.setCreationDate(new Date());
    }
    if (cf.getSelectedLoanPortion() != null) {
      fundCashflow.setLoanPortion(loanPortionRepository.findById(cf.getSelectedLoanPortion().getId()).orElse(null));
    }
    if (cf.getLoan() != null) {
      fundCashflow.setLoan(loanRepository.findById(cf.getLoan().getId()).orElse(null));
    }
    fundCashflow.getDocuments().clear();
    fundCashflow.getWorkings().clear();

    saveFundCashflowDocuments(cf, fundCashflow);
    saveFundCashflowDynamicDocuments(cf, fundCashflow);
    if (cf.getInstrument() != null) {
      fundCashflow.setInstrument(instrumentInfoMapper.instrumentInfoDtoToInstrumentInfo(cf.getInstrument()));
    }
    FundCashflow cashflow = fundCashflowRepository.save(fundCashflow);
    this.calculateCashflowPosition(cf, cashflow);
    Map<String, Date> map = findMaxMinFundCashflowByDeal(cashflow);
    investmentDate = getInvestmentDate(map, fundCashflow);
    divestmentDate = getDivestmentDate(map, fundCashflow);

    Company company = companRepo.findById(cashflow.getCompany().getId()).orElse(null);
    Deal deal = dealRepository.findDealByFundIdAndCompanyId(fundCashflow.getFund().getId(), company.getId());
    updateDealDates(deal, cashflow, investmentDate, divestmentDate);
    aiInsightsService.updateLastEntityUpdateByEntityIdAndEntityType(deal.getId(), AiInsightEntityTypeEnum.CASHFLOW);

    return fundCashflowMapper.fundCashflowToFundCashflowDto(cashflow);
  }
  private void checkInvestmentRateExceedsThreshold(FundCashflowDto cf) {
    if(cf.getTransactionNature()!=null && cf.getTransactionNature().getSign() !=null &&
            CashflowTypeEnum.INVESTMENT.equals(cf.getTransactionNature().getType()) &&
            cf.getTransactionNature().getSign().equals(-1L)
    )
    {
      BigDecimal invRate = getInvestmentRateParam();
      if(invRate != null && cf.getFund()!=null && cf.getFund().getId()!=null && cf.getCompany()!=null && cf.getCompany().getId()!=null)
      {
        List<FundShareholding> fundShareholdingList = fundShareholdingRepository.
                findByFundIdOrderByClosingDateDesc(cf.getFund().getId());

        List<FundCashflow> fundCashflowList=fundCashflowRepository.
                findByFundIdAndCompanyIdAndTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc(cf.getFund().getId(),
                        cf.getCompany().getId(), CashflowTypeEnum.INVESTMENT,-1L);

        BigDecimal totalFundCom = new BigDecimal(0);
        BigDecimal totalInvCashflows = new BigDecimal(0);

      for(FundShareholding fundShareholding :fundShareholdingList)  {
        if(!fundShareholding.getClosingDate().after(cf.getDate()))
        {
          totalFundCom= totalFundCom.add(BigDecimal.valueOf(fundShareholding.getCommitment()));
        }

        }
        for(FundCashflow fundCashflow  :fundCashflowList) {
          if(!fundCashflow.getDate().after(cf.getDate()))
          {
            totalInvCashflows=totalInvCashflows.add(BigDecimal.valueOf(fundCashflow.getAmountInFcy()));

          }
        }
        FundCashflow cfEntity =fundCashflowMapper.fundCashflowDtoToFundCashflow(cf);
        totalInvCashflows=totalInvCashflows.add(BigDecimal.valueOf(cfEntity.getAmountInFcy()));
        if(cf.getId()!=null)
        {
          FundCashflow cashflow=fundCashflowRepo.findByCashflowId(cf.getId());
          if(!cashflow.getDate().after(cf.getDate()))
          {
            totalInvCashflows=totalInvCashflows.subtract(BigDecimal.valueOf(cashflow.getAmountInFcy()));

          }
        }

        BigDecimal threesHoldTotal =totalFundCom.multiply(invRate);
        if(totalInvCashflows.compareTo(threesHoldTotal)>0)
        {
          throw new InvestmentThresholdExceededException(
                  "Total invested exceeds the allowed threshold"
          );
        }
      }
    }
  }

  @Override
  public BigDecimal getInvestmentRateParam() {
    ParameterDto invRateParam=null;
    List<ParameterDto> investmentRateParamList=parameterTypesService.getCollectionByType(
            ParameterTypeEnum.INVESTMENT_RATE);
    if(!investmentRateParamList.isEmpty())
    {
      invRateParam=investmentRateParamList.get(0);
    }
    if(invRateParam==null)
    {
      return null;
    }
    else
    {
      return parsePercentageToDecimal(invRateParam.getValue());
    }

  }
  public static BigDecimal parsePercentageToDecimal(String percentage) {
    if (percentage == null || percentage.isBlank()) {
      return null;
    }
    try {

      String cleaned = percentage
              .replaceAll("\\s+", "")
              .replace("%", "");

      BigDecimal value = new BigDecimal(cleaned);
      return value.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);

    } catch (NumberFormatException e) {
      return null;
    }
  }

  public void updateDealDates(Deal deal, FundCashflow cashflow, Date investmentDate, Date divestmentDate) {
    if (deal != null) {
      cashflow.setDeal(deal);
      fundCashflowRepository.save(cashflow);
      auditUtils.activateDealAudit(deal);
      if (deal.getInvestmentDate() != null) {
        if (investmentDate != null && cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.INVESTMENT)) {
          deal.setInvestmentDate(investmentDate);
        }
      } else if (cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.INVESTMENT)) {
        deal.setInvestmentDate(cashflow.getDate());
      }
      if (deal.getExitValoDate() != null) {
        if (divestmentDate != null && (cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.DIVESTMENT)
            || cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.VALUATION))) {
          deal.setExitValoDate(divestmentDate);
        }
      } else if (cashflow.getTransactionNature().getType().equals(CashflowTypeEnum.DIVESTMENT) || cashflow.getTransactionNature().getType()
          .equals(CashflowTypeEnum.VALUATION)) {
        deal.setExitValoDate(cashflow.getDate());
      }
      dealRepository.save(deal);
    }
  }

  private Date getDivestmentDate(Map<String, Date> map, FundCashflow fundCashflow) {
    Date divestmentDate;
    if (map.get("maxDivestmentDate") != null) {
      if (map.get("maxDivestmentDate").getTime() > fundCashflow.getDate().getTime()) {
        divestmentDate = map.get("maxDivestmentDate");
      } else {
        divestmentDate = fundCashflow.getDate();
      }
    } else {
      divestmentDate = fundCashflow.getDate();
    }
    return divestmentDate;
  }

  private Date getInvestmentDate(Map<String, Date> map, FundCashflow fundCashflow) {
    Date investmentDate;
    if (map.get("minInvestmentDate") != null) {
      if (map.get("minInvestmentDate").getTime() < fundCashflow.getDate().getTime()) {
        investmentDate = map.get("minInvestmentDate");
      } else {
        investmentDate = fundCashflow.getDate();
      }
    } else {
      investmentDate = fundCashflow.getDate();
    }
    return investmentDate;
  }

  public void calculateCashflowPosition(FundCashflowDto cf, FundCashflow cashflow) {
    PositionDto positionDto = new PositionDto();
    if (positionService.isPositionActive()) {
      positionDto = positionCalculationService.calculatePositionByCashflow(cf);
      positionService.saveCashflowPosition(positionDto, cashflow);
      positionCalculationService.reCalculatePositionsAfterCashflowChange(cashflow.getId(), cashflow.getFund().getId(),
          cashflow.getCompany().getId());
    } else if (!positionService.positionExists(cashflow.getId())) {
      positionService.saveCashflowPosition(positionDto, cashflow);
    }
  }

    public void saveFundCashflowDynamicDocuments(FundCashflowDto cf, FundCashflow fundCashflow) {
      if( cf.getCashflowFieldValues()!= null)
      {
          cf.getCashflowFieldValues().forEach((fieldValue) -> {
              CashflowFieldsLiteDto cashflowFieldsDto = fieldValue.getCashflowField();
              if(cashflowFieldsDto!=null && CashflowFieldTypeEnum.FILE.equals(cashflowFieldsDto.getFieldType()) && cashflowFieldsDto.isActive())
              {
                  if(fieldValue.getValues()!=null && !fieldValue.getValues().isEmpty() )
                  {
                      String json = fieldValue.getValues().get(0).getValue();
                      List<DocumentDto> documentDtos = new ArrayList<>();
                      try {
                          ObjectMapper objectMapper = new ObjectMapper();

                          if (json != null && !json.isBlank()) {
                              objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                              documentDtos = objectMapper.readValue(json, new TypeReference<List<DocumentDto>>() {});
                              Document document;
                              List<Document> documents = new ArrayList<>();
                              for (DocumentDto documentDto : documentDtos) {
                                  if (cf.isTemporary() || cf.isDuplicate()) {
                                      document = documentService.cloneDtoDocument(documentDto);
                                  } else {
                                      document = documentMapper.documentDtoToDocument(documentDto);
                                      documentService.removeStagingTagFromDocument(document);
                                  }
                                  documents.add(document);
                              }
                              documentService.saveDocuments(documents);
                              List<DocumentDto> documentDtosResulted= documents.stream().map(documentMapper::documentToDocumentDto).toList();
                              String jsonRes= objectMapper.writeValueAsString(documentDtosResulted);
                              fieldValue.getValues().get(0).setValue(jsonRes);

                          }
                      } catch (Exception e) {
                          logger.error("An error occurred", e);
                      }
                  }

              }
          }) ;

      }
    }

  public void saveFundCashflowDocuments(FundCashflowDto cf, FundCashflow fundCashflow) {
    if (cf.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : cf.getDocuments()) {
        if (cf.isTemporary() || cf.isDuplicate()) {
          document = documentService.cloneDtoDocument(documentDto);
        } else {
          document = documentMapper.documentDtoToDocument(documentDto);
          documentService.removeStagingTagFromDocument(document);
        }
        documents.add(document);
      }
      fundCashflow.getDocuments().addAll(documents);
    }
  }

  @Override
  @Transactional
  public FundCashflowDto getFundCashflowById(Long cashflowId) {
    FundCashflow cashflow = fundCashflowRepository.findByCashflowId(cashflowId);
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.add(cashflow);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW, AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT);
    FundCashflowDto dto = fundCashflowMapper.fundCashflowToFundCashflowDto(cashflow);
    dto.setPermissionLevel(privilegeMap.get(dto.getId()));
    return dto;
  }

  private List<FundCashflow> findAllFundCashflow(PageRequest page) {
    return fundCashflowRepository.findByOrderByDateDesc(page).getContent();
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowGridDto> getFundCashflowPage(int pageNumber, int itemPerPage) {
    List<FundCashflow> fundCashflows = findAllFundCashflow(PageRequest.of(pageNumber - 1, itemPerPage));
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow fundCashflow : fundCashflows) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(fundCashflow));
    }
    Long count = fundCashflowRepository.count();
    return new ResultListWrapper<>(count, fundCashflowDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowGridDto> getFundCashflowByFundId(Long id, int pageNumber, int itemPerPage) {
    List<FundCashflow> fundCashflows = fundCashflowRepository.findByFundIdOrderByDateDesc(id, PageRequest.of(pageNumber - 1, itemPerPage))
        .getContent();
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow fund : fundCashflows) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(fund));
    }
    Long count = fundCashflowRepository.countByFundId(id);
    return new ResultListWrapper<>(count, fundCashflowDto);
  }

    @Transactional
    @Override
    public boolean existsCashflowByInstrumentId(Long instrumentId) {

        return  fundCashflowRepository.existsByInstrumentId(instrumentId);
    }

    @Transactional
    @Override
    public boolean existsCashflowByFundId(Long fundId) {

        return  fundCashflowRepository.existsByFundId(fundId);
    }

  @Override
  public Map<String, Boolean> fundAndCompanyValidation(Long fundId, Long companyId) {
    Map<String, Boolean> map = new HashMap<>();
    boolean isDealStatusVerified = false;
    Deal deal = dealRepository.findDealByFundIdAndCompanyIdCombination(fundId, companyId);
    if (deal != null && deal.getDynamicLifeCycle() != null && deal.getDynamicLifeCycle().getWorkflowInstance() != null
        && deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus() != null) {

      isDealStatusVerified = deal.getDynamicLifeCycle().getWorkflowInstance().getDynamicLifeCycle().getWorkflowDefinition()
          .getCashflowStatusList().contains(
              deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus());
    }
    if (deal == null) {
      map.put("result", false);
      return map;
    }
    map.put("result", true);
    map.put("loanAndCashflowEnabled", isDealStatusVerified);
    return map;
  }

  @Override
  public Map<String, Boolean> fundAndShareholderInvestorValidation(Long fundId, Long fundShareholderInvestorId,
      boolean isReceivableCheckCombination) {
    Map<String, Boolean> map = new HashMap<>();
    List<Long> investorShareholdingsIds = new ArrayList<>();
    if (isReceivableCheckCombination) {
      investorShareholdingsIds = fundShareholdingRepository.findFundInvestorShareholdingsIds(fundId);
    } else {
      investorShareholdingsIds = fundShareholdingRepository.findFundInvestorShareholdingsIdsByType(FundShareholdingTypeEnum.DEBT, fundId);
    }
    List<AfricinvestEntitySummary> entities = new ArrayList<>();
    if (!investorShareholdingsIds.isEmpty()) {
      entities = africinvestEntitySummaryRepository
          .findByFundShareholdersByTypeInAndActiveTrue(investorShareholdingsIds, Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
      List<Long> entitiesIds = entities.stream().map(AfricinvestEntitySummary::getId).collect(Collectors.toList());
      if (!entitiesIds.contains(fundShareholderInvestorId)) {
        map.put("result", false);
        return map;
      } else {
        map.put("result", true);
        map.put("loanAndCapitalCallsEnabled", true);
        return map;
      }
    }
    map.put("result", false);
    return map;
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowGridDto> getFilteredFundCashflow(FundCashflowFilterDto filter, int page, int itemsPerPage) {
    List<Long> funds = new ArrayList<>();
    List<InvestementCashflowType> transaction = new ArrayList<>();
    List<Long> companies = new ArrayList<>();

    for (AfricinvestEntityDto dto : filter.getFund()) {
      funds.add(dto.getId());
    }
    for (InvestementCashflowTypeDto dto : filter.getTransactionNature()) {
      transaction.add(investementCashflowTypeMapper.investementCashflowTypeDtoToInvestementCashflowType(dto));
    }

    for (AfricinvestEntityDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }

    ResultListWrapper<FundCashflow> fundCashflow = fundCashflowRepository.findFundCashflowCustom(funds, transaction, companies,
        filter.getStartDate(), filter.getEndDate(), filter.getLastValuation(), PageRequest.of(page - 1, itemsPerPage), true);
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow cashflow : fundCashflow.getResults()) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(cashflow));
    }
    return new ResultListWrapper<>(fundCashflow.getCount(), fundCashflowDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowDto> getCashflowswithlastValuation(Long fundId, Long companyId) {
    List<FundCashflow> fundCashflowList = fundCashflowRepository.findCashflowByFundIdAndCompanyId(fundId, companyId);
    List<FundCashflowDto> fundCashflowDtos = new ArrayList<>();

    for (FundCashflow fundCashflow : fundCashflowList) {
      fundCashflowDtos.add(fundCashflowMapper.fundCashflowToFundCashflowDto(fundCashflow));
    }

    Long count = Long.valueOf(fundCashflowDtos.size());
    return new ResultListWrapper<>(count, fundCashflowDtos);
  }

  @Transactional
  public void deleteFundCashflow(Long id) throws ReceivableRelatedCashflowException {
    FundCashflow fundCashflow = fundCashflowRepository.findByCashflowId(id);
    Long fundId = fundCashflow.getFund() != null ? fundCashflow.getFund().getId() : null;
    Long companyId = fundCashflow.getFund() != null ? fundCashflow.getCompany().getId() : null;
    Date date = fundCashflow.getDate();
    Deal deal = dealRepository.findDealByFundIdAndCompanyId(fundId, companyId);
    Map<String, Date> map = findMaxMinFundCashflowByDeal(fundCashflow);
    if (deal != null) {
      deal.setInvestmentDate(map.get("minInvestmentDate"));
      deal.setExitValoDate(map.get("maxDivestmentDate"));
      dealRepository.save(deal);
    }
    receivableRepository.updateReceivableWithDeletedCashflow(id);

    try {
      Position existingPosition = positionRepository.findById(id).orElse(null);
      if (existingPosition != null) {
        positionService.deletePosition(id);
      }
      fundCashflowRepository.deleteById(id);
      if (positionService.isPositionActive()) {
        positionCalculationService.reCalculatePositionsAfterCashflowChange(id, fundId, companyId);
      }
    } catch (Exception e) {
      throw new ReceivableRelatedCashflowException();
    }
  }

  public Map findMaxMinFundCashflowByDeal(FundCashflow fundCashflow) {
    Map<String, Date> map = new HashMap<>();
    Date maxDivestmentDate = null;
    Date minInvestmentDate = null;
    List<FundCashflow> maxCashflows = fundCashflowRepository.findMaxDivestmentCashflowByFundAndCompany(fundCashflow.getFund().getId(),
        fundCashflow.getCompany().getId(), fundCashflow.getId(), PageRequest.of(0, 1));
    if (!maxCashflows.isEmpty()) {
      if (maxCashflows.get(0) != null) {
        maxDivestmentDate = maxCashflows.get(0).getDate();
      }
    }

    List<FundCashflow> minCashflows = fundCashflowRepository.findMinInvestmentCashflowByFundAndCompany(fundCashflow.getFund().getId(),
        fundCashflow.getCompany().getId(), fundCashflow.getId(), PageRequest.of(0, 1));
    if (!minCashflows.isEmpty()) {
      if (minCashflows.get(0) != null) {
        minInvestmentDate = minCashflows.get(0).getDate();
      }
    }
    map.put("maxDivestmentDate", maxDivestmentDate);
    map.put("minInvestmentDate", minInvestmentDate);
    return map;
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowGridDto> getAllPortalCashflowByInvestor(Long fundId) {

    Long investorId = investorSessionBean.getActiveInvestor().getId();
    List<FundCashflow> fundCashflows = fundCashflowRepository.findCashflowByInvestor(investorId, fundId);
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow fundCashflow : fundCashflows) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(fundCashflow));
    }
    Long count = fundCashflowRepository.count();
    return new ResultListWrapper<>(count, fundCashflowDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundCashflowGridDto> getCashflowsByInvestor(Long fundId, int pageNumber, int itemPerPage) {
    Long investorId = investorSessionBean.getActiveInvestor().getId();
    List<FundCashflow> fundCashflows = fundCashflowRepository.findCashflowPageByInvestor(investorId, fundId,
        PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow fundCashflow : fundCashflows) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(fundCashflow));
    }
    Long count = fundCashflowRepository.countCashflowsByInvestor(investorId, fundId);
    return new ResultListWrapper<>(count, fundCashflowDto);
  }

  @Override
  public Map<String, List<FieldConfigurationShortcutDto>> getCashflowFields() {
    Map<String, List<FieldConfigurationShortcutDto>> result = new HashMap<>();

    for (InvestementCashflowType investementCashflowType : investementCashflowTypeRepo.findByActiveTrueOrderBySortRankAsc()) {
      List<FieldConfigurationShortcutDto> cashflowFields = new ArrayList<>();
      List<CashflowParametersConfiguration> configurations = cashflowParametersConfigurationRepository.findByTransactionNature(
          investementCashflowType);
      for (CashflowParametersConfiguration config : configurations) {
          if(config.getAssociatedField().isActive()&& !config.getAssociatedField().isPrincipalField())
          {
              cashflowFields.add(
                      new FieldConfigurationShortcutDto(config.getAssociatedField().getLabel(), config.isMandatory(), config.isDisplayed(),
                              config.getAssociatedField().getLabelKey(), config.getAssociatedField().getVisibilityKey(),config.getAssociatedField().getFieldType(),
                              config.getAssociatedField().isStaticField()));
          }

      }
      result.put(investementCashflowType.getId().toString(), cashflowFields);
    }

    return result;
  }

  @Override
  public FundCashflowDto getFundCashflowReviewById(Long entityId, Integer revisionNumber) {
    FundCashflow fundCashflow = null;
    if (revisionNumber == null) {
      fundCashflow = fundCashflowRepository.findById(entityId).orElse(null);
    } else {
      fundCashflow = fundCashflowRepository.findRevision(entityId, revisionNumber).get().getEntity();
    }
    return fundCashflowMapper.fundCashflowToFundCashflowDto(fundCashflow);
  }

  @Override
  public List<FundCashflow> findAllByLoanId(Long loanId) {
    return fundCashflowRepository.findAllByLoanId(loanId);
  }

  @Override
  @Transactional
  public List<ReportingDistributionDto> getAllCountryPercentageByFund(Long fundId) {
    List<FundCashflow> fundCashflows = fundCashflowRepo.findInvestmentCashflowByFundId(
        fundId);
    CountryParticipationTree totalInvestmentsByCountry = countryParticipationService
        .constructFundCountryParticipationTree(fundCashflows, false);
    if (totalInvestmentsByCountry != null) {
      return new ArrayList<>(totalInvestmentsByCountry.getCountryParticipationTreeMap().values());
    } else {
      return new ArrayList<>();
    }
  }

  @Override
  public Double convertAmountFromSourceCYToTargetCY(
      Double amount,
      Long instrumentID,
      Long entityID,
      String entityType) throws CompanyCurrencyNotFoundException, FundCurrencyNotFoundException {

    this.validateInputs(amount, instrumentID, entityID, entityType);

    try {
      Currency targetCurrency = switch (entityType.toUpperCase()) {
        case "FUND" -> handleFundCurrency(entityID);
        case "COMPANY" -> handleCompanyCurrency(instrumentID);
        default -> throw new IllegalArgumentException("Unsupported entity type: " + entityType);
      };

      if (targetCurrency == null) {
        return 0.0;
      }
      Currency sourceCurrency = instrumentInfoRepository.findById(instrumentID).get().getCurrency();
      return performCurrencyConversion(amount, sourceCurrency, targetCurrency);

    } catch (CompanyCurrencyNotFoundException cc) {
      throw new CompanyCurrencyNotFoundException("Company currency not specified for Instrument ID: " + instrumentID);
    } catch (FundCurrencyNotFoundException fnc) {
      throw new FundCurrencyNotFoundException("Fund currency not specified for Fund ID: " + entityID);
    }
  }

  @Transactional
  @Override
  public List<FundCashflowGridDto> getDealInvestementsAndCashflows(Long fundId, Long companyId) {
    List<FundCashflow> fundCashflows = fundCashflowRepo.findByFundIdAndCompanyIdOrderByDateAscIdAsc(fundId, companyId);
    List<FundCashflowGridDto> fundCashflowDto = new ArrayList<>();
    for (FundCashflow fund : fundCashflows) {
      fundCashflowDto.add(fundCashflowMapper.fundCashflowToFundCashflowGridDto(fund));
    }
    return fundCashflowDto;
  }

  private Currency handleFundCurrency(Long entityID) throws FundCurrencyNotFoundException {
    return fundRepository.findById(entityID)
        .map(Fund::getCurrency)
        .orElseThrow(() -> new FundCurrencyNotFoundException(
            "Fund currency not specified for Fund ID: " + entityID));
  }

  private Currency handleCompanyCurrency(Long instrumentID) throws CompanyCurrencyNotFoundException {
    return instrumentInfoRepository.findById(instrumentID)
        .map(InstrumentInfo::getCompanyCurrency)
        .orElseThrow(() -> new CompanyCurrencyNotFoundException(
            "Company currency not specified for Instrument ID: " + instrumentID));
  }

  private Double performCurrencyConversion(Double amount, Currency sourceCurrency, Currency targetCurrency) {
    ForexDto closestForex = forexService.getClosestForex(new Date());
    List<Rates> forexRates = ratesMapper.ratesDtoListToRatesList(closestForex.getRates());
    Double matchingRate = forexService.findMatchingRate(forexRates, sourceCurrency, targetCurrency);
    return calculateConvertedAmount(amount, matchingRate);
  }

  private Double calculateConvertedAmount(Double amount, Double rate) {
    if (rate == null || rate == 0.0) {
      return 0.0;
    }
    return amount / rate;
  }

  private void validateInputs(Double amount, Long instrumentID, Long entityID, String entityType) {
    if (amount == null) {
      throw new IllegalArgumentException("Amount cannot be null");
    }
    if (instrumentID == null) {
      throw new IllegalArgumentException("Source currency cannot be null");
    }
    if (entityID == null) {
      throw new IllegalArgumentException("Entity ID cannot be null");
    }
    if (entityType == null) {
      throw new IllegalArgumentException("Entity type cannot be null");
    }
  }

  @Override
  public CalculationMethodEnum getCalculationMethod(Long fundId, Long companyId) {
    return fundCashflowRepository.findCalculationMethod(fundId, companyId);
  }

  @Override
  public CashflowsSubFundsAndScopes getInvestmentCashflowsSubFundsAndScopesByDeal(Long fundId, Long companyId) {
    List<FundCashflow> investmentCashflowList=
            fundCashflowRepository.findByFundIdAndCompanyIdAndTransactionNature_TypeAndTransactionNature_SignOrderByDateAsc
                    (fundId,companyId, CashflowTypeEnum.INVESTMENT,-1L);
    List<SubFund> suFunds=investmentCashflowList.stream().map(FundCashflow::getSubFund).toList();
    List<SubFundDto> subFundDtos=suFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();

    List<InvestmentScopeEnum> investmentScopes=investmentCashflowList.stream().map(FundCashflow::getInvestmentScope).toList();

    return new CashflowsSubFundsAndScopes(subFundDtos,investmentScopes);


  }
  @Override
  public List<FundCashflowLiteDto> getFundCashflowListByDeal(Long fundId, Long companyId)
  {
    return fundCashflowRepository.findByFundIdAndCompanyIdOrderByDateAscIdAsc(fundId,companyId).stream()
            .map(fundCashflowMapper::fundCashflowToFundCashflowLiteDto ).toList();

  }
  @Override
  public List<FundCashflowLiteDto> getFundCashflowListByInstrument(Long instrumentId)
  {
    return fundCashflowRepository.findByInstrumentIdOrderByDateAscIdAsc(instrumentId).stream()
            .map(fundCashflowMapper::fundCashflowToFundCashflowLiteDto ).toList();

  }

  @Override
  public List<CashflowFieldSingularValue> getCashflowAutoDerivedValue(Long instrumentId, String code, Date date,
                                                                      String sourceFieldKey, Long fundId, Long companyId,
                                                                      boolean derivedValueFromTheSameInstrument,
                                                                      CashflowSelectionCriteria cashflowSelectionCriteria) {
    List<CashflowFieldSingularValue> values=new ArrayList<>();
    List<FundCashflow> cashflowList =new ArrayList<>();
    if(derivedValueFromTheSameInstrument)
    {
      if(CashflowSelectionCriteria.LAST_TRANSACTION_NATURE_CASHFLOW.equals(cashflowSelectionCriteria))
      {
        cashflowList=fundCashflowRepository.findFundCashflowByInstrumentIdTransactionNatureCodeAndDateLessThanEqualOrderByDateDesc(
                instrumentId,code, date, PageRequest.of(0, 1));
      }
      else if(CashflowSelectionCriteria.FIRST_TRANSACTION_NATURE_CASHFLOW.equals(cashflowSelectionCriteria))
      {
        cashflowList=fundCashflowRepository.findFundCashflowByInstrumentIdTransactionNatureCodeAndDateLessThanEqualOrderByDateAsc(
                instrumentId,code, date, PageRequest.of(0, 1));
      }

    } else if (fundId!=null && companyId!=null) {
      if(CashflowSelectionCriteria.LAST_TRANSACTION_NATURE_CASHFLOW.equals(cashflowSelectionCriteria))
      {
        cashflowList= fundCashflowRepository.findFundCashflowByDealTransactionNatureCodeAndDateLessThanEqualOrderByDateDesc(
                fundId,companyId,code, date, PageRequest.of(0, 1));
      }
      else if(CashflowSelectionCriteria.FIRST_TRANSACTION_NATURE_CASHFLOW.equals(cashflowSelectionCriteria))
      {
        cashflowList= fundCashflowRepository.findFundCashflowByDealTransactionNatureCodeAndDateLessThanEqualOrderByDateAsc(
                fundId,companyId,code, date, PageRequest.of(0, 1));
      }

    }

    if (!cashflowList.isEmpty()) {
      FundCashflow cashflow = cashflowList.get(0);
      for(CashflowFieldValues fieldValue :cashflow.getCashflowFieldValues() )
      {
          if(fieldValue.getCashflowField().isActive() && fieldValue.getCashflowField().getLabelKey().equals(sourceFieldKey))
          {
            values=fieldValue.getValues();
            break;
          }
      }
    }

    return values;
  }
    @Override
    public List<FundCashflow> filterCashflow(Long dealId ,Date date, List<Long> instrumentIds, List<InstrumentTypeEnum> instrumentTypes)
    {
        Specification<FundCashflow> spec = Specification.allOf();
      if(dealId != null) {
        spec = spec.and(CashflowSpecification.hasDeal(dealId));
      }
        if(date != null) {
            spec = spec.and(CashflowSpecification.dateBefore(date));
        }
        if(instrumentIds != null && !instrumentIds.isEmpty()) {
            spec = spec.and(CashflowSpecification.hasInstrumentIn(instrumentIds));
        }
        if(instrumentTypes != null && !instrumentTypes.isEmpty()) {
            spec = spec.and(CashflowSpecification.hasInstrumentTypeIn(instrumentTypes));
        }

        return fundCashflowRepository.findAll(spec) ;
    }
    @Override
    public PositionDto recalculatePositionBasedOnCashflowFilter(PositionCalculationFilterDto positionCalculationFilterDto)
    {
        List<FundCashflow> fundCashflowList=filterCashflow(positionCalculationFilterDto.getDealId(),positionCalculationFilterDto.getDate()
                , positionCalculationFilterDto.getInstrumentIds(), positionCalculationFilterDto.getInstrumentTypes());

        return positionCalculationService.recalculatePositionByCashflowList(fundCashflowList);
    }

    //now
    @Transactional
    @Override
    public List<FundCashflowModelDTO> getFundCashflowsWithFinalFields(Long fundId, Long companyId) {
      // Fetch all fund cashflows for the given fund and company
      List<FundCashflow> fundCashflows = findByFundIdAndCompanyId(fundId, companyId);
      // Filter dynamic fields for each fund cashflow
    fundCashflows.forEach(this::retainOnlyDynamicActiveFields);
    //Filter static fields
      List<FundCashflowModelDTO> res = fundCashflows.stream()
              .map(fundCashflowMapper::fundCashflowToFundCashflowModelDTO)
              .toList();
      return res;
    }

    /**
     * Finds all fund cashflows for a given fund and company.
     *
     * @param fundId    the ID of the fund
     * @param companyId the ID of the company
     * @return list of FundCashflow objects
     */
    private List<FundCashflow> findByFundIdAndCompanyId(Long fundId, Long companyId) {
      return fundCashflowRepository.findByFundIdAndCompanyId(fundId, companyId);
    }

    /**
     * Retains only dynamic (active, enabled, non-static ) cashflow fields for the given FundCashflow.
     *
     * @param fundCashflow the FundCashflow to filter
     */
//
//    private void retainOnlyDynamicActiveFields(FundCashflow cashflow) {
//
//      // Filter only active, enabled, non-static fields
//      List<CashflowFieldValues> dynamicFields = cashflow.getCashflowFieldValues().stream()
//              .filter(cfv -> {
//                var field = cfv.getCashflowField();
//                return field != null
//                        && !field.isStaticField()   // static = false
//                        && field.isActive();  // active = true
//              })
//              .toList();
//      //JPA-safe way: modify the existing collection
//      cashflow.getCashflowFieldValues().clear();
//      cashflow.getCashflowFieldValues().addAll(dynamicFields);
//    }
    private void retainOnlyDynamicActiveFields(FundCashflow cashflow) {
      if (cashflow.getCashflowFieldValues() == null || cashflow.getCashflowFieldValues().isEmpty()
              || cashflow.getTransactionNature() == null) {
        return;
      }

      // Get allowed fields for this cashflow's transaction nature
      List<CashflowFields> allowedFields = getCashflowFieldsByTransactionNature(cashflow.getTransactionNature().getId());

      // Filter only active, enabled, non-static fields AND present in allowedFields
      List<CashflowFieldValues> dynamicFields = cashflow.getCashflowFieldValues().stream()
              .filter(cfv -> {
                var field = cfv.getCashflowField();
                return field != null
                        && !field.isStaticField()
                        && field.isActive()
                        && allowedFields.stream().anyMatch(allowed -> allowed.getId().equals(field.getId()));
              })
              .toList();

      // JPA-safe way: modify the existing collection
      cashflow.getCashflowFieldValues().clear();
      cashflow.getCashflowFieldValues().addAll(dynamicFields);
    }


  /**
   * Get all CashflowFields linked to a specific transaction nature.
   */
  public List<CashflowFields> getCashflowFieldsByTransactionNature(Long transactionNatureId) {
    List<CashflowParametersConfiguration> configs = cashflowParametersConfigurationRepository
            .findByTransactionNature_Id(transactionNatureId);

    return configs.stream()
            .filter(CashflowParametersConfiguration::isDisplayed) // only displayed fields
            .map(CashflowParametersConfiguration::getAssociatedField)
            .filter(cashflowFields -> cashflowFields.isActive() && !cashflowFields.isPrincipalField())  // only active fields
            .toList();
  }

}
