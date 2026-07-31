package com.africinvest.erp.service.impl.Fund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fund.ActionParametersDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.fundRaising.*;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsFundRaisingSpecification;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.fund.ActionRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingServiceImpl implements IFundRaisingService {

  public static final int PAGE_SIZE = 20;
  private final IParameterService parameterService;

  private final FundRaisingRepository fundRaisingRepo;

  private final FundRaisingMapper fundRaisingMapper;

  private final FundRepository fundRepo;

  private final InvestorRepository investorRepo;
  private final InvestorVehicleRepository investorVehicleRepository;

  private final AfricinvestEntityRepository africinvestEntityRepository;


  private final ActionRepository actionRepo;

  private final AIUserRepository userRepository;

  private final IAfricinvestEntityService africinvestEntityService;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final AIUserMapper aiUserMapper;

  private final CompanyMapper companyMapper;

  private final ContactMapper contactMapper;

  private final IParameterTypesService parameterTypesService;

  private final BankAccountRepository bankRepository;

  private final IContactDynamicLinkService iContactDynamicLinkService;

  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;

  private final DynamicLinkRepository dynamicLinkRepository;
  private final IFundRaisingSpecificationProvider fundRaisingSpecificationProvider;

  private final IAccessRightsDefaultService accessRightsDefaultService;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  @Override
  @Transactional
  public FundRaisingParametersDto getFundRaisingParameters() {
    FundRaisingParametersDto param = new FundRaisingParametersDto();
    param.setFundRaisingStatus(parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_RAISING_STATUS));
    param.setTemperature(parameterService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    param.setInvestors(this.getInvestors());
    param.setFunds(this.getFunds());
    return param;
  }

  public List<AfricinvestEntityDto> getInvestors() {
    List<AfricinvestEntityDto> entities = africinvestEntityService.getEntitySummariesByTypes("%",
        Arrays.asList(AfricinvestEntityEnumType.INVESTOR));
    return entities;
  }

  public List<AfricinvestEntityDto> getFunds() {
    List<AfricinvestEntityDto> entities = africinvestEntityService.getEntitySummariesByTypes("%",
        Arrays.asList(AfricinvestEntityEnumType.FUND));
    return entities;
  }

  @Override
  @Transactional
  public FundRaisingDto saveFundRaising(FundRaisingDto fRaising) {
    FundRaising fundRaisingDom = fundRaisingMapper.fundRaisingDtoToFundRaising(fRaising);
    activateAuditForRelatedEntities(fRaising);

    List<Contact> oldContactsLeads = new ArrayList<>();
    List<AfricinvestEntity> oldPlacementAgents = new ArrayList<>();
    if (fundRaisingDom.getId() != null) {
      FundRaising originalFundRaisingDom = fundRaisingRepo.findById(fundRaisingDom.getId()).orElse(null);
      fundRaisingDom.setCreationDate(originalFundRaisingDom.getCreationDate());
      oldContactsLeads.addAll(originalFundRaisingDom.getLeadContacts());
      oldPlacementAgents.addAll(originalFundRaisingDom.getPlacementAgent());

    } else {
      fundRaisingDom.setCreationDate(new Date());
    }
    fundRaisingDom = fundRaisingRepo.save(fundRaisingDom);

    if (fRaising.getSource() == null) {
      fRaising.setSource(new ArrayList<>());
    }
    fundRaisingDom.setSource(fRaising.getSource().stream().map(aiUserMapper::aiUserDtoToAIUser).collect(Collectors.toList()));

    if (fRaising.getLeadContacts() == null) {
      fRaising.setLeadContacts(new ArrayList<>());
    }
    fundRaisingDom.setLeadContacts(
        fRaising.getLeadContacts().stream().map(contactMapper::contactNameDtoToContact).collect(Collectors.toList()));

    if (fRaising.getPlacementAgent() == null) {
      fRaising.setPlacementAgent(new ArrayList<>());
    }
    fundRaisingDom.setPlacementAgent(fRaising.getPlacementAgent().stream()
        .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity).collect(Collectors.toList()));

    if (fRaising.getActions() == null) {
      fRaising.setActions(new ArrayList<>());
    }
    fundRaisingDom.setActions(fRaising.getActions().stream().map(companyMapper::actionDtoToAction).collect(Collectors.toList()));
    FundRaising finalFundRaisingDom = fundRaisingDom;
    fundRaisingDom.getActions().forEach(action -> action.setFundRaising(finalFundRaisingDom));
    actionRepo.saveAll(fundRaisingDom.getActions());

    updateLeadContactsLinks(oldContactsLeads, fundRaisingDom);
    updatePlacementAgentsLinks(oldPlacementAgents, fundRaisingDom);
    fundRaisingDom = fundRaisingRepo.save(fundRaisingDom);

    if (fundRaisingDom.getInvestor() != null || fundRaisingDom.getInvestorVehicle() != null) {
      Investor investor;
      if (fundRaisingDom.getInvestor() != null) {
        investor = investorRepo.findById(fundRaisingDom.getInvestor().getId()).orElse(null);
        fundRaisingDom.setInvestor(investor);
      } else {
        InvestorVehicle investorVehicle = investorVehicleRepository.findById(fundRaisingDom.getInvestorVehicle().getId()).orElse(null);
        fundRaisingDom.setInvestorVehicle(investorVehicle);
        investor = investorVehicle;
      }
      addFundRaisingToInvestor(investor, fundRaisingDom);
      String investorName = africinvestEntitySummaryRepository.findById(investor.getId()).orElse(null).getName();
      AfricinvestEntitySummary fundRaisingSummary = new AfricinvestEntitySummary(fundRaisingDom.getId(),
          fundRaisingDom.getFundName().getShortName() + "_" + investorName, AfricinvestEntityEnumType.FUNDRAISING, "FUNDRAISING");
      fundRaisingSummary.setAfricinvestEntity(fundRaisingDom);
      africinvestEntitySummaryRepository.save(fundRaisingSummary);
      saveFundRaisingPlacementAgentDynamicLinks(fundRaisingDom);
      saveFundRaisingLoadContactsDynamicLinks(fundRaisingDom);
      FundRaisingDto savedDto = this.getFundRaisingDtoAndSetPermissionLevel(fundRaisingDom);
      return savedDto;
    }

    return null;
  }

  public void activateAuditForRelatedEntities(FundRaisingDto fRaising) {
    if (fRaising.getFundName() != null) {
      Fund fund = fundRepo.findById(fRaising.getFundName().getId()).orElse(null);
      fund.setAuditField(!fund.isAuditField());
    }
    if (fRaising.getInvestor() != null) {
      Investor investor = investorRepo.findById(fRaising.getInvestor().getId()).orElse(null);
      investor.setAuditField(!investor.getAuditField());
      investorRepo.save(investor);
    }
    if (fRaising.getInvestorVehicle() != null) {
      InvestorVehicle investorVehicle = investorVehicleRepository.findById(fRaising.getInvestorVehicle().getId()).orElse(null);
      investorVehicle.setAuditField(!investorVehicle.getAuditField());
      investorVehicleRepository.save(investorVehicle);
    }
  }

  public void addFundRaisingToInvestor(Investor investor, FundRaising fundRaisingDom) {
    boolean fundExist = false;
    for (FundRaising fundRaising : investor.getFundRaising()) {
      if (Objects.equals(fundRaising.getId(), fundRaisingDom.getId())) {
        fundExist = true;
        break;
      }
    }
    if (!fundExist) {
      investor.getFundRaising().add(fundRaisingDom);
      investorRepo.save(investor);
    }
  }

  public void updatePlacementAgentsLinks(List<AfricinvestEntity> fundRaisingAgents, FundRaising fundRaisingToBeSave) {
    List<AfricinvestEntity> oldPlacementAgents = getOldEntities(fundRaisingAgents);
    List<AfricinvestEntity> agentsToRemove = getEntitiesToRemove(oldPlacementAgents, fundRaisingToBeSave.getPlacementAgent());
    deleteEntityDynamicLinks(fundRaisingToBeSave, agentsToRemove, LinkTypeScopeEnum.FUNDRAISING_AGENT.getLabelKey(),
        LinkTypeEnum.FUNDRAISING_AGENT.getLabelKey());
  }

  public void updateLeadContactsLinks(List<Contact> fundRaisingContactsLeads, FundRaising fundRaisingToBeSave) {
    List<Long> ids = fundRaisingContactsLeads.stream().map(contact -> contact.getId()).collect(Collectors.toList());
    List<Long> newIds = fundRaisingToBeSave.getLeadContacts().stream().map(contact -> contact.getId()).collect(Collectors.toList());
    List<Long> mergedIds = new ArrayList<>(ids);
    mergedIds.addAll(newIds);
    List<AfricinvestEntity> africinvestEntitiesList = africinvestEntityRepository.findAllByIdIn(mergedIds);
    List<AfricinvestEntity> oldAfricinvestEntitiesList = africinvestEntitiesList.stream().filter(contact -> ids.contains(contact.getId()))
        .collect(Collectors.toList());
    List<AfricinvestEntity> newAfricinvestEntitiesList = africinvestEntitiesList.stream()
        .filter(contact -> newIds.contains(contact.getId())).collect(Collectors.toList());
    List<AfricinvestEntity> oldContactLeads = getOldEntities(oldAfricinvestEntitiesList);
    List<AfricinvestEntity> leadsToRemove = getEntitiesToRemove(oldContactLeads, newAfricinvestEntitiesList);
    deleteEntityDynamicLinks(fundRaisingToBeSave, leadsToRemove, LinkTypeScopeEnum.FUNDRAISING_AGENT.getLabelKey(),
        LinkTypeEnum.FUNDRAISING_LEAD_AGENT.getLabelKey());
  }

  public List<AfricinvestEntity> getOldEntities(List<AfricinvestEntity> currentEntities) {
    return currentEntities != null ? new ArrayList<>(currentEntities) : new ArrayList<>();
  }

  public List<AfricinvestEntity> getEntitiesToRemove(List<AfricinvestEntity> oldEntities, List<AfricinvestEntity> newEntities) {
    Set<Long> newEntityIds = newEntities.stream().map(AfricinvestEntity::getId).collect(Collectors.toSet());
    return oldEntities.stream().filter(oldEntity -> !newEntityIds.contains(oldEntity.getId())).collect(Collectors.toList());
  }

  public void deleteEntityDynamicLinks(FundRaising fundRaising, List<AfricinvestEntity> entitiesToRemove, String linkType,
      String linkSubType) {
    List<Long> entityIdsToRemove = entitiesToRemove.stream().map(AfricinvestEntity::getId).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(entityIdsToRemove);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(fundRaising, summary, linkType, linkSubType);
    }
  }

  private void deleteDynamicLinks(FundRaising fundRaising, AfricinvestEntitySummary summary, String linkType, String linkSubType) {
    if (fundRaising != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteFundRaisingToContactDynamicLinksWithLinkType(fundRaising, summary, linkType, linkSubType);
      }
      if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        iContactDynamicLinkService.deleteFundRaisingToContactDynamicLinksWithLinkType(fundRaising, summary, linkType, linkSubType);
      }
    }
  }

  private void saveFundRaisingLoadContactsDynamicLinks(FundRaising fundRaising) {
    List<Long> ids = fundRaising.getLeadContacts().stream().map(contact -> contact.getId()).collect(Collectors.toList());
    List<AfricinvestEntity> africinvestEntitiesList = africinvestEntityRepository.findAllByIdIn(ids);
    saveDynamicLinks(fundRaising, africinvestEntitiesList, LinkTypeScopeEnum.FUNDRAISING_AGENT.getLabelKey(),
        LinkTypeEnum.FUNDRAISING_LEAD_AGENT.getLabelKey(), DynamicLinkTypeIdentifierEnum.FUNDRAISING_LEAD_AGENT.getLabelKey());
  }

  private void saveFundRaisingPlacementAgentDynamicLinks(FundRaising fundRaising) {
    saveDynamicLinks(fundRaising, fundRaising.getPlacementAgent(), LinkTypeScopeEnum.FUNDRAISING_AGENT.getLabelKey(),
        LinkTypeEnum.FUNDRAISING_AGENT.getLabelKey(), DynamicLinkTypeIdentifierEnum.FUNDRAISING_AGENT.getLabelKey());
  }

  private void saveDynamicLinks(FundRaising fundRaising, List<AfricinvestEntity> entities, String linkType, String linkSubType,
      String typeIdentifier) {
    List<Long> entityIds = entities.stream().map(AfricinvestEntity::getId).collect(Collectors.toList());
    entityIds.add(fundRaising.getId());
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(entityIds);
    Map<Long, AfricinvestEntitySummary> summariesMap = summaries.stream()
        .collect(Collectors.toMap(AfricinvestEntitySummary::getId, Function.identity()));

    for (AfricinvestEntity entity : entities) {
      AfricinvestEntitySummary summaryRelated = summariesMap.get(entity.getId());
      if (summaryRelated != null) {
        switch (summaryRelated.getType()) {
          case CONTACT:
            saveFundRaisingPlacementAgentContactDynamicLinks(summaryRelated, fundRaising, summariesMap.get(fundRaising.getId()), linkType,
                linkSubType, typeIdentifier);
            break;
          case COMPANY:
            saveFundRaisingPlacementAgentCompanyDynamicLinks(summaryRelated, fundRaising, summariesMap.get(fundRaising.getId()), linkType,
                linkSubType, typeIdentifier);
            break;
          default:
            break;
        }
      }
    }
  }

  private void saveFundRaisingPlacementAgentContactDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String typeIdentifier) {
    iContactDynamicLinkService.saveFundraisingToContactDynamicLinks(summary, fundRaising, entitySummary, linkType, linkSubType,
        typeIdentifier);
  }

  private void saveFundRaisingPlacementAgentCompanyDynamicLinks(AfricinvestEntitySummary summary, FundRaising fundRaising,
      AfricinvestEntitySummary entitySummary, String linkType, String linkSubType, String typeIdentifier) {
    iCompanyDynamicLinkService.saveFundraisingToCompanyDynamicLinks(summary, fundRaising, entitySummary, linkType, linkSubType,
        typeIdentifier);
  }

  @Override
  @Transactional
  public FundRaisingDto getFundRaisingById(Long fundRaisingId, Integer revisionNumber) {
    FundRaising fundRaising = findFundRaisingFromRepository(fundRaisingId, revisionNumber);
    FundRaisingDto dto = getFundRaisingDtoAndSetPermissionLevel(fundRaising);
    return dto;
  }

  private FundRaising findFundRaisingFromRepository(Long fundRaisingId, Integer revisionNumber) {
    FundRaising fundRaising;
    if (revisionNumber == null) {
      fundRaising = fundRaisingRepo.findById(fundRaisingId).orElse(null);
    } else {
      fundRaising = fundRaisingRepo.findRevision(fundRaisingId, revisionNumber).get().getEntity();
    }
    return fundRaising;
  }

  private List<FundRaising> findAllFundRaising(PageRequest page) {
    return fundRaisingRepo.findAll(page).getContent();
  }


  @Override
  @Transactional(readOnly = true)
  public List<String> getAllFundRaisingNamesForModel() {
    return getFundRaisingsForModel()
            .stream()
            .map(fr -> fr.getFundName() != null ? fr.getFundName().getShortName() : null)
            .filter(name -> name != null && !name.isBlank())
            .distinct()
            .sorted()
            .toList();
  }

  private List<FundRaising> getFundRaisingsForModel() {
    FundRaisingFilterDto filter = new FundRaisingFilterDto();
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");

    Specification<FundRaising> specification = Specification.where(
                    new EntitySpecification<>(
                            fundRaisingSpecificationProvider.getFundRaisingSpecification(filter, specificationConfig),
                            specificationConfig))
            .and(accessRightsSpecificationService.getFundraisingSpecification());

    try {
      return fundRaisingRepo.findAll(specification).stream().toList();
    } catch (Exception e) {
      throw new RuntimeException("Failed to execute fund raising query using specifications.", e);
    }
  }
  @Override
  @Transactional
  public ResultListWrapper<FundRaisingGridDto> getFundRaisingPage(int pageNumber, int itemPerPage, String sortParam) {

    List<FundRaising> fundRaisings = findAllFundRaising(PageRequest.of(pageNumber - 1, itemPerPage, Sort.by(Direction.DESC, sortParam)));

    List<FundRaisingGridDto> fundRaisingGridDto = new ArrayList<>();
    long debut = System.currentTimeMillis();
    for (FundRaising fundRaising : fundRaisings) {
      fundRaisingGridDto.add(fundRaisingMapper.fundRaisingToFundRaisingGridDto(fundRaising));
    }
    System.out.println("execution time");
    System.out.println(System.currentTimeMillis() - debut);
    Long count = fundRaisingRepo.count();
    return new ResultListWrapper<>(count, fundRaisingGridDto);
  }

  @Override
  public ResultListWrapper<FundRaisingGridDto> getFundRaisingPage(FundRaisingFilterDto filter, PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<FundRaising> specification = null;
    if (specificationConfig != null) {
      specification = Specification.where(
          new EntitySpecification<>(this.fundRaisingSpecificationProvider.getFundRaisingSpecification(filter, specificationConfig),
              specificationConfig));
      AccessRightsFundRaisingSpecification accessRightsFundRaisingSpecification = accessRightsSpecificationService.getFundraisingSpecification();
      specification = specification.and(accessRightsFundRaisingSpecification);
    }
    List<FundRaising> fundRaisingList = findFundRaisingPageFromRepository(specification, page, filter, revisionId);

    List<FundRaisingGridDto> fundRaisingGridDto = getFundRaisingGridDtoAndSetPermissionLevel(fundRaisingList);
    Long count = countFundRaising(specification, filter, revisionId);
    return new ResultListWrapper<>(count, fundRaisingGridDto);
  }

  @Override
  public List<FundRaisingModelDTO> getFundRaisingPageModel(Long investorId) {

    // Populate filter correctly using AfricinvestEntityDto
    AfricinvestEntityDto investorDto = new AfricinvestEntityDto();
    investorDto.setId(investorId);

    FundRaisingFilterDto filter = new FundRaisingFilterDto();
    filter.setInvestor(List.of(investorDto));

    SpecificationConfig specConfig = new SpecificationConfig("creationDate", "DESC", "", "");

    Specification<FundRaising> specification = Specification.where(
            new EntitySpecification<>(
                    fundRaisingSpecificationProvider.getFundRaisingSpecification(filter, specConfig),
                    specConfig
            )
    ).and(accessRightsSpecificationService.getFundraisingSpecification());

    PageRequest pageRequest = PageRequest.of(0, Integer.MAX_VALUE);

    return fundRaisingRepo.findAll(specification, pageRequest)
            .getContent()
            .stream()
            .map(fundRaisingMapper::fundRaisingToFundRaisingModelDTO)
            .toList();
  }

  private List<FundRaising> getFundRaisingList(FundRaisingFilterDto filter, PageRequest page,
                                               SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<FundRaising> specification = null;
    if (specificationConfig != null) {
      specification = Specification.where(
              new EntitySpecification<>(this.fundRaisingSpecificationProvider.getFundRaisingSpecification(filter, specificationConfig),
                      specificationConfig));
      AccessRightsFundRaisingSpecification accessRightsFundRaisingSpecification = accessRightsSpecificationService.getFundraisingSpecification();
      specification = specification.and(accessRightsFundRaisingSpecification);
    }
    return findFundRaisingPageFromRepository(specification, page, filter, revisionId);
  }

  @Override
  public List<FundRaisingModelDTO> getFundRaisingForModel(Long fundId) {

    FundRaisingFilterDto filter = new FundRaisingFilterDto();

    filter.getFund().add(
            AfricinvestEntityDto.builder()
                    .id(fundId)
                    .build()
    );

    SpecificationConfig specificationConfig =
            new SpecificationConfig("id", "DESC", "", "");

    PageRequest pageRequest = PageRequest.of(0, Integer.MAX_VALUE);

    List<FundRaising> result =
            getFundRaisingList(
                    filter,
                    pageRequest,
                    specificationConfig,
                    null
            );

    return result.stream().map(fundRaisingMapper::fundRaisingToFundRaisingModelDTO).toList();
  }

  public List<FundRaisingGridDto> getFundRaisingGridDtoAndSetPermissionLevel(List<FundRaising> fundRaisingList) {
    List<FundRaisingGridDto> fundRaisingDto = new ArrayList<>();
    Set<OwnedEntity> ownedEntitiesInvestor = new HashSet<>();
    Set<OwnedEntity> ownedEntitiesFund = new HashSet<>();
    ownedEntitiesInvestor.addAll(fundRaisingList.stream().map(FundRaising::getInvestor).collect(Collectors.toSet()));
    ownedEntitiesFund.addAll(fundRaisingList.stream().map(FundRaising::getFundName).collect(Collectors.toSet()));

    Map<Long, Long> invesotrPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesInvestor,
        AccessRightsStaticSectionEnum.INVESTOR_FUND_RAISING);
    Map<Long, Long> fundPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesFund,
        AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES);

    for (FundRaising fundRaising : fundRaisingList) {
      FundRaisingGridDto dto = fundRaisingMapper.fundRaisingToFundRaisingGridDto(fundRaising);
      dto.setPermissionLevel(
          Math.max(invesotrPrivilegeMap.getOrDefault(fundRaising.getInvestor().getId(), PrivilegeLevelsConstants.NO_ACCESS),
              fundPrivilegeMap.getOrDefault(fundRaising.getFundName().getId(), PrivilegeLevelsConstants.NO_ACCESS)));
      fundRaisingDto.add(dto);
    }
    return fundRaisingDto;
  }

  public FundRaisingDto getFundRaisingDtoAndSetPermissionLevel(FundRaising fundRaising) {
    Set<OwnedEntity> ownedEntitiesInvestor = new HashSet<>();
    Set<OwnedEntity> ownedEntitiesFund = new HashSet<>();
    ownedEntitiesInvestor.add(fundRaising.getInvestor());
    ownedEntitiesFund.add(fundRaising.getFundName());

    Map<Long, Long> invesotrPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesInvestor,
        AccessRightsStaticSectionEnum.INVESTOR_FUND_RAISING);
    Map<Long, Long> fundPrivilegeMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntitiesFund,
        AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES);

    FundRaisingDto dto = fundRaisingMapper.fundRaisingToFundRaisingDto(fundRaising);
    dto.setPermissionLevel(
        Math.max(invesotrPrivilegeMap.getOrDefault(fundRaising.getInvestor().getId(), PrivilegeLevelsConstants.NO_ACCESS),
            fundPrivilegeMap.getOrDefault(fundRaising.getFundName().getId(), PrivilegeLevelsConstants.NO_ACCESS)));
    return dto;
  }

  private List<FundRaising> findFundRaisingPageFromRepository(Specification<FundRaising> specification, PageRequest page,
      FundRaisingFilterDto filter, Integer revisionId) {
    if (revisionId == null) {
      return fundRaisingRepo.findAll(specification, page).getContent();
    } else {
      if (!filter.getInvestor().isEmpty()) {
        return fundRaisingRepo.findInvestorFundRaisingPageAtSpecificRevision(filter.getInvestor().get(0).getId(), revisionId, page);
      } else if (!filter.getInvestorVehicle().isEmpty()) {
        return fundRaisingRepo.findInvestorVehicleFundRaisingPageAtSpecificRevision(filter.getInvestorVehicle().get(0).getId(), revisionId,
            page);
      } else if (!filter.getFund().isEmpty()) {
        return fundRaisingRepo.findFundRaisingPageAtSpecificRevision(filter.getFund().get(0).getId(), revisionId, page);
      }
      return new ArrayList<>();
    }
  }

  private Long countFundRaising(Specification<FundRaising> specification, FundRaisingFilterDto filter, Integer revisionId) {
    if (revisionId == null) {
      return fundRaisingRepo.count(specification);
    } else {
      if (!filter.getInvestor().isEmpty()) {
        return fundRaisingRepo.countInvestorFundRaisingAtSpecificRevision(filter.getInvestor().get(0).getId(), revisionId);
      } else if (!filter.getFund().isEmpty()) {
        return fundRaisingRepo.countFundRaisingAtSpecificRevision(filter.getFund().get(0).getId(), revisionId);
      }
      return null;
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<FundRaisingDto> getFundRaisingByFundId(Long id, int page) {

    List<FundRaising> fundRaisings = fundRaisingRepo.findByFundNameId(id, PageRequest.of(page - 1, PAGE_SIZE));
    List<FundRaisingDto> fundRaisingsDto = new ArrayList<>();
    for (FundRaising fund : fundRaisings) {
      fundRaisingsDto.add(fundRaisingMapper.fundRaisingToFundRaisingIgnoreDto(fund));
    }
    Long count = fundRaisingRepo.countByFundNameId(id);
    return new ResultListWrapper<>(count, fundRaisingsDto);
  }

  @Override
  @Transactional
  public List<FundRaisingInvestorDto> getFundRaisings(Long investorId) {
    List<FundRaising> fundRaisings = fundRaisingRepo.findByInvestorId(investorId);
    List<FundRaisingInvestorDto> fundRaisingsDto = new ArrayList<>();
    for (FundRaising fund : fundRaisings) {
      fundRaisingsDto.add(fundRaisingMapper.fundRaisingToFundRaisingInvestorDto(fund));
    }

    return fundRaisingsDto;
  }

  @Override
  @Transactional
  public List<FundRaisingInvestorDto> getVehicleFundRaisings(Long investorVehicleId) {
    List<FundRaising> fundRaisings = fundRaisingRepo.findByInvestorVehicleId(investorVehicleId);
    List<FundRaisingInvestorDto> fundRaisingsDto = new ArrayList<>();
    for (FundRaising fund : fundRaisings) {
      fundRaisingsDto.add(fundRaisingMapper.fundRaisingToFundRaisingInvestorDto(fund));
    }

    return fundRaisingsDto;
  }

  @Override
  @Transactional
  public ActionParametersDto getActionParameters() {
    List<AIUser> allActiveUsers = userRepository.findAllActive();
    List<AIUserDto> usersDto = new ArrayList<>();
    for (AIUser aiUser : allActiveUsers) {
      AIUserDto aiuserDto = new AIUserDto();
      aiuserDto.setId(aiUser.getId());
      aiuserDto.setFirstName(aiUser.getFirstName());
      aiuserDto.setLastName(aiUser.getLastName());
      aiuserDto.setEmail(aiUser.getEmail());
      usersDto.add(aiuserDto);
    }
    ActionParametersDto actionParameters = new ActionParametersDto();
    actionParameters.setOwners(usersDto);
    return actionParameters;
  }

  @Override
  @Transactional
  public EventParametersDto getEventParameters() {
    EventParametersDto param = new EventParametersDto();
    param.setEventTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.EVENT_TYPE));
    param.setLocations(parameterService.getRegions());
    return param;
  }


  @Override
  public Long getExistingFundRaisingByFundIdandInvestorId(Long fundId, Long investorId) {
    return fundRaisingRepo.findExistingFundRaisingFundIdAndInvestorId(fundId, investorId);
  }

  @Override
  public Long getExistingFundRaisingByFundIdandInvestorIdAndInvestorVehicleId(Long fundId, Long investorId, Long investorVehicleId) {
    return fundRaisingRepo.findExistingFundRaisingFundIdInvestorIdAndVehicleId(fundId, investorId, investorVehicleId);
  }


  @Override
  public void deleteFundRaising(Long id) {
    FundRaising fundRaising = fundRaisingRepo.findById(id).orElse(null);
    deleteFundRaisingDynamicLinks(id);
    bankRepository.deleteAll(fundRaising.getBankAccount());
    africinvestEntityService.deleteAfricinvestEntity(fundRaising);
  }

  public void deleteFundRaisingDynamicLinks(Long id) {
    dynamicLinkRepository.deleteByFundRaising_Id(id);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundRaisingDto> getInvestorFundRaisingOpportunities(Long investorId, int pageNumber, int itemPerPage) {
    Page<FundRaising> opportunities = fundRaisingRepo.findByInvestorId(investorId, PageRequest.of(pageNumber - 1, itemPerPage));
    List<FundRaisingDto> result = new ArrayList<>();
    for (FundRaising opportunity : opportunities) {
      result.add(fundRaisingMapper.fundRaisingToFundRaisingIgnoreDto(opportunity));
    }
    Long count = fundRaisingRepo.countByInvestorId(investorId);
    return new ResultListWrapper<>(count, result);
  }

  @Override
  public FundRaisingDto getFundRaisingDetails(Long fundRaisingId) {
    FundRaising fundRaising = fundRaisingRepo.findById(fundRaisingId).orElse(null);
    return fundRaisingMapper.fundRaisingToFundRaisingDetailsDto(fundRaising);
  }

  @Override
  public FundRaisingFilterDto buildFundRaisingFilter(
      List<String> fundNames,
      List<String> statusValues,
      List<String> temperatureValues,
      List<String> investorNames,
      List<String> vehicleNames) {

    FundRaisingFilterDto filter = new FundRaisingFilterDto();

    if (fundNames != null && !fundNames.isEmpty()) {
      filter.setFund(
          fundNames.stream()
              .map(name -> {
                AfricinvestEntityDto entity = new AfricinvestEntityDto();
                entity.setName(name);
                return entity;
              })
              .collect(Collectors.toList())
      );
    }

    if (statusValues != null && !statusValues.isEmpty()) {
      filter.setFundRaisingStatus(
          statusValues.stream()
              .map(ParameterDto::new)
              .collect(Collectors.toList())
      );
    }

    if (temperatureValues != null && !temperatureValues.isEmpty()) {
      filter.setTemperature(
          temperatureValues.stream()
              .map(ParameterDto::new)
              .collect(Collectors.toList())
      );
    }

    if (investorNames != null && !investorNames.isEmpty()) {
      filter.setInvestor(
          investorNames.stream()
              .map(name -> {
                AfricinvestEntityDto entity = new AfricinvestEntityDto();
                entity.setName(name);
                return entity;
              })
              .collect(Collectors.toList())
      );
    }

    if (vehicleNames != null && !vehicleNames.isEmpty()) {
      filter.setInvestorVehicle(
          vehicleNames.stream()
              .map(name -> {
                InvestorVehicleDto vehicle = new InvestorVehicleDto();
                vehicle.setName(name);
                return vehicle;
              })
              .collect(Collectors.toList())
      );
    }

    return filter;
  }

  @Override
  public FundRaisingActivityFilterDto buildFundRaisingActivityFilter(
      List<Long> fundIds,
      List<Long> investorIds) {

    FundRaisingActivityFilterDto filter = new FundRaisingActivityFilterDto();

    // Add fund filters if provided
    if (fundIds != null && !fundIds.isEmpty()) {
      filter.setFunds(fundIds);
    }

    // Add investor filters if provided
    if (investorIds != null && !investorIds.isEmpty()) {
      filter.setInvestors(investorIds);
    }

    return filter;
  }

  @Override
  public String formatDate(java.util.Date date) {
    if (date == null) return "N/A";
    try {
      java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
      return sdf.format(date);
    } catch (Exception e) {
      return "N/A";
    }
  }

  @Override
  public String formatTimestamp(Long timestamp) {
    if (timestamp == null) return "N/A";
    try {
      java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
      return sdf.format(new java.util.Date(timestamp));
    } catch (Exception e) {
      return "N/A";
    }
  }
}
