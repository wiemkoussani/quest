package com.africinvest.erp.service.impl.dealAndCompany;

import com.africinvest.erp.converters.mappers.DealStakeholderMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.StakeholderDto;
import com.africinvest.erp.dto.deal.StakeholdersByRoleDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyStakeholdersService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealCompanyStakeholdersServiceImpl implements IDealCompanyStakeholdersService {

  private final DealRepository dealRepository;
  private final StakeholderRepository stakeholderRepository;
  private final IDealService dealService;
  private final AuditUtils auditUtils;
  private final DealStakeholderMapper dealStakeholderMapper;
  private final IParameterTypesService parameterTypesService;
  private final ISubmittedFormService submittedFormService;
  private final SubmittedFormMapper submittedFormMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IInvestorDynamicLinkService iInvestorDynamicLinkService;
  @Override
  public List<StakeholdersByRoleDto> getDealStakeholders(Long dealId, Integer revisionId)
      throws DealNotFoundException {

    Deal deal = dealService.findDealFromRepository(dealId, revisionId);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    return findStakeholdersFromRepository(dealId, revisionId);
  }

  List<StakeholdersByRoleDto> findStakeholdersFromRepository(Long dealId, Integer revisionId) {
    List<Stakeholder> stakeholders;
    if (revisionId == null) {
      stakeholders = stakeholderRepository.findByDealId(dealId);
    } else {
      stakeholders = dealRepository.findDealStakeholdersAtSpecificRevision(dealId, revisionId);
    }

    List<ParameterDto> stakeHolderRoles =
        parameterTypesService.getCollectionByType(ParameterTypeEnum.DEAL_STAKEHOLDER_ROLE);

    Map<Long, StakeholdersByRoleDto> stakeholdersByRoleMap =
        initializeStakeholdersByRoleMap(stakeHolderRoles);

    populateStakeholdersByRoleMap(stakeholders, stakeholdersByRoleMap);

    return new ArrayList<>(stakeholdersByRoleMap.values());
  }

  private Map<Long, StakeholdersByRoleDto> initializeStakeholdersByRoleMap(
      List<ParameterDto> stakeHolderRoles) {
    Map<Long, StakeholdersByRoleDto> stakeholdersByRoleMap = new HashMap<>();
    stakeHolderRoles.forEach(
        role -> {
          StakeholdersByRoleDto stakeholdersByRole =
              StakeholdersByRoleDto.builder().role(role).stakeholders(new ArrayList<>()).build();
          stakeholdersByRoleMap.put(role.getId(), stakeholdersByRole);
        });
    return stakeholdersByRoleMap;
  }

  private void populateStakeholdersByRoleMap(
      List<Stakeholder> stakeholders, Map<Long, StakeholdersByRoleDto> stakeholdersByRoleMap) {
    stakeholders.forEach(
        stakeholder -> {
          StakeholderDto stakeholderDto =
              dealStakeholderMapper.stakeholderToDealStakeholderDto(stakeholder);
          stakeholdersByRoleMap
              .get(stakeholder.getRole().getId())
              .getStakeholders()
              .add(stakeholderDto);
        });
  }

  @Override
  public void removeStakeholder(Long stakeholderId, Long dealId) {
    Optional<Stakeholder> stakeholderOptional = stakeholderRepository.findById(stakeholderId);
    Stakeholder stakeholder = stakeholderOptional.get();
    Deal deal = stakeholder.getDeal();
    deleteDynamicLinks(deal.getCompany(),stakeholder.getStakeholderInfo(),stakeholder);
    auditUtils.activateDealAudit(deal);
    stakeholderRepository.deleteByStakeholder(stakeholderId);
    stakeholderRepository.deleteById(stakeholderId);
  }
  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary,Stakeholder stakeholder) {
    if (company!= null && summary!=null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinks(company,summary,stakeholder.getRole().getValue());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        iCompanyDynamicLinkService.deleteCompanyDynamicLinks(company,summary,stakeholder.getRole().getValue());
      } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        iInvestorDynamicLinkService.deleteDealInvestorDynamicLinks(company,summary,stakeholder.getRole().getValue());
      }
    }
  }

  @Override
  @Transactional
  public StakeholderDto saveDealStakeholder(Long dealId, StakeholderDto dto)
      throws DealNotFoundException {

    Deal deal = dealRepository.findById(dealId).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    } else {
      auditUtils.activateDealAudit(deal);
      Stakeholder stakeholder = dealStakeholderMapper.stakeholderDtoToDealStakeholder(dto);

      AfricinvestEntitySummary oldStakeholderSummary = getOldStakeholder(dto);
      if(oldStakeholderSummary!=null && dto.getStakeholderInfo()!=null){
        if (!oldStakeholderSummary.getId().equals(dto.getStakeholderInfo().getId())){
          deleteOldStakeholderDynamicLink(deal,oldStakeholderSummary,dto);
        }
      }
      if (dto.getSubmittedForm() != null) {
        SubmittedFormDto submittedFormDto =
            submittedFormService.saveSubmittedForm(dto.getSubmittedForm());
        SubmittedForm submittedForm =
            submittedFormMapper.submittedFormDtoToSubmittedForm(submittedFormDto);
        stakeholder.setSubmittedForm(submittedForm);
      }

      stakeholder.setDeal(deal);
      saveDealAffiliatesDynamicLinks(deal,stakeholder);
      return dealStakeholderMapper.stakeholderToDealStakeholderDto(
          stakeholderRepository.save(stakeholder));
    }
  }

  public AfricinvestEntitySummary getOldStakeholder(StakeholderDto dto) {
    if (dto.getId() != null) {
      Stakeholder oldStakeholder = stakeholderRepository.findById(dto.getId()).get();
      AfricinvestEntitySummary oldStakeholderInfo = oldStakeholder.getStakeholderInfo();
      return oldStakeholderInfo;
    }
    return null;
  }

  public void deleteOldStakeholderDynamicLink(Deal deal, AfricinvestEntitySummary summary, StakeholderDto dto) {
    if (summary.getId() != null) {
      iContactDynamicLinkService.deleteDealContactDynamicLinks(deal.getCompany(), summary, dto.getRole().getValue());
      iCompanyDynamicLinkService.deleteCompanyDynamicLinks(deal.getCompany(), summary, dto.getRole().getValue());
      iInvestorDynamicLinkService.deleteDealInvestorDynamicLinks(deal.getCompany(), summary, dto.getRole().getValue());
    }
  }
  private void saveDealAffiliatesDynamicLinks(Deal deal, Stakeholder stakeholder) {
    if (deal.getCompany()!= null && stakeholder!=null && stakeholder.getStakeholderInfo()!=null ) {
        AfricinvestEntitySummary summary = stakeholder.getStakeholderInfo();
        AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(deal.getCompany().getId()).get();
        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          saveDealAffiliatesContactDynamicLinks(summary, deal.getCompany(), companyEntity,stakeholder);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          saveDealAffiliatesCompanyDynamicLinks(summary, deal.getCompany(), companyEntity,stakeholder);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
          saveDealAffiliatesInvestorDynamicLinks(summary, deal.getCompany(), companyEntity,stakeholder);
        }
    }
  }
  @Override
  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder) {
    iContactDynamicLinkService.saveDealContactDynamicLinks(summary, company, companyEntity,
            LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(), stakeholder.getRole().getValue(), DynamicLinkTypeIdentifierEnum.STAKEHOLDER.getLabelKey());
  }
  @Override
  public void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder) {

    iCompanyDynamicLinkService.saveDealCompanyDynamicLinks(summary, company, companyEntity,
            LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(), stakeholder.getRole().getValue(), DynamicLinkTypeIdentifierEnum.STAKEHOLDER.getLabelKey());
  }
  @Override
  public void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, Company company, AfricinvestEntitySummary companyEntity, Stakeholder stakeholder) {

    iInvestorDynamicLinkService.saveDealInvestorDynamicLinks(summary, company, companyEntity,
            LinkTypeScopeEnum.STAKEHOLDER.getLabelKey(), stakeholder.getRole().getValue(), DynamicLinkTypeIdentifierEnum.STAKEHOLDER.getLabelKey());
  }

}
