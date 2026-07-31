package com.africinvest.migration.partitions.bloc41;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.service.dealAndCompany.IDealCompanyStakeholdersService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class V1_237_0__addDealStakeholdersDynamicLinks  extends BaseJavaMigration {

    private final CompanyRepository companyRepository = SpringUtility.getBean(
            CompanyRepository.class);

    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository = SpringUtility.getBean(
            AfricinvestEntitySummaryRepository.class);

    private final IDealCompanyStakeholdersService iDealCompanyStakeholdersService = SpringUtility.getBean(
            IDealCompanyStakeholdersService.class);

    private final StakeholderRepository stakeholderRepository = SpringUtility.getBean(
            StakeholderRepository.class);

    @Override
    @Transactional
    public void migrate(Context context) throws Exception {

        List<Company> companies = new ArrayList<>(companyRepository.findAll());
        /** Companies Summaries map id-summary **/
        List<Long> companiesIds = companies.stream().map(company -> company.getId()).toList();
        List<AfricinvestEntitySummary> companiesEntitySummaries = new ArrayList<>(africinvestEntitySummaryRepository.findAllByIdIn(companiesIds));
        Map<Long, AfricinvestEntitySummary> companiesSummariesMap = new HashMap<>();
        companiesEntitySummaries.forEach(companiesEntitySummary-> companiesSummariesMap.put(companiesEntitySummary.getId(), companiesEntitySummary));

        /** Stakeholders summaries **/
        List<Deal> deals = new ArrayList<>();
        companies.forEach(company -> deals.addAll(company.getDeals()));
        List<Stakeholder> stakeholders = new ArrayList<>();
        List<Long> dealsIds = deals.stream().map(Deal::getId).toList();
        stakeholders.addAll(stakeholderRepository.findAllByDeal_IdIn(dealsIds));
        List<AfricinvestEntitySummary> stakeholdersSummaries = new ArrayList<>();
        stakeholders.stream().filter(stakeholder -> stakeholder.getStakeholderInfo()!=null)
                .forEach(stakeholder -> stakeholdersSummaries.add(stakeholder.getStakeholderInfo()));
        Map<Long, AfricinvestEntitySummary> stakeholdersSummariesMap = new HashMap<>();
        stakeholdersSummaries.forEach(sum->stakeholdersSummariesMap.put(sum.getId(), sum));

        /** migrate Deal Stakeholders **/
        saveDealStakeholdersDynamicLinks(stakeholders,companiesSummariesMap);
    }
    private void saveDealStakeholdersDynamicLinks(List<Stakeholder> stakeholders, Map<Long, AfricinvestEntitySummary> map) {

        for (Stakeholder stakeholder : stakeholders) {
            if (stakeholder.getStakeholderInfo() != null) {
                AfricinvestEntitySummary companyEntity = map.get(stakeholder.getDeal().getCompany().getId());
                AfricinvestEntitySummary summary = stakeholder.getStakeholderInfo();
                if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
                    iDealCompanyStakeholdersService.saveDealAffiliatesContactDynamicLinks(summary, stakeholder.getDeal().getCompany(), companyEntity, stakeholder);
                } else if (summary.getType().equals(AfricinvestEntityEnumType.COMPANY)) {
                    iDealCompanyStakeholdersService.saveDealAffiliatesCompanyDynamicLinks(summary, stakeholder.getDeal().getCompany(), companyEntity, stakeholder);
                } else if (summary.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
                    iDealCompanyStakeholdersService.saveDealAffiliatesInvestorDynamicLinks(summary, stakeholder.getDeal().getCompany(), companyEntity, stakeholder);
                }
            }
        }
    }
}
