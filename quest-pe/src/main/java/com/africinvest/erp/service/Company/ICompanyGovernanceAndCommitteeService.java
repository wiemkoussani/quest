package com.africinvest.erp.service.Company;

import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.dto.committee.CommitteeMemberDto;
import com.africinvest.erp.dto.committee.CommitteeMembershipDto;
import com.africinvest.erp.dto.committee.GovernanceViewDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

public interface ICompanyGovernanceAndCommitteeService {

  CommitteeMemberDto saveCommitteeMemberByEntity(
      Long entityId, CommitteeMemberDto memberDto, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException;

  GovernanceViewDto getGovernanceCommitteeByEntity(
      Long entityId, Integer revisionId, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException;

  public GovernanceViewDto saveCompanyGovernanceWithLink(
      Long companyId, Long dealId, GovernanceViewDto dto)
      throws DealNotFoundException, CompanyNotFoundException;

  public GovernanceViewDto saveCompanyGovernance(Long companyId, GovernanceViewDto dto)
      throws DealNotFoundException, CompanyNotFoundException;

  public void deleteCommitteMembership(Long id);

  @Transactional
  ResultListWrapper<CommitteeMembershipDto> getGovernanceCommitteePage(PageRequest page, Long ruleId, Boolean applyAccessRights);

  public void saveDealAffiliatesContactDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, CommitteeMember committeeMember);

  public void saveDealAffiliatesInvestorDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity,
      Company company, CommitteeMember committeeMember);

  public void saveDealAffiliatesFundDynamicLinks(AfricinvestEntitySummary summary, AfricinvestEntitySummary companyEntity, Company company,
      CommitteeMember committeeMember);

  public void saveDealAffiliatesCompanyDynamicLinks(AfricinvestEntitySummary summary, Company company,
      AfricinvestEntitySummary companyEntity, CommitteeMember committeeMember);

  Page getGovernanceCommitteeByEntityRevision(Long entityId, Pageable pageable);
}
