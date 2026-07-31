package com.africinvest.erp.service.impl.ESG;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Enhancement;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.*;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.commons.EnhancementDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.deal.IncidentDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.esg.*;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.EnhancementRepository;
import com.africinvest.erp.repository.deal.IncidentRepository;
import com.africinvest.erp.repository.esg.*;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.ESG.IESGService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ESGServiceImpl implements IESGService {

  private final DealRepository dealRepository;

  private final ESGActionPlanHistoryRepository actionplanHistoryRepository;

  private final CompanyRepository companyRepository;

  private final VisitMapper visitMapper;

  private final SiteLocationMapper siteLocationMapper;

  private final VisitRepository visitRepository;

  private final SiteLocationRepository siteLocationRepository;

  private final ESGActionPlanRepository esgActionPlanRepository;

  private final FicheESGRepository ficheESGrepository;

  private final EnhancementRepository enhancementRepository;

  private final RiskRatingMapper riskRatingMapper;

  private final RiskRatingRepository riskRatingRepository;

  private final IncidentMapper incidentMapper;

  private final IncidentRepository incidentRepository;

  private final CertificationRepository certificationRepository;

  private final ParameterMapper parameterMapper;

  private final IDealService dealService;

  private final AuditUtils auditUtils;

  private final ISubmittedFormService submittedFormService;

  private final APSMapper aPSMapper;
  private final CertificationMapper certificationMapper;
  private final CompanyMapper companyMapper;
  private final ContactMapper contactMapper;
  private final EnhancementMapper enhancementMapper;
  private final FicheESGMapper ficheESGMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final IContactDynamicLinkService iContactDynamicLinkService;

  @Override
  @org.springframework.transaction.annotation.Transactional
  public EnhancementDto getEnhancement(Long enhancementId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    Enhancement enhancement = findEnhancementFromRepository(enhancementId, revisionNumber);
    if (enhancement == null) {
      throw new FundRaisingNotFoundException();
    }
    return enhancementMapper.enhancementToEnhancementDTo(enhancement);
  }

  public Enhancement findEnhancementFromRepository(Long enhancementId, Integer revisionNumber) {
    Enhancement enhancement;
    if (revisionNumber == null) {
      enhancement = enhancementRepository.findById(enhancementId).orElse(null);
    } else {
      enhancement =
          enhancementRepository.findRevision(enhancementId, revisionNumber).get().getEntity();
    }
    return enhancement;
  }

  @Override
  @org.springframework.transaction.annotation.Transactional
  public VisitDto getVisit(Long visitId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    Visit visit = findVisitFromRepository(visitId, revisionNumber);
    if (visit == null) {
      throw new FundRaisingNotFoundException();
    }
    return visitMapper.visitToVisitDto(visit);
  }

  public Visit findVisitFromRepository(Long visitId, Integer revisionNumber) {
    Visit visit;
    if (revisionNumber == null) {
      visit = visitRepository.findById(visitId).orElse(null);
    } else {
      visit = visitRepository.findRevision(visitId, revisionNumber).get().getEntity();
    }
    return visit;
  }

  @Override
  @org.springframework.transaction.annotation.Transactional
  public CertificationDto getCertification(Long certificationId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    Certification certification = findCertificationFromRepository(certificationId, revisionNumber);
    if (certification == null) {
      throw new FundRaisingNotFoundException();
    }
    return certificationMapper.certificationToCertificationDto(certification);
  }

  public Certification findCertificationFromRepository(
      Long certificationId, Integer revisionNumber) {
    Certification certification;
    if (revisionNumber == null) {
      certification = certificationRepository.findById(certificationId).orElse(null);
    } else {
      certification =
          certificationRepository.findRevision(certificationId, revisionNumber).get().getEntity();
    }
    return certification;
  }

  @Override
  @org.springframework.transaction.annotation.Transactional
  public RiskRatingDto getRiskRating(Long riskRatingId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    RiskRating riskRating = findRiskRatingFromRepository(riskRatingId, revisionNumber);
    if (riskRating == null) {
      throw new FundRaisingNotFoundException();
    }
    return riskRatingMapper.riskRatingToRiskRatingDto(riskRating);
  }

  public RiskRating findRiskRatingFromRepository(Long visitId, Integer revisionNumber) {
    RiskRating riskRating;
    if (revisionNumber == null) {
      riskRating = riskRatingRepository.findById(visitId).orElse(null);
    } else {
      riskRating = riskRatingRepository.findRevision(visitId, revisionNumber).get().getEntity();
    }
    return riskRating;
  }

  @Override
  @Transactional
  public ESGActionPlanDto saveESGActionPlan(Long dealId, ESGActionPlanDto actionPlan)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      if (deal.getCompany() != null) {
        Company company = deal.getCompany();
        auditUtils.activateDealAudit(company);
        if (!company.getActionPlans().isEmpty()) {
          company.setActionPlans(new ArrayList<>());
        }
        ESGActionPlan actionPlanToSave = companyMapper.esgActionPlanDtoToESGActionPlan(actionPlan);
        actionPlanToSave.setCompany(company);
        if (actionPlanToSave.getId() == null) {
          Integer maxFinding =
              Math.toIntExact(esgActionPlanRepository.countByCompanyId(company.getId())) + 1;
          actionPlanToSave.setFinding(maxFinding);
          actionPlanToSave.setCreationDate(new Date());
        }
        if (!actionPlan.getHistory().isEmpty()) {
          actionPlanToSave.getHistory().clear();
          List<ESGActionPlanHistory> histories =
              CollectionUtils.toList(actionplanHistoryRepository.saveAll(actionPlan.getHistory()));
          actionPlanToSave.setHistory(histories);
          ESGActionPlanHistory history = sortHistoriesByDate(histories).get(0);
          if (history.getProgress() != null) {
            actionPlanToSave.setProgress(history.getProgress());
          }
          if (history.getDate() != null) {
            actionPlanToSave.setReviewDate(history.getDate());
          }
          if (history.getDescription() != null) {
            actionPlanToSave.setComment(history.getDescription());
          }
        }
        deleteEsgActionPlanLink(actionPlan, company, actionPlanToSave);

        ESGActionPlan savedActionPlan = esgActionPlanRepository.save(actionPlanToSave);
        savedActionPlan = saveEsgActionPlanDocuments(actionPlan, savedActionPlan);

        savedActionPlan = saveEsgActionPlanResponsibles(actionPlan, savedActionPlan, company);
        return companyMapper.esgActionPlanToESGActionPlanDto(savedActionPlan);
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }

  public ESGActionPlan saveEsgActionPlanResponsibles(ESGActionPlanDto actionPlan, ESGActionPlan savedActionPlan, Company company) {
    savedActionPlan.getResponsibles().clear();
    if (actionPlan.getResponsibles() != null) {
      List<Parameter> responsibles = new ArrayList<>();
      actionPlan
          .getResponsibles()
          .forEach(resp -> responsibles.add(parameterMapper.parameterDtoToParameter(resp)));
      if (actionPlan.getResponsibleCategory() != null) {
        boolean responsibleCategoryIsOther = actionPlan.getResponsibleCategory().getValue().equals("Other");
        if (!responsibleCategoryIsOther) {
          savedActionPlan.setOtherResponsible(null);
        }
      }
      savedActionPlan.getResponsibles().addAll(responsibles);
      savedActionPlan = esgActionPlanRepository.save(savedActionPlan);
      saveDealEsgResponsableDynamicLinks(company, savedActionPlan);
    }
    return savedActionPlan;
  }

  public ESGActionPlan saveEsgActionPlanDocuments(ESGActionPlanDto actionPlan, ESGActionPlan savedActionPlan) {
    savedActionPlan.getDocuments().clear();
    if (actionPlan.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : actionPlan.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      savedActionPlan.getDocuments().addAll(documents);
      savedActionPlan = esgActionPlanRepository.save(savedActionPlan);
    }
    return savedActionPlan;
  }

  public List<AfricinvestEntity> getOldActionPlanResponsables(Long id) {
    List<AfricinvestEntity> oldActionPlanResponsables = new ArrayList<>();
    Optional<ESGActionPlan> committeeMemberOp = esgActionPlanRepository.findById(id);
    if (committeeMemberOp.isPresent()) {
      ESGActionPlan committeeMember = esgActionPlanRepository.findById(id).get();
      oldActionPlanResponsables = committeeMember.getResponsiblesIdentities();
    }
    return oldActionPlanResponsables;
  }

  public List<AfricinvestEntity> getOldActionPlanResponsablesDynamicLinksToBeRemoved(List<AfricinvestEntity> oldResponsables,
      ESGActionPlan esgActionPlan) {
    List<AfricinvestEntity> responsableToSave = esgActionPlan.getResponsiblesIdentities();
    List<Long> responsableToSaveDynamicLinksIds = responsableToSave.stream().map(esg -> esg.getId()).toList();
    List<AfricinvestEntity> oldResponsablesToRemove = oldResponsables.stream()
        .filter(old -> !responsableToSaveDynamicLinksIds.contains(old.getId())).toList();
    return oldResponsablesToRemove;
  }

  public void deleteESGActionPlanDynamicLink(Company company, List<AfricinvestEntity> oldResponsablesToRemove,
      ActionPlanCategoryEnum actionPlanCategoryEnum) {
    List<Long> reponsablesIds = oldResponsablesToRemove.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(reponsablesIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(company, summary, actionPlanCategoryEnum);
    }
  }

  public void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary, ActionPlanCategoryEnum actionPlanCategoryEnum) {
    String linkSubType = LinkTypeEnum.ESG_ACTION_RESPONSIBLE.getLabelKey();
    if (actionPlanCategoryEnum.equals(ActionPlanCategoryEnum.OTHER)) {
      linkSubType = LinkTypeEnum.VALUE_CREATION_ACTION_RESPONSIBLE.getLabelKey();
    }
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinks(company, summary, linkSubType);
      }
    }
  }

  public void saveDealEsgResponsableDynamicLinks(Company company, ESGActionPlan savedActionPlan) {
    if (company != null && savedActionPlan.getResponsiblesIdentities() != null && !savedActionPlan.getResponsiblesIdentities().isEmpty()) {
      for (AfricinvestEntity africinvestEntity : savedActionPlan.getResponsiblesIdentities()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(africinvestEntity.getId()).get();
        AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(company.getId()).get();
        ActionPlanCategoryEnum actionPlanCategoryEnum = ActionPlanCategoryEnum.ESG;
        if (savedActionPlan.getActionPlanCategory() != null
            && savedActionPlan.getActionPlanCategory().getActionPlanCategoryEnum() != null) {
          actionPlanCategoryEnum = savedActionPlan.getActionPlanCategory().getActionPlanCategoryEnum();
        }
        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          saveDealAffiliatesContactDynamicLinks(summary, company, companyEntity, actionPlanCategoryEnum);
        }
      }
    }
  }

  @Override
  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, ActionPlanCategoryEnum actionPlanCategoryEnum) {
    String linkSubType = LinkTypeEnum.ESG_ACTION_RESPONSIBLE.getLabelKey();
    if (actionPlanCategoryEnum.equals(ActionPlanCategoryEnum.OTHER)) {
      linkSubType = LinkTypeEnum.VALUE_CREATION_ACTION_RESPONSIBLE.getLabelKey();
    }
    iContactDynamicLinkService.saveCompanyContactDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.ESG.getLabelKey(), linkSubType, DynamicLinkTypeIdentifierEnum.ESG.getLabelKey());
  }

  @Override
  @Transactional
  public ESGActionPlanDto saveCompanyESGActionPlan(Long companyId, ESGActionPlanDto actionPlan)
      throws CompanyNotFoundException {
    if (companyId != null) {
      Company company = companyRepository.findById(companyId).orElse(null);
      if (!company.getActionPlans().isEmpty()) {
        company.setActionPlans(new ArrayList<>());
      }
      ESGActionPlan actionPlanToSave = companyMapper.esgActionPlanDtoToESGActionPlan(actionPlan);
      actionPlanToSave.setCompany(company);
      if (actionPlanToSave.getId() == null) {
        Integer maxFinding =
            Math.toIntExact(esgActionPlanRepository.countByCompanyId(company.getId())) + 1;
        actionPlanToSave.setFinding(maxFinding);
        actionPlanToSave.setCreationDate(new Date());
      }
      if (!actionPlan.getHistory().isEmpty()) {
        actionPlanToSave.getHistory().clear();
        List<ESGActionPlanHistory> histories =
            CollectionUtils.toList(actionplanHistoryRepository.saveAll(actionPlan.getHistory()));
        actionPlanToSave.setHistory(histories);
        ESGActionPlanHistory history = sortHistoriesByDate(histories).get(0);
        if (history.getProgress() != null) {
          actionPlanToSave.setProgress(history.getProgress());
        }
        if (history.getDate() != null) {
          actionPlanToSave.setReviewDate(history.getDate());
        }
        if (history.getDescription() != null) {
          actionPlanToSave.setComment(history.getDescription());
        }
      }
      ESGActionPlan savedActionPlan = esgActionPlanRepository.save(actionPlanToSave);
      savedActionPlan = saveEsgActionPlanDocuments(actionPlan, savedActionPlan);
      return companyMapper.esgActionPlanToESGActionPlanDto(savedActionPlan);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<ESGActionPlanDto> getESGActionPlanList(
      Long dealId, int page, int itemsPerPage)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal != null) {
      Company company = deal.getCompany();
      if (company != null) {
        List<ESGActionPlanDto> result = new ArrayList<>();
        for (ESGActionPlan actionPlan :
            esgActionPlanRepository.findByCompanyId(
                company.getId(), PageRequest.of(page - 1, itemsPerPage))) {
          result.add(companyMapper.esgActionPlanToESGActionPlanDto(actionPlan));
        }
        Long count = esgActionPlanRepository.countByCompanyId(company.getId());
        return new ResultListWrapper<>(count, result);
      } else {
        throw new CompanyNotFoundException();
      }

    } else {
      throw new DealNotFoundException();
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<ESGActionPlanDto> getESGActionPlanListByCompany(
      Long companyId, int page, int itemsPerPage) throws CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {
      List<ESGActionPlanDto> result = new ArrayList<>();
      for (ESGActionPlan actionPlan :
          esgActionPlanRepository.findByCompanyId(
              company.getId(), PageRequest.of(page - 1, itemsPerPage))) {
        result.add(companyMapper.esgActionPlanToESGActionPlanDto(actionPlan));
      }
      Long count = esgActionPlanRepository.countByCompanyId(company.getId());
      return new ResultListWrapper<>(count, result);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  public FicheESGDto saveFicheByCompany(Company company, FicheESGDto ficheEsgDto) {
    auditUtils.activateDealAudit(company);
    FicheESG fiche = ficheESGMapper.ficheESGDtoToFicheESG(ficheEsgDto);

    // Save Submitted Form :
    if (ficheEsgDto.getSubmittedForm() != null) {
      SubmittedForm submittedForm =
          submittedFormService.saveSubmittedFormWithoutConversion(ficheEsgDto.getSubmittedForm());
      fiche.setSubmittedForm(submittedForm);
    }

    if (fiche.getId() == null) {
      fiche.setCompany(company);
      fiche = ficheESGrepository.save(fiche);
      company.setFicheESG(fiche);
    }
    if (ficheEsgDto.getEAndgCategory() != null) {
      company.setEAndgCategory(
          parameterMapper.parameterDtoToParameter(ficheEsgDto.getEAndgCategory()));
    }
    companyRepository.save(company);

    if (fiche.getAps() != null) {
      fiche.setAps(aPSMapper.apsDtoToAPS(ficheEsgDto.getAps()));
    }

    saveFicheEsgVisitHistory(ficheEsgDto, fiche);

    saveFicheEsgSitesLocation(ficheEsgDto, fiche);

    fiche.getEnhancements().clear();
    List<Enhancement> enhancements = new ArrayList<>();
    for (EnhancementDto enhancementDto : ficheEsgDto.getEnhancements()) {
      enhancements.add(enhancementMapper.enhancementDtoToEnhancement(enhancementDto));
    }
    enhancements = CollectionUtils.toList(enhancementRepository.saveAll(enhancements));
    fiche.setEnhancements(enhancements);

    fiche.getRiskRatings().clear();
    for (RiskRatingDto riskRatingDto : ficheEsgDto.getRiskRatings()) {
      fiche.getRiskRatings().add(riskRatingMapper.riskRatingDtoToRiskRating(riskRatingDto));
    }
    riskRatingRepository.saveAll(fiche.getRiskRatings());

    fiche.getCertifications().clear();
    for (CertificationDto certificationDto : ficheEsgDto.getCertifications()) {
      Certification certification =
          certificationMapper.certificationDtoToCertification(certificationDto);
      fiche.getCertifications().add(certification);
    }
    certificationRepository.saveAll(fiche.getCertifications());

    fiche.getIncidents().clear();
    for (IncidentDto incidentDto : ficheEsgDto.getIncidents()) {
      fiche.getIncidents().add(incidentMapper.incidentDtoToIncident(incidentDto));
    }
    incidentRepository.saveAll(fiche.getIncidents());

    fiche.getContacts().clear();
    for (ContactNameDto contactName : ficheEsgDto.getContacts()) {
      fiche.getContacts().add(contactMapper.contactNameDtoToContact(contactName));
    }

    saveFicheEsgDocuments(ficheEsgDto, fiche);

    fiche = ficheESGrepository.save(fiche);
    /** save dynamic link */
    saveDealESGDynamicLinks(company, fiche);
    return ficheESGMapper.ficheESGToFicheESGDto(fiche);
  }

  public void saveFicheEsgDocuments(FicheESGDto ficheEsgDto, FicheESG fiche) {
    fiche.getDocuments().clear();
    if (ficheEsgDto.getDocuments() != null) {
      List<Document> documents = new ArrayList<>();
      Document document;
      for (DocumentDto documentDto : ficheEsgDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      fiche.getDocuments().addAll(documents);
    }
  }

  private void saveFicheEsgSitesLocation(FicheESGDto ficheEsgDto, FicheESG fiche) {
    fiche.getSitesLocation().clear();
    for (SiteLocationDto siteDto : ficheEsgDto.getSitesLocation()) {
      SiteLocation siteLocation = siteLocationMapper.siteLocationDtoToSiteLocation(siteDto);
      siteLocationRepository.save(siteLocation);
      fiche.getSitesLocation().add(siteLocation);
    }
    siteLocationRepository.saveAll(fiche.getSitesLocation());
  }

  public void saveFicheEsgVisitHistory(FicheESGDto ficheEsgDto, FicheESG fiche) {
    fiche.getVisitHistory().clear();
    for (VisitDto visitDto : ficheEsgDto.getVisitHistory()) {
      Visit visit = visitMapper.visitDtoToVisit(visitDto);
      visitRepository.save(visit);
      visit.getMadeBy().clear();
      for (AfricinvestEntityDto entity : visitDto.getMadeBy()) {
        visit
            .getMadeBy()
            .add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(entity));
      }
      fiche.getVisitHistory().add(visit);
    }
    visitRepository.saveAll(fiche.getVisitHistory());
  }

  @Override
  @Transactional
  public FicheESGDto saveFiche(Long dealId, FicheESGDto ficheEsgDto)
      throws DealNotFoundException, CompanyNotFoundException {

    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    if (deal.getCompany() == null) {
      throw new CompanyNotFoundException();
    }
    Company company = deal.getCompany();

    if (ficheEsgDto.getId() != null) {
      FicheESG savedFicheESG = ficheESGrepository.findById(ficheEsgDto.getId()).orElse(null);
      List<Contact> oldESGsContacts = getOldESGs(savedFicheESG);
      List<Contact> oldESGSContactToBeRemoved = getOldAESGsDynamicLinksToBeRemoved(oldESGsContacts,
          ficheESGMapper.ficheESGDtoToFicheESG(ficheEsgDto));
      deleteESGsContactsDynamicLink(company, oldESGSContactToBeRemoved);
    }

    return saveFicheByCompany(company, ficheEsgDto);
  }

  public List<Contact> getOldESGs(FicheESG ficheESG) {
    List<Contact> oldcontacts = new ArrayList<>();
    if (ficheESG != null && ficheESG.getContacts() != null && !ficheESG.getContacts().isEmpty()) {
      oldcontacts = ficheESG.getContacts();
    }
    return oldcontacts;
  }

  public List<Contact> getOldAESGsDynamicLinksToBeRemoved(List<Contact> oldContacts,
      FicheESG ficheESG) {
    List<Contact> contactsToSave = ficheESG.getContacts();
    List<Long> contactsToSaveDynamicLinksIds = contactsToSave.stream().map(esg -> esg.getId()).toList();
    List<Contact> olContactsToRemove = oldContacts.stream()
        .filter(old -> !contactsToSaveDynamicLinksIds.contains(old.getId())).toList();
    return olContactsToRemove;
  }

  public void deleteESGsContactsDynamicLink(Company company, List<Contact> oldContactsToRemove) {
    List<Long> contactsIds = oldContactsToRemove.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(contactsIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(company, summary);
    }
  }

  public void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary) {

    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinks(company, summary, LinkTypeEnum.HSE_DIRECTOR.getLabelKey());
      }
    }
  }

  public void saveDealESGDynamicLinks(Company company, FicheESG ficheESG) {
    if (company != null && ficheESG.getContacts() != null && !ficheESG.getContacts().isEmpty()) {
      List<Long> contactIds = ficheESG.getContacts().stream().map(contact -> contact.getId()).collect(Collectors.toList());
      List<AfricinvestEntitySummary> africinvestEntitySummaries = africinvestEntitySummaryRepository.findAllByIdIn(contactIds);

      Map<Long, AfricinvestEntitySummary> africinvestEntitySummariesMap = africinvestEntitySummaries.stream()
          .collect(Collectors.toMap(AfricinvestEntitySummary::getId, entity -> entity));

      AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(company.getId()).get();
      for (Contact contact : ficheESG.getContacts()) {
        AfricinvestEntitySummary summary = africinvestEntitySummariesMap.get(contact.getId());
        if (summary != null) {
          if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
            saveDealESGContactDynamicLinks(summary, company, companyEntity);
          }
        }
      }
    }
  }

  public void saveDealESGContactDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity) {
    iContactDynamicLinkService.saveCompanyContactDynamicLinks(summary, company, companyEntity,
        LinkTypeEnum.HSE_DIRECTOR.getParentLinkType().getLabelKey(), LinkTypeEnum.HSE_DIRECTOR.getLabelKey(),
        DynamicLinkTypeIdentifierEnum.ESG.getLabelKey());
  }

  @Override
  @Transactional
  public FicheESGDto saveFicheByCompany(Long companyId, FicheESGDto ficheEsgDto)
      throws CompanyNotFoundException {
    if (companyId == null) {
      throw new CompanyNotFoundException();
    }
    Company company = companyRepository.findById(companyId).orElse(null);
    return saveFicheByCompany(company, ficheEsgDto);
  }

  @Override
  @Transactional
  public FicheESGDto getFiche(Long dealId, Integer revisionId)
      throws DealNotFoundException, CompanyNotFoundException {
    FicheESGDto fiche;
    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal != null) {
      if (deal.getCompany() != null) {
        FicheESG ficheESG = findFicheESGFromRepositoryByCompanyId(deal.getCompany(), revisionId);
        if (ficheESG != null) {
          fiche = ficheESGMapper.ficheESGToFicheESGDto(ficheESG);
        } else {
          fiche = new FicheESGDto();
        }
        List<CompanyKeyDate> companyKeyDateList = deal.getCompany().getCompanyKeyDates();
        if (!companyKeyDateList.isEmpty()) {
          List<Date> investmentDates = deal.getCompany().getCompanyKeyDates().stream()
              .filter(
                  companyKeyDate ->
                      companyKeyDate
                          .getCompanyKeyParameter()
                          .getValue()
                          .equals("Investment Date"))
              .map(CompanyKeyDate::getDate).toList();
          if (!investmentDates.isEmpty()) {
            fiche.setInvestmentDate(investmentDates.get(0));
          }
        }
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
    return fiche;
  }

  public FicheESG findFicheESGFromRepositoryByCompanyId(Company company, Integer revisionId) {
    if (revisionId == null) {
      return ficheESGrepository.findFicheESGByCompany_Id(company.getId());
    } else {
      return company.getFicheESG();
    }
  }

  @Override
  @Transactional
  public FicheESGDto getFicheByCompany(Long companyId) throws CompanyNotFoundException {
    FicheESGDto fiche;
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null && company.getFicheESG() != null) {
      fiche = ficheESGMapper.ficheESGToFicheESGDto(company.getFicheESG());
    } else {
      throw new CompanyNotFoundException();
    }
    return fiche;
  }

  @Override
  @Transactional
  public ESGActionPlanDto savePortfolioESGActionPlan(ESGActionPlanDto actionPlan)
      throws CompanyNotFoundException {
    Company company = companyRepository.findById(actionPlan.getCompany().getId()).orElse(null);
    if (company != null) {
      if (!company.getActionPlans().isEmpty()) {
        company.setActionPlans(new ArrayList<>());
      }
      ESGActionPlan actionPlanToSave = companyMapper.esgActionPlanDtoToESGActionPlan(actionPlan);
      actionPlanToSave.setCompany(company);
      if (actionPlanToSave.getId() == null) {
        Integer maxFinding =
            Math.toIntExact(esgActionPlanRepository.countByCompanyId(company.getId())) + 1;
        actionPlanToSave.setFinding(maxFinding);
        actionPlanToSave.setCreationDate(new Date());
      }
      deleteEsgActionPlanLink(actionPlan, company, actionPlanToSave);
      if (!actionPlan.getHistory().isEmpty()) {
        actionPlanToSave.getHistory().clear();
        List<ESGActionPlanHistory> histories =
            CollectionUtils.toList(actionplanHistoryRepository.saveAll(actionPlan.getHistory()));
        actionPlanToSave.setHistory(histories);
        ESGActionPlanHistory history = sortHistoriesByDate(histories).get(0);
        if (history.getProgress() != null) {
          actionPlanToSave.setProgress(history.getProgress());
        }
        if (history.getDate() != null) {
          actionPlanToSave.setReviewDate(history.getDate());
        }
        if (history.getDescription() != null) {
          actionPlanToSave.setComment(history.getDescription());
        }
      }
      ESGActionPlan savedActionPlan = esgActionPlanRepository.save(actionPlanToSave);
      saveDealEsgResponsableDynamicLinks(company, savedActionPlan);
      return companyMapper.esgActionPlanToESGActionPlanDto(savedActionPlan);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  public void deleteEsgActionPlanLink(ESGActionPlanDto actionPlan, Company company, ESGActionPlan actionPlanToSave) {
    if (actionPlan.getId() != null) {
      List<AfricinvestEntity> oldResponsables = getOldActionPlanResponsables(actionPlan.getId());
      List<AfricinvestEntity> oldResponsablesToRemove = getOldActionPlanResponsablesDynamicLinksToBeRemoved(oldResponsables,
          actionPlanToSave);
      ActionPlanCategoryEnum actionPlanCategoryEnum = ActionPlanCategoryEnum.ESG;
      if (actionPlan.getActionPlanCategory() != null && actionPlan.getActionPlanCategory().getActionPlanCategoryEnum() != null) {
        actionPlanCategoryEnum = actionPlan.getActionPlanCategory().getActionPlanCategoryEnum();
      }
      deleteESGActionPlanDynamicLink(company, oldResponsablesToRemove, actionPlanCategoryEnum);
    }
  }

  public List<ESGActionPlanHistory> sortHistoriesByDate(
      List<ESGActionPlanHistory> esgActionPlanHistory) {
    Collections.sort(esgActionPlanHistory);
    Collections.reverse(esgActionPlanHistory);
    return esgActionPlanHistory;
  }
}
