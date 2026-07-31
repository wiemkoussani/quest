package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.relations.DynamicLink;
import com.africinvest.erp.dto.committee.CommitteeMemberDto;
import com.africinvest.erp.dto.committee.CommitteeMembershipDto;
import com.africinvest.erp.dto.committee.GovernanceViewDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.dto.relations.LinkTypeScopeEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.dynamicLinks.DynamicLinkTypeIdentifierEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.committee.CommitteMembershipRepository;
import com.africinvest.erp.repository.committee.CommitteeMemberRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.relations.DynamicLinkRepository;
import com.africinvest.erp.service.Company.ICompanyGovernanceAndCommitteeService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.ComplianceRule.IComplianceRuleService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.DynamicLink.IInvestorDynamicLinkService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyGovernanceAndCommitteeServiceImpl
    implements ICompanyGovernanceAndCommitteeService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyRepository companyRepository;
  private final CommitteMembershipRepository committeMembershipRepository;
  private final AuditUtils auditUtils;
  private final ICompanyService companyService;
  private final CompanyMapper companyMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final DealRepository dealRepository;
  private final CommitteeMemberRepository committeeMemberRepository;
  private final ISubmittedFormService submittedFormService;
  private final SubmittedFormMapper submittedFormMapper;
  private final DynamicLinkRepository dynamicLinkRepo;
  private final FundRepository fundRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ICompanyDynamicLinkService iCompanyDynamicLinkService;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IInvestorDynamicLinkService iInvestorDynamicLinkService;
  private final IComplianceRuleService ruleService;
  private final CommitteeMapper committeeMapper;

  @Override
  @Transactional
  public CommitteeMemberDto saveCommitteeMemberByEntity(
      Long entityId, CommitteeMemberDto memberDto, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      CommitteeMember committeMemberDom =
          companyMapper.committeeMemberDtoToCommitteeMember(memberDto);
      committeMemberDom.setCompany(company);
      if (memberDto.getId() != null) {
        List<CommitteMembership> oldMemerShips = getOldCommiteeMemberShips(memberDto.getId());
        List<CommitteMembership> oldMemerShipsDynamicsTORemove = getListOldCommitteMembershipsDynamicLinksToBeRemoved(oldMemerShips,
            committeMemberDom);
        for (CommitteMembership committeMembership : oldMemerShipsDynamicsTORemove) {
          deleteCommitteMembershipDynamicLink(committeMembership, memberDto.getCommitteeMemberShipParam().getValue());
        }
      }
      CommitteeMember savedMember = committeeMemberRepository.save(committeMemberDom);
      savedMember.getCommitteMemberships().clear();
      memberDto
          .getCommitteMemberships()
          .forEach(
              governance -> {
                CommitteMembership governanceDom =
                    companyMapper.committeeMembershipDtoToCommitteMemberShip(governance);
                if (governance.getSubmittedForm() != null) {
                  SubmittedFormDto submittedFormDto =
                      submittedFormService.saveSubmittedForm(governance.getSubmittedForm());
                  SubmittedForm submittedForm =
                      submittedFormMapper.submittedFormDtoToSubmittedForm(submittedFormDto);
                  governanceDom.setSubmittedForm(submittedForm);
                }
                governanceDom.setCompany(company);
                governanceDom.setCommitteeMember(savedMember);
                CommitteMembership savedGovernance =
                    committeMembershipRepository.save(governanceDom);
                savedMember.getCommitteMemberships().add(savedGovernance);
              });
      company.getCommitteeMembers().add(savedMember);
      saveDealAffiliatesDynamicLinks(company, savedMember);
      return companyMapper.committeeMemberToCommitteeMemberDto(savedMember);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  public List<CommitteMembership> getOldCommiteeMemberShips(Long id) {
    CommitteeMember committeeMember = committeeMemberRepository.findById(id).get();
    List<CommitteMembership> oldCommiteeMemberShips = committeeMember.getCommitteMemberships();
    return oldCommiteeMemberShips;
  }

  public List<CommitteMembership> getListOldCommitteMembershipsDynamicLinksToBeRemoved(List<CommitteMembership> oldCommiteeMemberShips,
      CommitteeMember committeeMember) {
    List<CommitteMembership> committeMemberships = committeeMember.getCommitteMemberships();
    List<Long> committeMembershipsDynamicLinksIds = committeMemberships.stream().map(cmt -> cmt.getNameShortcut().getId()).toList();
    List<CommitteMembership> oldCommitteMembershipsToRemove = oldCommiteeMemberShips.stream()
        .filter(old -> !committeMembershipsDynamicLinksIds.contains(old.getNameShortcut().getId())).toList();
    return oldCommitteMembershipsToRemove;
  }

  private void saveDealAffiliatesDynamicLinks(Company company, CommitteeMember committeeMember) {
    if (company != null && committeeMember.getCommitteMemberships() != null && !committeeMember.getCommitteMemberships().isEmpty()) {
      for (CommitteMembership committeeMembership : committeeMember.getCommitteMemberships()) {
        AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(committeeMembership.getName().getId()).get();
        AfricinvestEntitySummary companyEntity = africinvestEntitySummaryRepository.findById(company.getId()).get();

        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          saveDealAffiliatesContactDynamicLinks(summary, company, companyEntity, committeeMember);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          saveDealAffiliatesCompanyDynamicLinks(summary, company, companyEntity, committeeMember);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
          saveDealAffiliatesFundDynamicLinks(summary, companyEntity, company, committeeMember);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
          saveDealAffiliatesInvestorDynamicLinks(summary, companyEntity, company, committeeMember);
        }
      }
    }
  }

  @Override
  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, CommitteeMember committeeMember) {
    iContactDynamicLinkService.saveCompanyContactDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(), committeeMember.getCommitteeMemberShipParam().getValue(),
        DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());
  }

  @Override
  public void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company, CommitteeMember committeeMember) {
    iInvestorDynamicLinkService.saveDealInvestorDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(), committeeMember.getCommitteeMemberShipParam().getValue(),
        DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());
  }

  @Override
  public void saveDealAffiliatesFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity, Company company,
      CommitteeMember committeeMember) {
    Fund relatedFund = fundRepository.findById(summary.getId()).get();
    DynamicLink savedDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            summary.getId(),
            relatedFund.getId(),
            LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());

    DynamicLink savedFundDynamicLink =
        dynamicLinkRepo.findByEntitySummary_IdAndFund_IdAndLinkTypeAndTypeIdentifier(
            relatedFund.getId(),
            summary.getId(),
            LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(),
            DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());

    if (savedFundDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              relatedFund,
              companyEntity,
              LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(),
              committeeMember.getCommitteeMemberShipParam().getValue(),
              relatedFund.getName(),
              AfricinvestEntityEnumType.FUND,
              DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());

      dynamicLinkRepo.save(dynamicLink);
    }

    if (savedDynamicLink == null) {
      DynamicLink dynamicLink =
          new DynamicLink(
              company,
              summary,
              LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(),
              committeeMember.getCommitteeMemberShipParam().getValue(),
              company.getName(),
              AfricinvestEntityEnumType.COMPANY,
              DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());
      dynamicLinkRepo.save(dynamicLink);
    }
  }

  @Override
  public void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, CommitteeMember committeeMember) {
    iCompanyDynamicLinkService.saveDealCompanyDynamicLinks(summary, company, companyEntity,
        LinkTypeScopeEnum.COMPANY_GOVERNANCE.getLabelKey(), committeeMember.getCommitteeMemberShipParam().getValue(),
        DynamicLinkTypeIdentifierEnum.COMPANY_GOVERNANCE.getLabelKey());
  }

  @Override
  public Page getGovernanceCommitteeByEntityRevision(Long entityId, Pageable pageable) {
    return getGovernanceCommitteeByEntityRevision(entityId, pageable.getPageNumber(), pageable.getPageSize());
  }

  @Override
  @Transactional
  public GovernanceViewDto getGovernanceCommitteeByEntity(
      Long entityId, Integer revisionId, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException {
    GovernanceViewDto governanceViewDto = new GovernanceViewDto();
    Company company =
        companyService.findCompanyByEntityIdAndRevisionId((throughDeal.length > 0), entityId, revisionId);
    if (company != null) {
      if (company.getAuditorsList() != null) {
        Set<AfricinvestEntityDto> entityDtos =
            company.getAuditorsList().stream()
                .map(africinvestEntityMapper::africinvestEntityToAfricinvestEntityDto)
                .collect(Collectors.toSet());
        governanceViewDto.setAuditorsList(entityDtos);
      }
      governanceViewDto.setCommitteeMemberDtos(
          company.getCommitteeMembers().stream()
              .map(companyMapper::committeeMemberToCommitteeMemberDto)
              .collect(Collectors.toList()));
    } else {
      throw new CompanyNotFoundException();
    }
    return governanceViewDto;
  }

  @Transactional
  @Override
  public ResultListWrapper<CommitteeMembershipDto> getGovernanceCommitteePage(
      PageRequest page, Long ruleId, Boolean applyAccessRights) {
    List<CommitteeMember> committeeMembers;
    Long count = 0l;
    if (ruleId == -1) {
      Page<CommitteeMember> committeeMeetingPage = committeeMemberRepository.findAll(page);
      committeeMembers = committeeMeetingPage.getContent();
      count = committeeMeetingPage.getTotalElements();
    } else {
      ResultListWrapper<CommitteeMember> activitiesCollections =
          ruleService.applyRulePageByIdWithConvertion(ruleId, page, applyAccessRights);
      committeeMembers = new ArrayList<>(activitiesCollections.getResults());
      count = activitiesCollections.getCount();
    }

    Set<CommitteeMembershipDto> allMemberships = committeeMembers.stream()
        .flatMap(committeeMember -> companyMapper.committeeMemberToCommitteeMemberDto(committeeMember)
            .getCommitteMemberships().stream())
        .collect(Collectors.toMap(
            membership -> membership.getName().getId(), // Key: name.id
            membership -> membership,                  // Value: CommitteeMembershipDto itself
            (existing, replacement) -> existing,       // If duplicate key, keep the existing value
            LinkedHashMap::new                         // Maintain insertion order
        ))
        .values()
        .stream()
        .collect(Collectors.toSet());
    return new ResultListWrapper<>(count, allMemberships);
  }

  @Transactional
  public Page getGovernanceCommitteeByEntityRevision(
      Long entityId, int page, int itemPerPage, boolean... throughDeal) {
    Company company = null;
    try {
      company = extractCompany((throughDeal.length > 0), entityId);
    } catch (DealNotFoundException e) {
      logger.error("An error occurred", e);
    }
    Revisions<Integer, Company> revision = companyRepository.findRevisions(company.getId());
    List<Revision> list = new ArrayList<>();
    int i = 0;
    boolean emptyFiels = false;
    for (Revision<Integer, Company> revision1 : revision.getContent()) {
      if (i == 0) {
        list.add(revision1);
      } else {
        if (revision1.getEntity().getLegalForm() == null && !emptyFiels) {
          emptyFiels = true;
          list.add(revision1);
          i++;
          continue;
        } else if (emptyFiels && revision1.getEntity().getLegalForm() == null) {
          i++;
          continue;
        } else if (emptyFiels
            && (revision1.getEntity().getLegalForm() != null
            || revision1.getEntity().getAuditors() != null)) {
          emptyFiels = false;
          list.add(revision1);
        } else if (((revision1.getEntity().getLegalForm() != null
            && revision.getContent().get(i - 1).getEntity().getLegalForm() != null)
            && (!revision1
            .getEntity()
            .getLegalForm()
            .getId()
            .equals(revision.getContent().get(i - 1).getEntity().getLegalForm().getId())))
            || ((revision1.getEntity().getAuditors() != null
            && revision.getContent().get(i - 1).getEntity().getAuditors() != null)
            && (!revision1
            .getEntity()
            .getAuditors()
            .getId()
            .equals(revision.getContent().get(i - 1).getEntity().getAuditors().getId())))) {
          list.add(revision1);
        } else if ((revision1.getEntity().getLegalForm() != null
            && revision.getContent().get(i - 1).getEntity().getLegalForm() == null)
            || (revision1.getEntity().getLegalForm() == null
            && revision.getContent().get(i - 1).getEntity().getLegalForm() != null)
            || (revision1.getEntity().getAuditors() != null
            && revision.getContent().get(i - 1).getEntity().getAuditors() == null)
            || (revision1.getEntity().getAuditors() == null
            && revision.getContent().get(i - 1).getEntity().getAuditors() != null)) {
          list.add(revision1);
        }
      }
      i++;
    }
    final Page result;
    if (revision.isEmpty() || revision == null) {
      result =
          new PageImpl<>(new ArrayList<Revision>(), PageRequest.of(page, itemPerPage), list.size());
    } else {
      List<Revision> userSubList =
          list.subList(itemPerPage * (page), Math.min(itemPerPage * (page + 1), (list.size())));
      result = new PageImpl<>(userSubList, PageRequest.of(page, itemPerPage), list.size());
    }
    return result;
  }

  @Override
  @Transactional
  public GovernanceViewDto saveCompanyGovernanceWithLink(
      Long companyId, Long dealId, GovernanceViewDto dto)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {

      auditUtils.activateDealAudit(company);
      if (dto.getAuditorsList() != null) {
        Set<AfricinvestEntity> savedAuditors = new HashSet<>(company.getAuditorsList());

        savedAuditors.removeIf(
            auditor ->
                dto.getAuditorsList().stream()
                    .anyMatch(auditorDto -> Objects.equals(auditorDto.getId(), auditor.getId())));
        savedAuditors.forEach(
            auditor -> {
              DynamicLink savedDynamicLink =
                  dynamicLinkRepo.findByEntitySummary_IdAndDeal_IdAndLinkTypeAndTypeIdentifier(
                      auditor.getId(),
                      dealId,
                      LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey(),
                      "AUDITORS");
              if (savedDynamicLink != null) {
                dynamicLinkRepo.deleteById(savedDynamicLink.getId());
              }
            });

        Set<AfricinvestEntity> auditors =
            dto.getAuditorsList().stream()
                .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
                .collect(Collectors.toSet());

        auditors.forEach(
            africinvestEntity -> {
              DynamicLink savedDynamicLink =
                  dynamicLinkRepo.findByEntitySummary_IdAndDeal_IdAndLinkTypeAndTypeIdentifier(
                      africinvestEntity.getId(),
                      dealId,
                      LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey(),
                      "AUDITORS");

              if (savedDynamicLink == null) {
                Optional<Deal> dealOptional = dealRepository.findById(dealId);
                Optional<AfricinvestEntitySummary> entitySummaryOptional =
                    africinvestEntitySummaryRepository.findById(africinvestEntity.getId());
                if (dealOptional.isPresent() && entitySummaryOptional.isPresent()) {
                  Deal deal = dealOptional.get();
                  DynamicLink dynamicLink =
                      new DynamicLink(
                          "AUDITORS",
                          deal,
                          entitySummaryOptional.get(),
                          LinkTypeEnum.AUDITOR.getParentLinkType().getLabelKey(),
                          LinkTypeEnum.AUDITOR.getLabelKey(),
                          deal.getDealName(),
                          AfricinvestEntityEnumType.COMPANY);
                  dynamicLinkRepo.save(dynamicLink);
                }
              }
            });
        company.setAuditorsList(auditors);
      }
      companyRepository.save(company);
      return getGovernanceCommitteeByEntity(company.getId(), null);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  public GovernanceViewDto saveCompanyGovernance(Long companyId, GovernanceViewDto dto)
      throws DealNotFoundException, CompanyNotFoundException {
    Company company = companyRepository.findById(companyId).orElse(null);
    if (company != null) {
      auditUtils.activateDealAudit(company);
      if (dto.getAuditorsList() != null) {
        Set<AfricinvestEntity> auditors =
            dto.getAuditorsList().stream()
                .map(africinvestEntityMapper::africinvestEntityDtoToAfricinvestEntity)
                .collect(Collectors.toSet());
        company.setAuditorsList(auditors);
      }
      companyRepository.save(company);
      return getGovernanceCommitteeByEntity(company.getId(), null);
    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  @Transactional
  public void deleteCommitteMembership(Long id) {
    CommitteMembership committeMembership = committeMembershipRepository.findById(id).get();
    CommitteeMember committeeMember = committeMembership.getCommitteeMember();
    String linkSubType = committeeMember.getCommitteeMemberShipParam().getValue();
    deleteCommitteMembershipDynamicLink(committeMembership, linkSubType);
    committeMembershipRepository.deleteById(id);
  }

  public void deleteCommitteMembershipDynamicLink(CommitteMembership committeMembership, String linkSubType) {
    Company company = committeMembership.getCompany();
    AfricinvestEntitySummary summary = committeMembership.getName().getSummary();
    deleteDynamicLinks(company, summary, linkSubType);
  }

  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary, String linkSubType) {
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubType);
        dynamicLinkRepo.deleteByContact_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubType);

      } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubType);
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubType);

      } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubType);
        dynamicLinkRepo.deleteByFund_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubType);

      } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        dynamicLinkRepo.deleteByCompany_IdAndEntitySummary_IdAndLinkSubType(company.getId(), summary.getId(), linkSubType);
        dynamicLinkRepo.deleteByInvestor_IdAndEntitySummary_IdAndLinkSubType(summary.getId(), company.getId(), linkSubType);
      }
    }
  }

  private Company extractCompany(boolean fromDeal, Long entityId) throws DealNotFoundException {
    if (fromDeal) {
      Deal deal = dealRepository.findById(entityId).orElse(null);
      if (deal != null) {
        return deal.getCompany();
      } else {
        throw new DealNotFoundException();
      }
    } else {
      return companyRepository.findById(entityId).orElse(null);
    }
  }
}
