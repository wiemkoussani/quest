package com.africinvest.erp.service.impl.Investor;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.investor.*;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.reporting.ReportingDistributionPerStatusDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.InvestorStatusEnum;
import com.africinvest.erp.exception.InvestorNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.ConflictedOutlookContactRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.fund.FundShareholdingRepository;
import com.africinvest.erp.repository.investor.*;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.relations.BidirectionalRelationRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.threads.roleBasedAccessManagement.DefaultRbacConfigurationCreationTask;
import com.africinvest.erp.views.InvestorView;
import com.africinvest.utils.ProjectionService;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvestorServiceImpl implements IInvestorService {

    private final InvestorRepository investorRepository;
    private final KYCInvestorRepository kycInvestorRepository;
    private final BenificialOwnerRepository benificialOwnerRepository;
    private final InvestorVehicleRepository investorVehicleRepository;
    private final RelationRepository relationRepository;
    private final InvestorMapper investorMapper;
    private final InvestorVehicleMapper investorVehicleMapper;
    private final BankAccountRepository bankRepository;
    private final RelationMapper relationMapper;
    private final DocumentRepository documentRepository;
    private final ContactRepository contactRepository;
    private final FundShareholdingRepository shareholdersRepository;
    private final FundRaisingRepository fundRaisingRepository;
    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
    private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
    private final CompanyRepository companyRepository;
    private final ISubmittedFormService submittedFormService;
    private final AfricinvestEntityMapper africinvestEntityMapper;
    private final BankAccountMapper bankAccountMapper;
    private final DocumentMapper documentMapper;
    private final LocationMapper locationMapper;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final DynamicLinkRepository dynamicLinkRepo;
    private final IInvestorDynamicLinkService iInvestorDynamicLinkService;
    private final BidirectionalRelationRepository bidirectionalRelationRepository;
    private final AfricinvestEntityRepository africinvestEntityRepository;
    private final IConversationMembersService conversationMembersService;
    private final IInvestorSpecificationProvider investorSpecificationProvider;
    private final IAccessRightsSpecificationService accessRightsSpecificationService;
    private final EntityViewManager entityViewManager;
    private final CriteriaBuilderFactory criteriaBuilderFactory;
    private final ProjectionService projectionService;
    private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
    private final IComplianceAlertService complianceAlertService;
    private final IDocumentService documentService;
    private final SessionBean sessionBean;
    private final AlertRepository alertRepository;
    private final ComplianceAlertRepository complianceAlertRepository;
    private final InvestorMapper mapper;
    private final BankAccountRepository bankAccountRepository;
    private final FundRaisingMapper fundRaisingMapper;
    private final FollowUpRepository followUpRepository;
    private final DynamicLinkRepository dynamicLinkRepository;
    private final ConflictedOutlookContactRepository conflictedOutlookContactRepository;
    private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
    @PersistenceContext
    private EntityManager entityManager;

  private static boolean isNotEmptyAddress(AddressDto addressDto) {
    return addressDto.getAddress() != null
        || addressDto.getType() != null
        || addressDto.getCity() != null
        || addressDto.getCountry() != null
        || addressDto.getState() != null
        || addressDto.getZipCode() != null;
  }

  @Override
  @Transactional
  public InvestorDto saveInvestor(InvestorDto investorDto) {
    Investor investor = investorMapper.investorDtoToInvestor(investorDto);

    // Save Submitted Form :
    if (investorDto.getSubmittedForm() != null) {
      SubmittedForm submittedForm =
          submittedFormService.saveSubmittedFormWithoutConversion(investorDto.getSubmittedForm());
      investor.setSubmittedForm(submittedForm);
    }

    if (investor.getId() == null) {
      investor.setCreationDate(new Date());
      investor.setStatus(InvestorStatusEnum.PROSPECTIVE_INVESTOR);
      // investor = investorRepository.save(investor);
    } else {
      Investor investorDom = investorRepository.findById(investorDto.getId()).orElse(null);
      investor.setAuditField(!investorDom.getAuditField());
      investor.setCreationDate(investorDom.getCreationDate());
      investor.setDynamicRoleBasedAccessConfiguration(
          investorDom.getDynamicRoleBasedAccessConfiguration());
      investor.setConfidential(investorDom.isConfidential());
      investor.setInvestorEntity(investorDom.getInvestorEntity());
      investor.setDocuments(investorDom.getDocuments());
      List<AfricinvestEntity> oldPlacementAgents = iInvestorDynamicLinkService.getOldPlacementAgents(investorDom);
      List<AfricinvestEntity> oldPlacementAgentsDynamicLinksToBeRemoved = iInvestorDynamicLinkService.getOldPlacementAgentsDynamicLinksToBeRemoved(
          oldPlacementAgents,
          investor);
      iInvestorDynamicLinkService.deleteInvestorRemovedPlacementAgentsDynamicLink(investorDom, oldPlacementAgentsDynamicLinksToBeRemoved);
    }

    /* save countries */
    Iterator<LocationDto> countryIterator = investorDto.getCountries().iterator();
    Location currentCountry;
    investor.getCountries().clear(); // if update
    while (countryIterator.hasNext()) {
      currentCountry = locationMapper.locationDtoToLocation(countryIterator.next());
      investor.getCountries().add(currentCountry);
    }
    /* save placement agent */
    Iterator<AfricinvestEntityDto> placementAgentIterator =
        investorDto.getPlacementAgent().iterator();
    AfricinvestEntity currentPlacementAgent;
    investor.getPlacementAgent().clear();
    while (placementAgentIterator.hasNext()) {
      currentPlacementAgent =
          africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(
              placementAgentIterator.next());
      investor.getPlacementAgent().add(currentPlacementAgent);
    }

    Investor finalInvestor = investor;
    investor.getRelations().forEach(relation -> relation.setRelationOwner(finalInvestor));
    Investor savedInvestor = investorRepository.save(investor);

    if (investorDto.getId() == null) {
      DefaultRbacConfigurationCreationTask defaultRbacConfigCreationTask =
          new DefaultRbacConfigurationCreationTask(savedInvestor, roleBasedAccessManagementService);
      Thread defaultRbacConfigCreationThread = new Thread(defaultRbacConfigCreationTask);
      defaultRbacConfigCreationThread.start();
    }
    if (investorDto.getInvestorEntityType().equals(AfricinvestEntityEnumType.COMPANY)) {
      saveCompanyInvestor(savedInvestor);
      saveInvestorAddress(savedInvestor, investorDto.getAddresses(), null);

    } else {
      if (investorDto.getInvestorEntityType().equals(AfricinvestEntityEnumType.CONTACT)) {
        saveContactInvestor(savedInvestor);
        Contact savedContact =
            contactRepository.findById(savedInvestor.getInvestorEntity().getId()).get();
        saveInvestorAddress(savedInvestor, investorDto.getAddresses(), savedContact);
      }
    }
    if (investorDto.getId() != null) {
      savedInvestor.setSummary(
          africinvestEntitySummaryRepository.findById(savedInvestor.getId()).get());
      saveRelatedVehiclesSummaries(savedInvestor);
    } else {
      conversationMembersService.addNewConversationToNewInvestor(savedInvestor, investorDto);
    }
    savedInvestor = investorRepository.save(savedInvestor);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.INVESTOR, savedInvestor.getId());
    iInvestorDynamicLinkService.saveInvestorPlacementAgentDynamicLinks(savedInvestor, investorDto);
    iInvestorDynamicLinkService.saveInvestorDynamicLinks(savedInvestor, investorDto);
    return investorMapper.investorToInvestorDto(savedInvestor);
  }


  private void saveRelatedVehiclesSummaries(Investor savedInvestor) {
    List<InvestorVehicle> vehicles =
        investorVehicleRepository.findVehiclesByInvestor(savedInvestor.getId());
    List<AfricinvestEntitySummary> vehiclesSummaries = new ArrayList<>();
    vehicles.forEach(
        v -> vehiclesSummaries.add(getInvestorVehicleAESummary(v, savedInvestor.getSummary())));
    africinvestEntitySummaryRepository.saveAll(vehiclesSummaries);
  }

  private void saveContactInvestor(Investor savedInvestor) {
    savedInvestor.setInvestorEntityType(AfricinvestEntityEnumType.CONTACT);
    Contact savedContact = contactRepository.findById(savedInvestor.getInvestorEntity().getId()).get();
    updateRelatedContact(savedContact, savedInvestor);
    updateRelatedContactSummary(savedContact);
    saveInvestorAESummaryFromContact(savedContact, savedInvestor);
  }

  private void updateRelatedContactSummary(Contact savedContact) {
    AfricinvestEntitySummary contactSummary =
        africinvestEntitySummaryRepository.findById(savedContact.getId()).get();
    contactSummary.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
    contactSummary.setExtraDetails(new ContactExtraDetails(savedContact));
    africinvestEntitySummaryRepository.save(contactSummary);
  }

  private void saveCompanyInvestor(Investor savedInvestor) {
    savedInvestor.setInvestorEntityType(AfricinvestEntityEnumType.COMPANY);
    Company savedCompany =
        companyRepository.findById(savedInvestor.getInvestorEntity().getId()).get();
    updateRelatedCompany(savedCompany, savedInvestor);
    updateRelatedCompanySummary(savedCompany);
    saveInvestorAESummaryFromCompany(savedCompany, savedInvestor);
  }

  private void updateRelatedCompany(Company company, Investor investor) {
    company.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
    company.setWebsite(investor.getWebsite());
    companyRepository.save(company);
  }

  private void updateRelatedContact(Contact savedContact, Investor investor) {
    savedContact.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
    savedContact.setInvestor(investor);
    contactRepository.save(savedContact);
  }

  public void saveInvestorAddress(
      Investor investorToBeSaved, List<AddressDto> investorAddresses, Contact savedContact) {

    List<Address> oldAddresses = addressRepository.findAllByInvestorId(investorToBeSaved.getId());
    deleteUselessAddresses(investorAddresses, oldAddresses);
    updateInvestorAddresses(investorToBeSaved, investorAddresses, savedContact);
    if (!investorToBeSaved.getAddresses().isEmpty()) {
      investorToBeSaved.setFullAddress(investorToBeSaved.getAddresses().get(0));
    }
  }

  private void deleteUselessAddresses(
      List<AddressDto> investorAddresses, List<Address> oldAddresses) {
    List<Long> investorAddressesIds = investorAddresses.stream().map(AddressDto::getId).toList();
    List<Address> addressesToDelete =
        new ArrayList<>(
            oldAddresses.stream()
                .filter(oldAddress -> !investorAddressesIds.contains(oldAddress.getId()))
                .toList());
    addressRepository.deleteAll(addressesToDelete);
  }

  private void updateInvestorAddresses(
      Investor investorToBeSaved, List<AddressDto> investorAddresses, Contact savedContact) {
    List<Address> addressesToBeSaved = new ArrayList<>();
    if (!investorAddresses.isEmpty()) {
      investorAddresses.forEach(
          addressDto -> {
            if (isNotEmptyAddress(addressDto)) {
              Address address = addressMapper.addressDtoToAddress(addressDto);
              address.setInvestor(investorToBeSaved);
              if (investorToBeSaved
                  .getInvestorEntityType()
                  .equals(AfricinvestEntityEnumType.CONTACT)) {
                address.setContact(savedContact);
              }
              addressesToBeSaved.add(address);
            }
          });
      investorToBeSaved.setAddresses(addressRepository.saveAll(addressesToBeSaved));
    }
  }

  private void updateRelatedCompanySummary(Company company) {
    AfricinvestEntitySummary companySummary =
        africinvestEntitySummaryRepository.findById(company.getId()).get();
    companySummary.setCategory(AfricinvestEntityCategoryEnum.INVESTOR);
    companySummary.setExtraDetails(new CompanyExtraDetails(company));
    africinvestEntitySummaryRepository.save(companySummary);
  }

  private void saveInvestorAESummaryFromCompany(Company company, Investor investor) {
    AfricinvestEntitySummary investorSummary =
        new AfricinvestEntitySummaryBuilder()
            .setId(investor.getId())
            .setCategory(AfricinvestEntityCategoryEnum.COMPANY)
            .setName(company.getShortName())
            .setType(AfricinvestEntityEnumType.INVESTOR)
            .setSubType(investor.getInvestorCategory().getValue())
            .setAfricinvestEntity(investor)
            .createAfricinvestEntitySummary();
    investorSummary.setExtraDetails(new InvestorExtraDetails(investor));
    africinvestEntitySummaryRepository.save(investorSummary);
  }

  private void saveInvestorAESummaryFromContact(Contact contact, Investor investor) {
    AfricinvestEntitySummary investorSummary =
        new AfricinvestEntitySummaryBuilder()
            .setId(investor.getId())
            .setCategory(AfricinvestEntityCategoryEnum.CONTACT)
            .setName(contact.getFirstName() + " " + contact.getLastName())
            .setType(AfricinvestEntityEnumType.INVESTOR)
            .setSubType(investor.getInvestorCategory().getValue())
            .setAfricinvestEntity(investor)
            .createAfricinvestEntitySummary();
    investorSummary.setExtraDetails(new InvestorExtraDetails(investor));
    africinvestEntitySummaryRepository.save(investorSummary);
  }

  private AfricinvestEntitySummary getInvestorVehicleAESummary(
      InvestorVehicle investorVehicle, AfricinvestEntitySummary investorSummary) {
    return new AfricinvestEntitySummaryBuilder()
        .setId(investorVehicle.getId())
        .setName(investorSummary.getName() + "-" + investorVehicle.getName())
        .setType(AfricinvestEntityEnumType.INVESTOR)
        .setSubType(AfricinvestEntityEnumType.VEHICLE.toString())
        .setAfricinvestEntity(investorVehicle)
        .createAfricinvestEntitySummary();
  }

  @Override
  @Transactional
  public InvestorDto getInvestorById(Long investorId, Integer revisionId)
      throws InvestorNotFoundException {
    InvestorDto investorDto = null;
    Investor investor = findInvestorFromRepository(investorId, revisionId);
    if (investor != null) {
      investorDto = investorMapper.investorToInvestorDto(investor);
    } else {
      throw new InvestorNotFoundException();
    }
    return investorDto;
  }

  private Investor findInvestorFromRepository(Long investorId, Integer revisionId) {
    if (revisionId == null) {
      return investorRepository.findById(investorId).orElse(null);
    } else {
      return investorRepository.findInvestorAtSpecificRevision(investorId, revisionId);
    }
  }

  @Override
  public List<String> getAllInvestorNames () {
      return investorRepository.findAll()
              .stream()
              .map(investor -> investor.getInvestorEntity() != null
                      ? investor.getInvestorEntity().getName()
                      : null)
              .filter(name -> name != null && !name.isBlank())
              .distinct()
              .toList();
  }

  @Override
  public List<Long> findInvestorIdsByNames(List<String> names) {
    return investorRepository.findAll()
            .stream()
            .filter(investor -> investor.getInvestorEntity() != null
                    && names.contains(investor.getInvestorEntity().getName()))
            .map(investor -> investor.getId())
            .toList();
  }

  @Override
  @Transactional
  public List<InvestorDto> getInvestors() {
    List<Investor> investors = investorRepository.findAll();
    List<InvestorDto> investorsDto = new ArrayList<>();
    for (Investor investor : investors) {
      investorsDto.add(investorMapper.investorToInvestorDto(investor));
    }
    return investorsDto;
  }

    public List<Investor> findAllInvestorsByName(String name) {
        SpecificationConfig spec = new SpecificationConfig("id", "DESC", "", "");

        Specification<Investor> accessSpec =
                accessRightsSpecificationService.getInvestorSpecification();

        List<String> allowedNames = investorRepository.findAll(accessSpec)
                .stream()
                .map(i -> i.getInvestorEntity().getName())  // d'après tes queries existantes
                .toList();

        List<String> resolvedNames = AgenticUtils.resolveMatchesWithSimilaritySearch(
                List.of(name), allowedNames, null
        );

        if (resolvedNames.isEmpty()) return List.of();

        Specification<Investor> specification = Specification.where(
                new EntitySpecification<>(
                        investorSpecificationProvider.getInvestorSpecification(
                                new InvestorFilterDto(), spec), spec));

        Specification<Investor> nameSpec = (root, query, cb) ->
                root.get("investorEntity").get("name").in(resolvedNames);

        return investorRepository.findAll(specification.and(accessSpec).and(nameSpec));
    }


  @Override
  @Transactional
  public ResultListWrapper<InvestorViewDto> getInvestorPage(
      InvestorFilterDto filter, PageRequest page, SpecificationConfig specificationConfig) {
    Specification<Investor> specification =
        Specification.where(
            new EntitySpecification<>(
                this.investorSpecificationProvider.getInvestorSpecification(
                    filter, specificationConfig),
                specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getInvestorSpecification());

    List<InvestorView> investors = getInvestorViewsByIdIn(specification, page);
    List<InvestorViewDto> investorsDto = investors.stream().map(investorMapper::investorViewToInvestorViewDto).toList();
    long count = investorRepository.count(specification);
    return new ResultListWrapper<>(count, investorsDto);
  }

  public List<InvestorView> getInvestorViewsByIdIn(Specification specification, PageRequest page) {
    List<Long> ids = projectionService.getInvestorIds(specification, page);

    CriteriaBuilder<Investor> cb = criteriaBuilderFactory.create(entityManager, Investor.class);

    CriteriaBuilder<InvestorView> viewCriteriaBuilder = entityViewManager.applySetting(
        EntityViewSetting.create(InvestorView.class), cb);

    cb.where("id").in(ids);

    Set<InvestorView> investorViews = new HashSet<>(viewCriteriaBuilder.getResultList());
    Map<Long, InvestorView> investorViewMap = investorViews.stream()
        .collect(Collectors.toMap(InvestorView::getId, investorView -> investorView));

    List<InvestorView> sortedInvestorViews = ids.stream()
        .map(investorViewMap::get)
        .collect(Collectors.toList());

    return sortedInvestorViews;
  }


  @Override
  @Transactional
  public RelationDto getRelationById(Long relationId, Integer revNumber) throws NotFoundException {
    Relation relation = findRelationFromRepository(relationId, revNumber);
    RelationDto relationDto;
    if (relation != null) {
      relationDto = relationMapper.relationToRelationDto(relation);
    } else {
      throw new NotFoundException("Relation not found !");
    }

    return relationDto;
  }

  private Relation findRelationFromRepository(Long relationId, Integer revisionNumber) {
    Relation relation;
    if (revisionNumber == null) {
      relation = relationRepository.findById(relationId).orElse(null);
    } else {
      relation = relationRepository.findRevision(relationId, revisionNumber).get().getEntity();
    }
    return relation;
  }


  @Override
  @Transactional
  public BankAccountDto getBankAccountById(Long baId, Integer revNumber) throws NotFoundException {
    BankAccount account = findBankAccountFromRepository(baId, revNumber);
    BankAccountDto accountDto;
    if (account != null) {
      accountDto = bankAccountMapper.bankAccountToBankAccountDto(account);
    } else {
      throw new NotFoundException("bank account not found");
    }

    return accountDto;
  }

  private BankAccount findBankAccountFromRepository(Long baId, Integer revisionNumber) {
    BankAccount bankAccount;
    if (revisionNumber == null) {
      bankAccount = bankRepository.findById(baId).orElse(null);
    } else {
      bankAccount = bankRepository.findRevision(baId, revisionNumber).get().getEntity();
    }
    return bankAccount;
  }


  @Override
  @Transactional
  public List<DocumentDto> saveDocuments(Long investorId, List<DocumentDto> doc) {
    Investor investor = investorRepository.findById(investorId).orElse(null);
    investor.getDocuments().clear();
    for (DocumentDto documentDto : doc) {
      Document document = documentRepository.findById(documentDto.getId()).orElse(null);
      if (document != null) {
        if (documentDto.getDescription() != null) {
          document.setDescription(documentDto.getDescription());
        }
        if (documentDto.getDocumentSource() != null) {
          document.setDocumentSource(documentMapper.documentSourceDtoToDocumentSource(documentDto.getDocumentSource()));
        }
        if (documentDto.getRelatedTo() != null) {
          Set<AfricinvestEntitySummary> relatedTos = new HashSet<>();
          for (AfricinvestEntityDto africinvestEntityDto: documentDto.getRelatedTo()){
            relatedTos.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(africinvestEntityDto));
          }
          document.setRelatedTo(relatedTos);
        }
        document.setInvestor(investor);
        documentService.removeStagingTagFromDocument(document);
        investor.getDocuments().add(documentMapper.documentDtoToDocument(documentDto));
      }
    }
    investorRepository.save(investor);
    return doc;
  }

    @Override
    @Transactional
    public void deleteInvestor(Long id) {
        Investor investor = investorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Investor not found: " + id));

        Long investorId = investor.getId();
        Long summaryId = investor.getSummary() != null ? investor.getSummary().getId() : null;

        Long investorEntitySummaryId = investor.getInvestorEntity() != null
                ? investor.getInvestorEntity().getId()
                : null;

        AfricinvestEntityEnumType investorEntityType = investor.getInvestorEntityType();

        List<Long> placementAgentIds = investor.getPlacementAgent() == null
                ? Collections.emptyList()
                : investor.getPlacementAgent()
                .stream()
                .map(AfricinvestEntity::getId)
                .filter(Objects::nonNull)
                .toList();

        conversationMembersService.deleteInvestorMember(investor);

        deleteDynamicLinksByIds(
                investorId,
                investorEntitySummaryId,
                investorEntityType,
                placementAgentIds
        );

        bankRepository.deleteWhereEquals("investor.id", investorId);

        investorRepository.deleteInvestorEvent(investorId);
        investorRepository.deleteInvestorActivities(investorId);
        investorRepository.deleteInvestorBankAccount(investorId);
        investorRepository.deleteInvestorDocument(investorId);
        investorRepository.deleteInvestorRelation(investorId);
        investorRepository.deleteInvestorVehicle(investorId);

        deleteKYCInvestorByInvestorId(investorId);

        // Do NOT delete investor vehicles by parentInvestor.
        // InvestorVehicle.parentInvestor is handled as dependency.
        // investorVehicleRepository.deleteByParentInvestor(investor);

        investorRepository.deleteInvestorActivitiesRelatedTo(investorId);
        investorRepository.deleteInvestorFRSource(investorId);
        investorRepository.deleteInvestorCountries(investorId);
        investorRepository.deleteInvestorPlacementAgent(investorId);

        investorRepository.updateInvestorCompanyParentGp(investorId);
        investorRepository.updateInvestorContactParentGp(investorId);
        investorRepository.updateInvestorDealSeller(investorId);

        nullifyRelatedEntityAddress(investorEntitySummaryId, investorEntityType);

        complianceAlertService.deleteComplianceAlert(investorId, AfricinvestEntityEnumType.INVESTOR);

        deleteInvestorAfricinvestEntityByIds(investorId, summaryId);
    }
    public void deleteAfricinvestEntity(AfricinvestEntity africinvestEntity) {
        conflictedOutlookContactRepository.deleteByAfricaInvestEntity(africinvestEntity.getId());
        dynamicRoleBasedAccessConfigurationRepository.deleteByEntityId(africinvestEntity.getId());
        if (africinvestEntity.getSummary() != null) {
            africinvestEntitySummaryRepository.deleteById(africinvestEntity.getSummary().getId());
        }
        africinvestEntityRepository.deleteByIdNative(africinvestEntity.getId());
    }

    private void deleteInvestorAfricinvestEntityByIds(Long investorId, Long summaryId) {
        conflictedOutlookContactRepository.deleteByAfricaInvestEntity(investorId);
        dynamicRoleBasedAccessConfigurationRepository.deleteByEntityId(investorId);

        if (summaryId != null) {
            documentRepository.deleteRelatedToBySummaryId(summaryId);
            followUpRepository.deleteRelatedToBySummaryId(summaryId);
            africinvestEntitySummaryRepository.deleteById(summaryId);
        }

        investorRepository.deleteByIdNative(investorId);
        africinvestEntityRepository.deleteByIdNative(investorId);
    }

    private void deleteDynamicLinksByIds(
            Long investorId,
            Long investorEntitySummaryId,
            AfricinvestEntityEnumType investorEntityType,
            List<Long> placementAgentIds
    ) {
        if (investorEntitySummaryId != null) {
            dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_Id(investorId, investorEntitySummaryId);
        }

        if (placementAgentIds != null && !placementAgentIds.isEmpty()) {
            dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_Ids(investorId, placementAgentIds);
        }

        if (AfricinvestEntityEnumType.CONTACT.equals(investorEntityType) && investorEntitySummaryId != null) {
            dynamicLinkRepo.deleteByContact_IdOrEntitySummary_Id(investorEntitySummaryId, investorId);
        }

        if (AfricinvestEntityEnumType.COMPANY.equals(investorEntityType) && investorEntitySummaryId != null) {
            dynamicLinkRepo.deleteByCompany_IdOrEntitySummary_Id(investorEntitySummaryId, investorId);
        }

        dynamicLinkRepo.deleteWhereEquals("investor.id", investorId);

        bidirectionalRelationRepository.deleteAllByRelationOwner_IdOrOpposite_RelationOwner_Id(
                investorId,
                investorId
        );
    }

    private void nullifyRelatedEntityAddress(
            Long investorEntitySummaryId,
            AfricinvestEntityEnumType investorEntityType
    ) {
        if (investorEntitySummaryId == null || investorEntityType == null) {
            return;
        }

        if (AfricinvestEntityEnumType.COMPANY.equals(investorEntityType)) {
            addressRepository.nullifyWhereFkEquals("investor", investorEntitySummaryId);
            return;
        }

        if (AfricinvestEntityEnumType.CONTACT.equals(investorEntityType)) {
            contactRepository.updateCategoryById(
                    investorEntitySummaryId,
                    AfricinvestEntityCategoryEnum.OTHER
            );

            africinvestEntitySummaryRepository.updateCategoryById(
                    investorEntitySummaryId,
                    AfricinvestEntityCategoryEnum.OTHER
            );

            addressRepository.nullifyWhereFkEquals("investor", investorEntitySummaryId);
        }
    }

    public void deleteKYCInvestorByInvestorId(Long investorId) {
        List<Long> kycInvestorIds = kycInvestorRepository
                .selectWhereEquals("id", Long.class, "investor.id", investorId);

        if (kycInvestorIds.isEmpty()) {
            return;
        }

        kycInvestorRepository.deleteDocumentsByKycInvestorIds(kycInvestorIds);
        benificialOwnerRepository.deleteWhereIn("kycInvestor.id", kycInvestorIds);
        kycInvestorRepository.deleteWhereIn("id", kycInvestorIds);
    }
  @Override
  public void updateInvestorStatus(Long id) {
    Investor investorDom = investorRepository.findById(id).orElse(null);
    if ((investorDom.getStatus() == null
        || (InvestorStatusEnum.PROSPECTIVE_INVESTOR.equals(investorDom.getStatus())))
        && shareholdersRepository.countShareholdersByInvestor(id) > 0) {
      investorDom.setStatus(InvestorStatusEnum.CURRENT_INVESTOR);
      investorRepository.save(investorDom);
    } else if ((investorDom.getStatus() == null
        || (InvestorStatusEnum.CURRENT_INVESTOR.equals(investorDom.getStatus())))
        && shareholdersRepository.countShareholdersByInvestor(id) == 0) {
      investorDom.setStatus(InvestorStatusEnum.PROSPECTIVE_INVESTOR);
      investorRepository.save(investorDom);
    }
  }

  @Override
  public void updateVehicleParentInvestorStatus(Long vehicleId, Long parentId) {
    Investor investorDom = investorRepository.findById(parentId).orElse(null);
    if ((investorDom.getStatus() == null
        || (InvestorStatusEnum.PROSPECTIVE_INVESTOR.equals(investorDom.getStatus())))
        && shareholdersRepository.countShareholdersByInvestorVehicle(vehicleId, parentId) > 0) {
      investorDom.setStatus(InvestorStatusEnum.CURRENT_INVESTOR);
      investorRepository.save(investorDom);
    } else if ((investorDom.getStatus() == null
        || (InvestorStatusEnum.CURRENT_INVESTOR.equals(investorDom.getStatus())))
        && shareholdersRepository.countShareholdersByInvestorVehicle(vehicleId, parentId) == 0) {
      investorDom.setStatus(InvestorStatusEnum.PROSPECTIVE_INVESTOR);
      investorRepository.save(investorDom);
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<InvestorGridDto> getCurrentInvestors(int pageNumber, int itemPerPage) {
    List<Investor> Investor =
        investorRepository.findByStatusOrderByCreationDateDesc(
            InvestorStatusEnum.CURRENT_INVESTOR, PageRequest.of(pageNumber - 1, itemPerPage));
    List<InvestorGridDto> investorsDto = new ArrayList<>();
    for (Investor entity : Investor) {
      investorsDto.add(investorMapper.investorToInvestorGridDto(entity));
    }
    Long count = investorRepository.countByStatus(InvestorStatusEnum.CURRENT_INVESTOR);
    return new ResultListWrapper<>(count, investorsDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<InvestorGridDto> getProspectiveInvestors(
      int pageNumber, int itemPerPage) {
    int pageSize = itemPerPage;
    List<Investor> Investor =
        investorRepository.findByStatusOrderByCreationDateDesc(
            InvestorStatusEnum.PROSPECTIVE_INVESTOR, PageRequest.of(pageNumber - 1, pageSize));
    List<InvestorGridDto> investorsDto = new ArrayList<>();
    for (Investor entity : Investor) {
      investorsDto.add(investorMapper.investorToInvestorGridDto(entity));
    }
    Long count = investorRepository.countByStatus(InvestorStatusEnum.PROSPECTIVE_INVESTOR);
    return new ResultListWrapper<>(count, investorsDto);
  }

  @Override
  public List<ReportingDistributionPerStatusDto> getInvestorPerStatus() {
    List<ReportingDistributionPerStatusDto> reportingDistributionPerStatusDtos = new ArrayList<>();
    InvestorStatusEnum[] investorStatus = InvestorStatusEnum.values();

    for (InvestorStatusEnum investorStatusEnum : investorStatus) {
      reportingDistributionPerStatusDtos.add(
          new ReportingDistributionPerStatusDto(
              investorStatusEnum.name(),
              investorRepository.getInvestorPerStatus(investorStatusEnum)));
    }
    return reportingDistributionPerStatusDtos;
  }

  @Override
  public List<AfricinvestEntityDto> getInvestorsByIds(List<Long> ids) {
    List<AfricinvestEntityDto> result = new ArrayList<>();
    List<Investor> investors = investorRepository.findByIdIn(ids).get();
    for (Investor investor : investors) {
      AfricinvestEntityDto dto = new AfricinvestEntityDto();
      dto.setId(investor.getId());
      String investorName =
          investor.getSummary().getName();
      dto.setName(investorName);
      dto.setType(AfricinvestEntityEnumType.INVESTOR);
      result.add(dto);
    }
    return result;
  }

  @Override
  public AfricinvestEntityDto getSummaryOfInvestorById(Long investorId) {
    return
        this.africinvestEntityMapper
            .africinvestEntitySummaryToAfricinvestEntityDto(this.africinvestEntitySummaryRepository
                .findById(investorId)
                .orElse(null));
  }

    @Override
    public List<String> getAllInvestorNamesForModel() {
        InvestorFilterDto filter = new InvestorFilterDto();
        return getInvestorsForModel(null, filter)
                .stream()
                .map(investor -> investor.getInvestorEntity() != null
                        ? investor.getInvestorEntity().getName()
                        : null)
                .filter(name -> name != null && !name.isBlank())
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<Investor> getInvestorsForModel(List<String> investorNames, InvestorFilterDto filter) {
        SpecificationConfig specConfig = new SpecificationConfig("id", "DESC", "", "");

        Specification<Investor> specification = Specification.where(
                new EntitySpecification<>(
                        investorSpecificationProvider.getInvestorSpecification(filter, specConfig),
                        specConfig));

        // apply access rights
        specification = specification.and(accessRightsSpecificationService.getInvestorSpecification());

        // apply name filter when names were provided
        if (investorNames != null && !investorNames.isEmpty()) {
            List<String> names = investorNames;
            Specification<Investor> nameSpec = (root, query, cb) ->
                    root.get("investorEntity").get("name").in(names);
            specification = specification.and(nameSpec);
        }

        return investorRepository.findAll(specification);
    }


}
