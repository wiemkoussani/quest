package com.africinvest.migration.partitions.bloc41;

import com.africinvest.erp.domain.committee.CommitteMembership;
import com.africinvest.erp.domain.committee.CommitteeMember;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.service.Company.*;
import com.africinvest.erp.service.ESG.IESGService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;

public class V1_236_0__addDealCompaniesRelatedDynamicLinks extends BaseJavaMigration {

  private final ICompanySummaryService iCompanySummaryService = SpringUtility.getBean(
      ICompanySummaryService.class);

  private final ICompanyUpdateService companyUpdateService = SpringUtility.getBean(
      ICompanyUpdateService.class);


  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);

  private final ICompanyShareholdingService iCompanyShareholdingService = SpringUtility.getBean(
      ICompanyShareholdingService.class);

  private final IESGService iesgService = SpringUtility.getBean(
      IESGService.class);

  private final ICompanyGovernanceAndCommitteeService iCompanyGovernanceAndCommitteeService = SpringUtility.getBean(
      ICompanyGovernanceAndCommitteeService.class);

  private final ICompanyAffiliateService iCompanyAffiliateService = SpringUtility.getBean(
      ICompanyAffiliateService.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<Shareholding> shareholdings = new ArrayList<>();
    Slice<Company> companiesSlice = companyRepository.findAll(PageRequest.of(0, 20));
    List<Company> companies = new ArrayList<>(companiesSlice.getContent());
    while (companiesSlice.hasNext()) {
      companiesSlice = companyRepository.findAll(companiesSlice.nextPageable());
      companies.addAll(companiesSlice.getContent());
    }
    /** Companies Summaries map id-summary **/
    List<Long> companiesIds = companies.stream().map(company -> company.getId()).toList();
    List<AfricinvestEntitySummary> companiesEntitySummaries = new ArrayList<>(
        africinvestEntitySummaryRepository.findAllByIdIn(companiesIds));
    Map<Long, AfricinvestEntitySummary> companiesSummariesMap = new HashMap<>();
    companiesEntitySummaries.forEach(
        companiesEntitySummary -> companiesSummariesMap.put(companiesEntitySummary.getId(), companiesEntitySummary));

    List<Affiliate> affiliates = new ArrayList<>();
    List<CommitteeMember> committeeMembers = new ArrayList<>();
    List<ESGActionPlan> esgActionPlans = new ArrayList<>();

    for (Company company : companies) {
      affiliates.addAll(company.getAffiliates());
      committeeMembers.addAll(company.getCommitteeMembers());
      esgActionPlans.addAll(company.getActionPlans());
      shareholdings.addAll(company.getShareholdings());
    }

    List<AfricinvestEntitySummary> shareholders = new ArrayList<>();
    shareholdings.forEach(shareholding -> shareholders.add(shareholding.getShareholder()));
    List<Long> shareholdersIds = shareholders.stream().filter(shareholder -> shareholder != null).map(shareholder ->
        shareholder.getId()).toList();

    /** Shareholding summaries map id-summary **/
    List<AfricinvestEntitySummary> shareholdersEntitySummaries = new ArrayList<>(
        africinvestEntitySummaryRepository.findAllByIdIn(shareholdersIds));
    Map<Long, AfricinvestEntitySummary> shareholdersSummariesMap = new HashMap<>();
    shareholdersEntitySummaries.forEach(shareholder -> shareholdersSummariesMap.put(shareholder.getId(), shareholder));

    /** ESG Actions summaries **/

    List<AfricinvestEntity> esgActionsResponsables = new ArrayList<>();
    esgActionPlans.forEach(actionPlan -> esgActionsResponsables.addAll(actionPlan.getResponsiblesIdentities()));
    List<Long> esgActionsResponsablesIds = esgActionsResponsables.stream().filter(actionPlan -> actionPlan != null).map(actionPlan ->
        actionPlan.getId()).toList();
    List<AfricinvestEntitySummary> esgActionResponsablesSummaries = new ArrayList<>(
        africinvestEntitySummaryRepository.findAllByIdIn(esgActionsResponsablesIds));
    Map<Long, AfricinvestEntitySummary> esgActionResponsablesSummariesMap = new HashMap<>();
    esgActionResponsablesSummaries.forEach(action -> esgActionResponsablesSummariesMap.put(action.getId(), action));

    /** Governances summaries **/

    List<CommitteMembership> committeMemberships = new ArrayList<>();
    committeeMembers.forEach(actionPlan -> committeMemberships.addAll(actionPlan.getCommitteMemberships()));
    List<Long> committeMembershipsIds = committeMemberships.stream()
        .filter(committeMembership -> committeMembership != null && committeMembership.getName() != null).map(committeMembership ->
            committeMembership.getName().getId()).toList();
    List<AfricinvestEntitySummary> committeMembershipsSummaries = new ArrayList<>(
        africinvestEntitySummaryRepository.findAllByIdIn(committeMembershipsIds));
    Map<Long, AfricinvestEntitySummary> committeMembershipsSummariesMap = new HashMap<>();
    committeMembershipsSummaries.forEach(action -> committeMembershipsSummariesMap.put(action.getId(), action));

    /** Affiliates summaries **/

    List<AfricinvestEntity> affiliatesEntities = new ArrayList<>();
    affiliates.forEach(affiliate -> affiliatesEntities.add(affiliate.getName()));
    List<Long> affiliatesEntitiesIds = affiliatesEntities.stream()
        .filter(africinvestEntity -> africinvestEntity != null).map(africinvestEntity ->
            africinvestEntity.getId()).toList();
    List<AfricinvestEntitySummary> affiliatesSummaries = new ArrayList<>(
        africinvestEntitySummaryRepository.findAllByIdIn(affiliatesEntitiesIds));
    Map<Long, AfricinvestEntitySummary> affiliatesSummariesMap = new HashMap<>();
    affiliatesSummaries.forEach(action -> affiliatesSummariesMap.put(action.getId(), action));

    companies.forEach(
        company -> {
          /** migrate company Main Contacts **/
          iCompanySummaryService.saveCompanyDynamicLinks(company);
          /** migrate company Parents Groups **/
          companyUpdateService.saveParentGroupLinks(company);
          /** migrate company Shareholders **/
          saveDealShareholderDynamicLinks(company, companiesSummariesMap, shareholdersSummariesMap);
          /** migrate company ESG Action Plans **/
          saveDealEsgResponsableDynamicLinks(company, companiesSummariesMap, esgActionResponsablesSummariesMap);
          /** migrate company Governance **/
          saveDealGovernanceDynamicLinks(company, companiesSummariesMap, committeMembershipsSummariesMap);
          /** migrate company Affiliates **/
          saveDealAffiliatesDynamicLinks(company, companiesSummariesMap, affiliatesSummariesMap);

        }
    );

  }

  private void saveDealShareholderDynamicLinks(Company company, Map<Long, AfricinvestEntitySummary> map,
      Map<Long, AfricinvestEntitySummary> secondMap) {
    AfricinvestEntitySummary companyEntity = map.get(company.getId());

    for (Shareholding shareholding : company.getShareholdings()) {
      if (shareholding.getShareholder() != null) {
        AfricinvestEntitySummary summary = secondMap.get(shareholding.getShareholder().getId());

        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          iCompanyShareholdingService.saveDealShareholdersContactDynamicLinks(summary, company, companyEntity);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          iCompanyShareholdingService.saveDealShareholdersCompanyDynamicLinks(summary, company, companyEntity);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
          iCompanyShareholdingService.saveDealShareholdersFundDynamicLinks(summary, companyEntity, company);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
          iCompanyShareholdingService.saveDealShareholdersInvestorDynamicLinks(summary, companyEntity, company);
        }
      }
    }
  }

  private void saveDealEsgResponsableDynamicLinks(Company company, Map<Long, AfricinvestEntitySummary> map,
      Map<Long, AfricinvestEntitySummary> secondMap) {
    if (company.getActionPlans() != null && !company.getActionPlans().isEmpty()) {
      AfricinvestEntitySummary companyEntity = map.get(company.getId());
      for (ESGActionPlan esgActionPlan : company.getActionPlans()) {
        List<AfricinvestEntity> list = esgActionPlan.getResponsiblesIdentities();
        for (AfricinvestEntity responsable : list) {
          AfricinvestEntitySummary summary = secondMap.get(responsable.getId());
          if (summary != null && summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
            iesgService.saveDealAffiliatesContactDynamicLinks(summary, company, companyEntity,
                esgActionPlan.getActionPlanCategory().getActionPlanCategoryEnum());
          }
        }
      }
    }
  }

  private void saveDealGovernanceDynamicLinks(Company company, Map<Long, AfricinvestEntitySummary> map,
      Map<Long, AfricinvestEntitySummary> secondMap) {
    if (company.getCommiteMembers() != null && !company.getCommiteMembers().isEmpty()) {
      AfricinvestEntitySummary companyEntity = map.get(company.getId());
      for (CommitteeMember committeeMember : company.getCommitteeMembers()) {
        for (CommitteMembership committeMembership : committeeMember.getCommitteMemberships()) {
          AfricinvestEntitySummary summary = secondMap.get(committeMembership.getName().getId());
          if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
            iCompanyGovernanceAndCommitteeService.saveDealAffiliatesContactDynamicLinks(summary, company, companyEntity, committeeMember);
          } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
            iCompanyGovernanceAndCommitteeService.saveDealAffiliatesCompanyDynamicLinks(summary, company, companyEntity, committeeMember);
          } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
            iCompanyGovernanceAndCommitteeService.saveDealAffiliatesFundDynamicLinks(summary, companyEntity, company, committeeMember);
          } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
            iCompanyGovernanceAndCommitteeService.saveDealAffiliatesInvestorDynamicLinks(summary, companyEntity, company, committeeMember);
          }
        }

      }
    }
  }

  private void saveDealAffiliatesDynamicLinks(Company company, Map<Long, AfricinvestEntitySummary> map,
      Map<Long, AfricinvestEntitySummary> secondMap) {
    AfricinvestEntitySummary companyEntity = map.get(company.getId());
    if (company.getAffiliates() != null && !company.getAffiliates().isEmpty()) {
      for (Affiliate affiliate : company.getAffiliates()) {
        AfricinvestEntitySummary summary = secondMap.get(affiliate.getName().getId());
        if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
          iCompanyAffiliateService.saveDealAffiliatesContactDynamicLinks(summary, company, companyEntity);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
          iCompanyAffiliateService.saveDealAffiliatesCompanyDynamicLinks(summary, company, companyEntity);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.FUND)) {
          iCompanyAffiliateService.saveDealAffiliatesFundDynamicLinks(summary, companyEntity, company);
        } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
          iCompanyAffiliateService.saveDealAffiliatesInvestorDynamicLinks(summary, companyEntity, company);
        }
      }

    }
  }
}
