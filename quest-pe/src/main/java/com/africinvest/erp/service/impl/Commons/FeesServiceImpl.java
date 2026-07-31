package com.africinvest.erp.service.impl.Commons;

import static java.lang.Boolean.TRUE;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.deal.FeesModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.fees.FeesHistory;
import com.africinvest.erp.domain.fees.PaymentDetail;
import com.africinvest.erp.dto.commons.*;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealNameDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FeesNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsDealSpecification;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fees.FeesHistoryRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.fees.PaymentDetailRepository;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.service.Commons.IFeesService;
import com.africinvest.erp.service.Commons.IFeesSpecificationProvider;
import com.africinvest.erp.service.Parameter.IForexService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FeesServiceImpl implements IFeesService {

  private final DealRepository dealRepository;
  private final FeesRepository feesRepository;
  private final FeesHistoryRepository feesHistoryRepository;
  private final IParameterService parameterService;
  private final IForexService forexService;
  private final AfricinvestEntityRepository africinvestRepository;
  private final IParameterTypesService parameterTypesService;
  private final AuditUtils auditUtils;
  private final FeesMapper feesMapper;
  private final DocumentMapper documentMapper;
  private final PaymentDetailMapper paymentDetailMapper;
  private final PaymentDetailRepository paymentDetailRepository;
  private final IFeesSpecificationProvider feesSpecificationProvider;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final SessionBean sessionBean;
  private final DealOverviewMapper dealOverviewMapper;
  private final IWorkflowService workflowService;
  private final IDocumentService documentService;
  private final FundMapper fundMapper;
  private List<String> feesSearchFields = new ArrayList<>(
      Arrays.asList("advisor.summary.name", "deal.company.shortName", "deal.firstInvestment.investmentEntity.shortName",
          "classification.value", "scopeOfServices", "currency.name"));

  @Override
  public FeesDto saveFees(Long dealId, FeesDto fees) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    auditUtils.activateDealAudit(deal);
    if (deal != null) {
      Fees feesToSave = feesMapper.feesDtoToFees(fees);
      if (fees.getId() != null) {
        Fees feesDom = null;
        feesDom = feesRepository.findById(fees.getId()).orElse(null);
        feesToSave.setCreationDate(feesDom.getCreationDate());
      } else {
        feesToSave.setCreationDate(new Date());
      }
      feesToSave.setDeal(deal);
      if (!fees.getHistory().isEmpty()) {
        feesToSave.getHistory().clear();
        List<FeesHistory> histories = new ArrayList<>();
        for (FeesHistoryDto history : fees.getHistory()) {
          histories.add(feesMapper.feesHistoryDtoToFeesHistory(history));
        }
        List<FeesHistory> savedHistories = CollectionUtils.toList(feesHistoryRepository.saveAll(histories));
        feesToSave.setHistory(savedHistories);
      }
      if (!fees.getPaymentDetails().isEmpty()) {
        List<PaymentDetail> paymentDetails = paymentDetailMapper.paymentDetailDtoListToPaymentDetailList(fees.getPaymentDetails());
        List<PaymentDetail> savedPaymentDetails = paymentDetailRepository.saveAll(paymentDetails);
        feesToSave.setPaymentDetails(savedPaymentDetails);
      }
      Fees savedFees = feesRepository.save(feesToSave);

      savedFees.getDocuments().clear();
      if (fees.getDocuments() != null) {
        List<Document> documents = new ArrayList<>();
        Document document;
        for (DocumentDto documentDto : fees.getDocuments()) {
          document = documentService.removeStagingTagFromDocument(documentDto);
          documents.add(document);
        }
        savedFees.getDocuments().addAll(documents);
        savedFees = feesRepository.save(savedFees);
      }
      savedFees.setAdvisor(
          savedFees.getAdvisor() != null
              ? africinvestRepository.findById(savedFees.getAdvisor().getId()).orElse(null)
              : null
      );
      FeesDto feeDto = feesMapper.feesToFeesDto(savedFees);
      Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
      double euroRate = lastFxRates.get("EUR");
      if (savedFees.getCurrency() != null) {
        Double equivalentInEuro = this.convertApprovedBudgetCurrency(savedFees.getApprovedBudgetInLcy(), euroRate,
            lastFxRates.get(savedFees.getCurrency().getName()));
        feeDto.setEquivalentInEuro(equivalentInEuro);
      }

      return feeDto;
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  public ResultListWrapper<FeesDto> getDealFeesPage(Long dealId, int page, int itemsPerPage) throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);

    if (deal != null) {
      Page<Fees> feesPage = feesRepository.findByDealIdOrderByCreationDate(dealId, PageRequest.of(page - 1, itemsPerPage));
      List<FeesDto> result = new ArrayList<>();

      Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
      double euroRate = lastFxRates.get("EUR");
      Double equivalentInEuro;

      for (Fees fees : feesPage) {
        FeesDto feeGridDto = feesMapper.feesToFeesDto(fees);
        if (fees.getCurrency() != null) {
          equivalentInEuro = this.convertApprovedBudgetCurrency(fees.getApprovedBudgetInLcy(), euroRate,
              lastFxRates.get(fees.getCurrency().getName()));
          feeGridDto.setEquivalentInEuro(equivalentInEuro);
        }
        result.add(feeGridDto);
      }
      Long count = feesRepository.countByDealId(dealId);
      return new ResultListWrapper<>(count, result);
    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  public FeesParameters getFeesParameters() {
    FeesParameters feesParameters = new FeesParameters();
    feesParameters.setCurrencies(parameterService.getCurrencies());
    feesParameters.setClassifications(parameterTypesService.getCollectionByType(ParameterTypeEnum.FEES_CLASSIFICATION));
    feesParameters.setSubTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.FEES_SUB_TYPE));
    return feesParameters;
  }


  @Override
  public FeesDto getFeeById(Long feesId) throws FeesNotFoundException {
    Fees fee = feesRepository.findById(feesId).orElse(null);
    if (fee == null) {
      throw new FeesNotFoundException();
    }
    FeesDto feeDto = feesMapper.feesToFeesDto(fee);
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    if (fee.getCurrency() != null) {
      Double equivalentInEuro = this.convertApprovedBudgetCurrency(fee.getApprovedBudgetInLcy(), euroRate,
          lastFxRates.get(fee.getCurrency().getName()));
      feeDto.setEquivalentInEuro(equivalentInEuro);
    }

    return feeDto;
  }

  @Override
  public ResultListWrapper<FeesDto> getFeesPage(int page, int itemPerPage) {
    List<Fees> fees = feesRepository.findAllByOrderByCreationDateDesc(PageRequest.of(page - 1, itemPerPage)).getContent();

    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    List<FeesDto> feesDto = new ArrayList<>();
    for (Fees fee : fees) {
      FeesDto feeGridDto = feesMapper.feesToFeesDto(fee);
      if (fee.getCurrency() != null) {
        Double equivalentInEuro = this.convertApprovedBudgetCurrency(fee.getApprovedBudgetInLcy(), euroRate,
            lastFxRates.get(fee.getCurrency().getName()));
        feeGridDto.setEquivalentInEuro(equivalentInEuro);
      }
      feesDto.add(feeGridDto);
    }
    Long count = feesRepository.count();
    return new ResultListWrapper<>(count, feesDto);
  }

  @Override
  public ResultListWrapper<FeesDto> getFeesPage(FeesFilterDto filter, PageRequest page, SpecificationConfig specificationConfig,
      Integer revisionId) {
    Specification<Fees> specification = Specification.where(
        new EntitySpecification<>(this.feesSpecificationProvider.getFeesSpecification(filter, specificationConfig), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getFeesSpecification());
    List<Fees> fees;
    Long count;
    if (revisionId == 0) {
      fees = feesRepository.findAll(specification, page).getContent();
      count = filter.getDealId() == null ? feesRepository.count(specification) : feesRepository.countByDealId(filter.getDealId());

    } else {
      fees = feesRepository.findFeesAtSpecificRevision(filter.getDealId(), revisionId);
      count = feesRepository.countFeesRevisions(filter.getDealId(), revisionId);
    }
    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");
    List<FeesDto> feesDto = new ArrayList<>();
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(fees);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_FEES, null);
    for (Fees fee : fees) {
      FeesDto feeGridDto = feesMapper.feesToFeesDto(fee);
      if (fee.getCurrency() != null) {
        Double equivalentInEuro = this.convertApprovedBudgetCurrency(fee.getApprovedBudgetInLcy(), euroRate,
            lastFxRates.get(fee.getCurrency().getName()));
        feeGridDto.setEquivalentInEuro(equivalentInEuro);
      }
      feeGridDto.setPermissionLevel(privilegeMap.getOrDefault(fee.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      feesDto.add(feeGridDto);
    }
    return new ResultListWrapper<>(count, feesDto);
  }
  @Override
  public ResultListWrapper<FeesModelDTO> getFeesPageModel(FeesFilterDto filter, PageRequest page,
                                                          SpecificationConfig specificationConfig, Integer revisionId) {

    Specification<Fees> specification = Specification.where(
            new EntitySpecification<>(this.feesSpecificationProvider.getFeesSpecification(filter, specificationConfig), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getFeesSpecification());

    List<Fees> fees;
    Long count;
    if (revisionId == 0) {
      fees = feesRepository.findAll(specification, page).getContent();
      count = filter.getDealId() == null ? feesRepository.count(specification) : feesRepository.countByDealId(filter.getDealId());
    } else {
      fees = feesRepository.findFeesAtSpecificRevision(filter.getDealId(), revisionId);
      count = feesRepository.countFeesRevisions(filter.getDealId(), revisionId);
    }

    List<FeesModelDTO> feesDto = fees.stream()
            .map(feesMapper::feesToFeesModelDto)
            .toList();

    return new ResultListWrapper<>(count, feesDto);
  }

  @Override
  public FeesTotalIndicators getFeesTotalIndicators(FeesFilterDto filter, SpecificationConfig specificationConfig) {

    Specification<Fees> specification = Specification.where(
        new EntitySpecification<>(this.feesSpecificationProvider.getFeesSpecification(filter, specificationConfig), specificationConfig));

    List<Fees> fees = feesRepository.findAll(specification);

    Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
    double euroRate = lastFxRates.get("EUR");

    FeesTotalIndicators feesTotalIndicators = new FeesTotalIndicators();
    double totalEquivalentInEuro = 0.0;
    for (Fees fee : fees) {
      FeesDto feeGridDto = feesMapper.feesToFeesDto(fee);
      feesTotalIndicators.addTotalApprovedBudgetInLcy(fee.getApprovedBudgetInLcy());
      feesTotalIndicators.addTotalInvoicedInLcy(feeGridDto.getInvoiced());
      feesTotalIndicators.addTotalPaidInFcy(feeGridDto.getPaidFcy());
      feesTotalIndicators.addTotalPaidInLcy(feeGridDto.getPaid());
      if (fee.getCurrency() != null) {
        totalEquivalentInEuro += this.convertApprovedBudgetCurrency(fee.getApprovedBudgetInLcy(), euroRate,
            lastFxRates.get(fee.getCurrency().getName()));
      }
    }
    feesTotalIndicators.setTotalEquivalentInEuro(totalEquivalentInEuro);
    return feesTotalIndicators;
  }

  @Override
  public FeesDto savePortfolioFees(FeesDto fees) throws DealNotFoundException {
    Deal deal = dealRepository.findDealByFundIdAndCompanyId(fees.getFund().getId(), fees.getCompany().getId());
    if (deal == null) {
      throw new DealNotFoundException();
    }

    Fees feesToSave = feesMapper.feesDtoToFees(fees);
    Date creationDate = (fees.getId() != null) ? feesRepository.findById(fees.getId()).map(Fees::getCreationDate).orElse(null) : new Date();
    feesToSave.setCreationDate(creationDate);

    if (!fees.getHistory().isEmpty()) {
      List<FeesHistory> histories = fees.getHistory().stream().map(feesMapper::feesHistoryDtoToFeesHistory).toList();
      feesToSave.setHistory((List<FeesHistory>) feesHistoryRepository.saveAll(histories));
    }

    if (fees.getDocuments() != null) {
      List<Document> documents = fees.getDocuments().stream().map(documentMapper::documentDtoToDocument).toList();
      documentService.removeStagingTagFromDocuments(documents);
      feesToSave.getDocuments().addAll(documents);
    }

    if (fees.getPaymentDetails() != null) {
      List<PaymentDetail> paymentDetails = fees.getPaymentDetails().stream().map(paymentDetailMapper::paymentDetailDtoToPaymentDetail)
          .toList();
      feesToSave.setPaymentDetails(paymentDetailRepository.saveAll(paymentDetails));
    }

    feesToSave.setDeal(deal);
    Fees savedFees = feesRepository.save(feesToSave);
    savedFees.setAdvisor(
        savedFees.getAdvisor() != null
            ? africinvestRepository.findById(savedFees.getAdvisor().getId()).orElse(null)
            : null
    );
    FeesDto feeDto = feesMapper.feesToFeesDto(savedFees);

    if (savedFees.getCurrency() != null) {
      Map<String, Double> lastFxRates = forexService.getRecentRates(new Date());
      Double euroRate = lastFxRates.get("EUR");
      Double currencyRate = lastFxRates.get(savedFees.getCurrency().getName());

      Double equivalentInEuro = this.convertApprovedBudgetCurrency(savedFees.getApprovedBudgetInLcy(), euroRate, currencyRate);
      feeDto.setEquivalentInEuro(equivalentInEuro);
    }

    return feeDto;
  }

  private Double convertApprovedBudgetCurrency(Double originalBudget, Double originalRate, Double currencyRate) {
    Double newRateCoeff = currencyRate != null ? originalRate / currencyRate : 0.0;
    return Double.isFinite(newRateCoeff) ? originalBudget * newRateCoeff : 0.0;
  }

  @Override
  public ResultListWrapper<FeesDto> getFilteredFees(FeesFilterDto filter, int page, int itemsPerPage) {
    List<Long> funds = new ArrayList<>();
    List<String> classifications = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> advisors = new ArrayList<>();

    for (AfricinvestEntityDto dto : filter.getFunds()) {
      funds.add(dto.getId());
    }
    for (ParameterDto dto : filter.getClassifications()) {
      classifications.add(dto.getValue());
    }

    for (AfricinvestEntityDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }

    for (AfricinvestEntityDto dto : filter.getAdvisors()) {
      advisors.add(dto.getId());
    }

    ResultListWrapper<Fees> fees = feesRepository.findFeesCustom(funds, companies, advisors, classifications,
        PageRequest.of(page - 1, itemsPerPage), true);
    List<FeesDto> feesDto = new ArrayList<>();
    for (Fees fee : fees.getResults()) {
      feesDto.add(feesMapper.feesToFeesDto(fee));
    }
    return new ResultListWrapper<>(fees.getCount(), feesDto);
  }

  @Override
  public void deleteFees(Long id) {
    Fees fees = feesRepository.findById(id).orElse(null);
    auditUtils.activateDealAudit(fees.getDeal());
    feesRepository.deleteById(id);
  }

  @Override
  public List<DealNameDto> getAllDealsWithSpecifiedFund() {
    DealSpecification dealSpecification = new DealSpecification(sessionBean.getUser(), "false", "all", workflowService, TRUE);
    SpecificationConfig specificationConfig = new SpecificationConfig();

    Specification<Deal> specification = Specification.where(new EntitySpecification<>(dealSpecification, specificationConfig));

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_FEES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_FEES));
    List<Deal> deals = dealRepository.findAll(specification.and(accessRightsDealSpecification));
    return deals.stream().filter(deal -> deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null)
        .map(deal -> dealOverviewMapper.dealToDealNameDto(deal)).collect(Collectors.toList());
  }

}
