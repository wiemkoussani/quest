package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyCustomIndicator;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.OtherCompanyParameter;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.company.CompanyCustomIndicatorDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.deal.*;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OtherAeParameterDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.company.CompanyCustomIndicatorRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.parameter.OtherCompanyParameterRepository;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSimpleParameterRepository;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.Deal.IDealCompanyOverviewService;
import com.africinvest.erp.service.Deal.IDealSourceService;
import com.africinvest.erp.service.Deliverables.IAiInsightsService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.IDealOpportunityListenerService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.africinvest.erp.enumerations.AiInsightEntityTypeEnum;


@Service
@RequiredArgsConstructor
public class DealCompanyOverviewServiceImpl implements IDealCompanyOverviewService {


  private final CompanyRepository companyRepository;

  private final OtherAEParameterMapper otherAEParameterMapper;

  private final CompanyCustomIndicatorRepository companyCustomIndicatorRepository;

  private final GICSParticipationRepository gicsParticipationRepository;

  private final LocationParticipationRepository locationParticipationRepository;

  private final OtherCompanyParameterRepository otherCompanyParameterRepository;

  private final DealRepository dealRepository;

  private final CompanyKeyDateRepository companyKeyDateRepository;

  private final KeyFiguresRepository keyFiguresRepository;

  private final InvestorMapper investorMapper;

  private final OtherDealParameterRepository otherDealParameterRepository;

  private final MainTermsRepository mainTermsRepository;

  private final ICApprovalMapper icApprovalMapper;

  private final IcApprovalRepository icApprovalRepository;

  private final ISubmittedFormService submittedFormService;

  private final SubmittedFormMapper submittedFormMapper;

  private final ICompanyUpdateService companyUpdateService;

  private final DealDynamicParameterRepository dealDynamicParameterRepository;

  private final AfricinvestEntityRepository africinvestEntityRepository;

  private final AuditUtils auditUtils;

  private final OverviewFieldsRepository overviewFieldsRepository;

  private final ParameterRepository parameterRepository;

  private final ParameterMapper parameterMapper;

  private final DealCompanyMapper dealCompanyMapper;

  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  private final DealOverviewMapper dealOverviewMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final GICSMapper gICSMapper;

  private final LocationMapper locationMapper;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final IDealSourceService dealSourceService;

  private final IDealOpportunityListenerService iDealOpportunityListenerService;

  private final ContactRepository contactRepository;

  private final DynamicLinkRepository dynamicLinkRepo;

  private final IAiInsightsService aiInsightsService;

  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final InvestmentEntityMapper investmentEntityMapper;

  @Override
  @Transactional
  public OverviewCompanyProfileDto saveCompanyProfile(Long dealId, OverviewCompanyProfileDto dto) {
    Optional<Deal> deal = dealRepository.findById(dealId);
    Company company =
        deal.isPresent() ? companyRepository.findById(deal.get().getCompany().getId()).orElse(null)
            : null;
    if (company != null) {
      auditUtils.activateDealAudit(company);
      deleteRemovedContactsDynamicLinks(dto, company);
      company = dealOverviewMapper.overviewCompanyProfileDtoToCompany(company, dto);
      saveCompanySector(company, dto.getSectors());
      saveCompanyCountriesOfOperations(company, dto.getCountriesOfOperations());
      saveOtherCompanyParameters(company, dto.getCompanyProfileparams());
      saveCompanyKeyDates(company, dto.getCompanyKeys());
      saveCompanyTags(company, dto.getTags());
      saveCompanyContacts(company, dto.getContacts());
      companyRepository.save(company);
      AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(
          company.getId());
      if (summary != null) {
        CompanyExtraDetails companyExtraDetails = new CompanyExtraDetails(company);
        summary.setExtraDetails(companyExtraDetails);
        africinvestEntitySummaryRepository.save(summary);
      }
      if (deal.get().getCompany().getParentGroup() != null) {
        deal.get().getCompany().setParentGroup(
            africinvestEntityRepository.findById(deal.get().getCompany().getParentGroup().getId())
                .get());
      }
    }
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
    return dealCompanyMapper.dealToOverviewCompanyProfileDto(deal.get());
  }

  private void deleteRemovedContactsDynamicLinks(OverviewCompanyProfileDto dto, Company company) {
    Set<AfricinvestEntity> oldContacts = getOldCompanyContacts(company);
    List<AfricinvestEntity> oldCompanyContactsDynamicLinksToBeRemoved = getOldOldCompanyContactsDynamicLinksToBeRemoved(oldContacts, dto);
    deleteCompanyProfileDynamicLink(company, oldCompanyContactsDynamicLinksToBeRemoved);
  }

  private void saveCompanyContacts(Company company, Set<AfricinvestEntityDto> contacts) {
    company.setContacts(
        contacts.stream().map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
            .collect(Collectors.toSet()));
    saveDealOverviewContactsDynamicLinks(company, contacts);
  }

  public Set<AfricinvestEntity> getOldCompanyContacts(Company company) {
    Set<AfricinvestEntity> oldContacts = company.getContacts();
    return oldContacts;
  }

  public List<AfricinvestEntity> getOldOldCompanyContactsDynamicLinksToBeRemoved(Set<AfricinvestEntity> oldContacts,
      OverviewCompanyProfileDto dto) {
    Set<AfricinvestEntityDto> contactsToSave = dto.getContacts();
    List<Long> contactsToSaveDynamicLinksIds = contactsToSave.stream().map(cont -> cont.getId()).toList();
    List<AfricinvestEntity> oldContactsToRemove = oldContacts.stream().filter(old -> !contactsToSaveDynamicLinksIds.contains(old.getId()))
        .toList();
    return oldContactsToRemove;
  }

  public void deleteCompanyProfileDynamicLink(Company company, List<AfricinvestEntity> oldContactsToRemove) {
    List<Long> contactsIds = oldContactsToRemove.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(contactsIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(company, summary);
    }
  }

  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary) {
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_Id(company.getId(), summary.getId());
        dynamicLinkRepo.deleteByContact_IdAndEntitySummary_Id(summary.getId(), company.getId());

      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_Id(company.getId(), summary.getId());
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_Id(summary.getId(), company.getId());
      }
    }
  }

  private void saveDealOverviewContactsDynamicLinks(Company company, Set<AfricinvestEntityDto> contacts) {
    if (company != null && contacts != null && !contacts.isEmpty()) {
      for (AfricinvestEntity africinvestEntity : company.getContacts()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(africinvestEntity.getId()).get();
        AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(company.getId()).get();
        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          saveDealOverviewContactDynamicLinks(summary, company, companyEntity);
        }
      }
    }
  }

  private void saveDealOverviewContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity) {
    Contact contact = contactRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndCompany_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            company.getId(),
            LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(),
            "ESG");

    DynamicLink savedCompanyDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndContact_IdAndLinkTypeAndTypeIdentifier(
            company.getId(),
            summary.getId(),
            LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(),
            "ESG");

    if (savedCompanyDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              contact,
              companyEntity,
              LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              contact.getFullName(),
              AfricinvestEntityEnumType.CONTACT,
              "ESG");

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              summary,
              LinkTypeScopeEnum.COMPANY_KEY_CONTACT.getLabelKey(),
              LinkTypeEnum.COMPANY_MAIN_CONTACT.getLabelKey(),
              company.getName(),
              AfricinvestEntityEnumType.COMPANY,
              "ESG");
      dynamicLinkRepo.save(dynamicLink);
    }
  }


  private void saveCompanyTags(Company company, List<AfricinvestEntityDto> tags) {
    company.getTags().clear();
    companyUpdateService.updateCompanyTags(company, tags);
  }

  @Transactional
  @Override
  public CompanySizeDto saveCompanySizeAndUpdateDealLastChangeDateForGptInsight(Long dealId, CompanySizeDto dto) {
    CompanySizeDto companySizeDto = this.saveCompanySize(dealId, dto);
    this.updateDealLastChangeDateForGptInsight(dealId);
    return companySizeDto;
  }

  @Override
  @Transactional
  public CompanySizeDto saveCompanySize(Long dealId, CompanySizeDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.companySizeDtoToDeal(deal, dto);
      saveDealKeyFigures(deal, dto.getKeyFigures());
      saveCompanyCustomIndicators(deal.getCompany(), dto.getCompanyCustomIndicators());
      saveCustomKeyFigures(deal, dto.getCustomKeyFigures());
      accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
    }
    return dealCompanyMapper.dealToCompanySizeDto(deal);
  }

  @Override
  @Transactional
  public DealInfoDto saveDealInfo(Long c, Long dealId, DealInfoDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.dealInfoDtoToDeal(deal, dto);
      deal.setSellers(dto.getSellers().stream()
          .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
          .collect(Collectors.toSet()));
      deal.setInterestedLPs(
          dto.getInterestedLPs().stream().map(investorMapper::investorNameDtoToInvestor)
              .collect(Collectors.toList()));
      deal.setAllctCrit(dto.getAllocationCriteria());
      deal.setSingleCountryInvest(dto.getSingleCountryInvest());
      this.updateCompanyCountriesParticipation(deal.getCompany(), dto.getCountriesOfOperations());
      dealSourceService.saveDealSources(deal, dto.getDealSources());
      this.saveOtherDealParameters(deal, dto.getDealInfoparams());
      this.saveCustomDealInfo(deal, dto.getCustomDealInfo());
      if (dto.getOperationType() != null
          && dto.getOperationType().getId() == null) {
        dto.getOperationType().setType(ParameterTypeEnum.OTHER_OPERATION_TYPE);
        deal.setOperationType(
            parameterRepository.save(
                parameterMapper.parameterDtoToParameter(dto.getOperationType())));
      }
    }
    Deal savedDeal = dealRepository.save(deal);
    iDealOpportunityListenerService.updateDealsOpportunity(savedDeal);
    return dealCompanyMapper.dealToDealInfoDto(savedDeal);
  }

  private void updateCompanyCountriesParticipation(Company company,
      List<LocationParticipationDto> locationParticipationDtos) {
    if (company.getCountriesParticipationOfOperations() != null) {
      List<LocationParticipation> locationsParticipation = new ArrayList<LocationParticipation>();
      List<Location> locations = new ArrayList<Location>();
      Location location;
      LocationParticipation locationParticipation;
      for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
        locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
            locationParticipationDto);
        location = locationMapper.locationDtoToLocation(locationParticipationDto.getLocationDto());
        locationsParticipation.add(locationParticipationRepository.save(locationParticipation));
        locations.add(location);
      }
      company.getCountriesParticipationOfOperations().clear();
      company.getCountriesOfOperations().clear();
      company.getCountriesParticipationOfOperations().addAll(locationsParticipation);
      company.getCountriesOfOperations().addAll(locations);

    }
  }

  @Override
  @Transactional
  public OverviewMainTermsDto saveOverviewMainTerms(Long companyId, Long dealId,
      OverviewMainTermsDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.overviewMainTermsDtoToDeal(deal, dto);
      saveDynamicMainTerms(deal, dto.getMainTerms());
      accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
    }
    iDealOpportunityListenerService.updateDealsOpportunity(deal);
    return dealCompanyMapper.dealToMainTermsDto(deal);
  }

  @Transactional
  @Override
  public OverviewIcApprovalDto saveOverviewIcApprovalAndUpdateDealLastChangeDateForGptInsight(Long dealId, OverviewIcApprovalDto dto) {
    OverviewIcApprovalDto overviewIcApprovalDto = this.saveOverviewIcApproval(dealId, dto);
    this.updateDealLastChangeDateForGptInsight(dealId);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
    return overviewIcApprovalDto;
  }

  @Override
  @Transactional
  public OverviewIcApprovalDto saveOverviewIcApproval(Long dealId, OverviewIcApprovalDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.overviewIcApprovalDtoToDeal(deal, dto);
      saveDynamicIcApprovals(deal, dto.getIcApprovals());
    }
    return dealCompanyMapper.dealToIcApprovalOverviewDto(deal);
  }


  @Transactional
  @Override
  public MultiplesDto saveOverviewMultiplesAndUpdateDealLastChangeDateForGptInsight(Long dealId, MultiplesDto dto) {
    MultiplesDto multiplesDto = this.saveOverviewMultiples(dealId, dto);
    this.updateDealLastChangeDateForGptInsight(dealId);
    return multiplesDto;
  }

  @Override
  @Transactional
  public MultiplesDto saveOverviewMultiples(Long dealId, MultiplesDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.multiplesDtoToDeal(deal, dto);
      saveDealDynamicParameter(deal, dto.getValuationAtEntry());
      saveCustomValuationAtEntry(deal, dto.getCustomValuationAtEntry());
      accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
    }
    return dealCompanyMapper.dealToMultiplesDto(deal);
  }

  @Override
  @Transactional
  public MainInformationsDto saveOverviewMainInformations(Long dealId, MainInformationsDto dto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      auditUtils.activateDealAudit(deal);
      updateInvestmentEntities(deal, dto);
      dealOverviewMapper.mainInformationsDtoToDeal(deal, dto);
    }
    iDealOpportunityListenerService.updateDealsOpportunity(deal);
    return dealCompanyMapper.dealToMainInformationsDto(deal);
  }


  public void updateInvestmentEntities(Deal deal, MainInformationsDto dto) {
    Set<InvestmentEntity> investmentEntitiesToBeRemoved = deal.getCoInvestments().stream()
        .filter(investment -> contains(dto.getCoInvestmentEntities(), investment)).collect(Collectors.toSet());
    investmentEntityRepository.deleteAll(investmentEntitiesToBeRemoved);
    List<InvestmentEntity> investmentEntities = dto.getCoInvestmentEntities().stream()
        .map(investmentEntityMapper::investmentEntityDtoToInvestmentEntity).collect(Collectors.toList());
    deal.getCoInvestments().clear();
    investmentEntityRepository.saveAll(investmentEntities).forEach(deal.getCoInvestments()::add);
  }

  public boolean contains(List<InvestmentEntityDto> investmentEntities, InvestmentEntity investmentEntity) {
    return investmentEntity.getId() != null && investmentEntities.stream()
        .filter(investment -> investmentEntity.getId().equals(investment.getId())).findFirst().isPresent();
  }

  @Override
  @Transactional
  public CashInOutDto saveOverviewCashInCashOut(Long dealId, CashInOutDto dto) {
    return saveOverviewCashInCashOut(dealId, dto, Boolean.FALSE);
  }

  @Override
  @Transactional
  public CashInOutDto saveOverviewCashInCashOut(Long dealId, CashInOutDto dto, Boolean importFlag) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      dealOverviewMapper.cashInOutDtoToDeal(deal, dto);
      accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, dealId);
      if (Boolean.FALSE.equals(importFlag)) {
        iDealOpportunityListenerService.updateDealsOpportunity(deal);
      }
    }
    return dealCompanyMapper.dealToCashInOutDto(deal);
  }

  @Override
  @Transactional
  public SubmittedFormDto saveOverviewCustomFields(Long dealId, SubmittedFormDto dto) {
    Deal deal = dealRepository.findById(dealId).get();
    if (dto != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(dto);
      deal.setSubmittedForm(submittedForm);
    }
    iDealOpportunityListenerService.updateDealsOpportunity(deal);
    return submittedFormMapper.submittedFormToSubmittedFormDto(deal.getSubmittedForm());
  }


  private void saveDynamicIcApprovals(Deal deal, Set<IcApprovalDto> icApprovalDtos) {
    deal.getIcApprovals().clear();
    List<IcApproval> approvals = new ArrayList<IcApproval>();
    approvals = icApprovalDtos.stream().map(icApprovalMapper::icApprovalDtoToIcApproval)
        .collect(Collectors.toList());
    approvals.forEach(icApproval -> icApproval.setDeal(deal));
    deal.setIcApprovals((List<IcApproval>) icApprovalRepository.saveAll(approvals));

  }


  private void saveDynamicMainTerms(Deal deal, List<MainTermDto> mainTermDtos) {
    List<MainTerm> mainTerms = new ArrayList<MainTerm>();
    deal.getMainTerms().clear();
    mainTerms = mainTermDtos.stream().map(dealCompanyParametersMapper::mainTermDtoToMainTerm)
        .collect(Collectors.toList());
    mainTerms.stream().forEach(mainTerm -> mainTerm.setDeal(deal));
    deal.setMainTerms(CollectionUtils.toList(mainTermsRepository.saveAll(mainTerms)));
  }

  private void saveOtherDealParameters(Deal deal, List<OtherAeParameterDto> otherAeParameterDtos) {
    deal.getOtherDealParameters().clear();
    if (deal.getOtherDealParameters() != null) {
      List<OtherDealParameter> dealParams = new ArrayList<OtherDealParameter>();
      OtherDealParameter param;
      dealParams = otherAeParameterDtos.stream()
          .map(otherAEParameterMapper::otherAeParameterDtoToOtherDealParameter)
          .collect(Collectors.toList());
      dealParams.stream().forEach(dealParam -> dealParam.setDeal(deal));
      deal.setOtherDealParameters(
          CollectionUtils.toList(otherDealParameterRepository.saveAll(dealParams)));
    }
  }

  private void saveDealKeyFigures(Deal deal, List<KeyFiguresDto> keyFiguresDtos) {
    if (keyFiguresDtos != null && keyFiguresDtos.size() > 0) {
      List<KeyFigures> keyFiguresList = new ArrayList<KeyFigures>();
      for (KeyFiguresDto keyFiguresDto : keyFiguresDtos) {
        KeyFigures keyFigures = dealCompanyParametersMapper.keyFiguresDtoToKeyFigures(
            keyFiguresDto);
        keyFigures.setDeal(deal);
        keyFiguresList.add(keyFigures);
      }
      deal.getKeyFigures().clear();
      deal.getKeyFigures()
          .addAll(CollectionUtils.toList(keyFiguresRepository.saveAll(keyFiguresList)));
    }
  }

  private void saveCustomKeyFigures(Deal deal, SubmittedFormDto dto) {
    if (dto != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(dto);
      deal.setCustomKeyFigures(submittedForm);
    }
  }

  private void saveCustomValuationAtEntry(Deal deal, SubmittedFormDto dto) {
    if (dto != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(dto);
      deal.setCustomValuationAtEntry(submittedForm);
    }
  }

  private void saveCustomDealInfo(Deal deal, SubmittedFormDto dto) {
    if (dto != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(dto);
      deal.setCustomDealInfo(submittedForm);
    }
  }

  private void saveCompanyCustomIndicators(Company company,
      ArrayList<CompanyCustomIndicatorDto> customIndicatorDtos) {
    company.getCustomIndicators().clear();
    if (company.getCustomIndicators() != null) {
      List<CompanyCustomIndicator> companyIndicators = new ArrayList<CompanyCustomIndicator>();
      CompanyCustomIndicator indicator;
      for (CompanyCustomIndicatorDto customIndicator : customIndicatorDtos) {
        indicator = dealCompanyMapper.companyCustomIndicatorDtoToCompanyCustomIndicator(
            customIndicator);
        indicator.setCompany(company);
        companyIndicators.add(indicator);
      }
      company.getCustomIndicators()
          .addAll(
              CollectionUtils.toList(companyCustomIndicatorRepository.saveAll(companyIndicators)));

    }
  }

  private void saveCompanySector(Company company,
      List<GICSParticipationDto> sectorsParticipationDto) {
    if (company.getSectorsParticipation() != null) {
      List<GICSParticipation> sectorsParticipation = new ArrayList<GICSParticipation>();
      List<GICS> sectors = new ArrayList<GICS>();
      GICS sector;
      GICSParticipation sectorParticipation;
      for (GICSParticipationDto sectorParticipationDto : sectorsParticipationDto) {
        sectorParticipation = gICSMapper.gicsParticipationDtoToGICSParticipation(
            sectorParticipationDto);
        sector = gICSMapper.gicsDtoToGICS(sectorParticipationDto.getSectorDto());
        sectorsParticipation.add(gicsParticipationRepository.save(sectorParticipation));
        sectors.add(sector);
      }
      company.getSectorsParticipation().clear();
      company.getSectors().clear();
      company.getSectorsParticipation().addAll(sectorsParticipation);
      company.getSectors().addAll(sectors);
      companyRepository.save(company);
    }
  }

  private void saveCompanyCountriesOfOperations(Company company,
      List<LocationParticipationDto> locationParticipationDtos) {
    if (company.getCountriesParticipationOfOperations() != null) {
      List<LocationParticipation> locationsParticipation = new ArrayList<LocationParticipation>();
      List<Location> locations = new ArrayList<Location>();
      Location location;
      LocationParticipation locationParticipation;
      for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
        locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(
            locationParticipationDto);
        location = locationMapper.locationDtoToLocation(locationParticipationDto.getLocationDto());
        locationsParticipation.add(locationParticipationRepository.save(locationParticipation));
        locations.add(location);
      }
      company.getCountriesParticipationOfOperations().clear();
      company.getCountriesOfOperations().clear();
      company.getCountriesParticipationOfOperations().addAll(locationsParticipation);
      company.getCountriesOfOperations().addAll(locations);

    }
  }

  private void saveOtherCompanyParameters(Company company,
      List<OtherAeParameterDto> otherAeParameterDtos) {
    company.getOtherCompanyParameters().clear();
    if (company.getOtherCompanyParameters() != null) {
      List<OtherCompanyParameter> companyParams = new ArrayList<OtherCompanyParameter>();
      OtherCompanyParameter param;
      for (OtherAeParameterDto otherParam : otherAeParameterDtos) {
        param = otherAEParameterMapper.otherAeParameterDtoToOtherCompanyParameter(otherParam);
        param.setCompany(company);
        companyParams.add(param);
      }
      company.getOtherCompanyParameters()
          .addAll(CollectionUtils.toList(otherCompanyParameterRepository.saveAll(companyParams)));

    }
  }

  private void saveCompanyKeyDates(Company company, List<CompanyKeyDateDto> companyKeyDateDtos) {
    company.getCompanyKeyDates().clear();
    if (company.getCompanyKeyDates() != null) {
      List<CompanyKeyDate> companyKeyDates = new ArrayList<CompanyKeyDate>();
      CompanyKeyDate companyKeyDate;
      for (CompanyKeyDateDto companyKeyDateDto : companyKeyDateDtos) {
        companyKeyDate = dealCompanyParametersMapper.companyKeyDateDtoToCompanyKeyDate(
            companyKeyDateDto);
        companyKeyDate.setCompany(company);
        companyKeyDates.add(companyKeyDate);
      }
      company.getCompanyKeyDates()
          .addAll(CollectionUtils.toList(companyKeyDateRepository.saveAll(companyKeyDates)));

    }
  }


  private void saveDealDynamicParameter(Deal deal,
      List<DealDynamicParameterDto> dealDynamicParameterDtos) {
    if (dealDynamicParameterDtos != null && dealDynamicParameterDtos.size() > 0) {
      List<DealDynamicParameter> dealDynamicParameterList = new ArrayList<DealDynamicParameter>();
      for (DealDynamicParameterDto dto : dealDynamicParameterDtos) {
        DealDynamicParameter dealDynamicParameter = dealCompanyParametersMapper.dealDynamicParameterDtoToDealDynamicParameter(
            dto);
        dealDynamicParameter.setDeal(deal);
        dealDynamicParameterList.add(dealDynamicParameter);
      }
      deal.getValuationAtEntries().clear();
      deal.getValuationAtEntries().addAll(
          CollectionUtils.toList(dealDynamicParameterRepository.saveAll(dealDynamicParameterList)));
    }
  }

  @Transactional
  public void updateDealLastChangeDateForGptInsight(Long dealId) {
    aiInsightsService.updateLastEntityUpdateByEntityIdAndEntityType(dealId, AiInsightEntityTypeEnum.DEAL);
  }
}
