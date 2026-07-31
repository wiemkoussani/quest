package com.africinvest.migration.partitions.bloc31;

import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_195_0__AddExtraDetailsToAfricinvestEntitySummary extends BaseJavaMigration {


  private final AfricinvestEntitySummaryRepository summaryRepository = SpringUtility.getBean(
      AfricinvestEntitySummaryRepository.class);
  private final CompanyRepository companyRepository = SpringUtility.getBean(
      CompanyRepository.class);
  private final ContactRepository contactRepository = SpringUtility.getBean(
      ContactRepository.class);
  private final AIUserRepository aiUserRepository = SpringUtility.getBean(
      AIUserRepository.class);
  private final FundRepository fundRepository = SpringUtility.getBean(
      FundRepository.class);

  private final InvestorRepository investorRepository = SpringUtility.getBean(
      InvestorRepository.class);


  @Transactional
  @Override
  public void migrate(Context context) throws Exception {

    Iterable<AfricinvestEntitySummary> all = summaryRepository.findAll();
    all.forEach(aeSummary -> {
      if (aeSummary.getType() == AfricinvestEntityEnumType.CONTACT) {

        Contact contact = contactRepository.getReferenceById(aeSummary.getId());
        aeSummary.setExtraDetails(new ContactExtraDetails(contact));

      } else if (aeSummary.getType() == AfricinvestEntityEnumType.USER) {
        AIUser user = aiUserRepository.getById(aeSummary.getId());

        aeSummary.setExtraDetails(new UserExtraDetails(user));

      } else if (aeSummary.getType() == AfricinvestEntityEnumType.INVESTOR) {
        Investor investor = investorRepository.findByInvestorEntityId(aeSummary.getId());
        aeSummary.setExtraDetails(new InvestorExtraDetails(investor));
      } else if (aeSummary.getType() == AfricinvestEntityEnumType.COMPANY) {

        Company company;
        if (aeSummary.getCategory() != AfricinvestEntityCategoryEnum.INVESTOR) {
          company = companyRepository.getReferenceById(aeSummary.getId());
          if (company != null) {
            aeSummary.setExtraDetails(new CompanyExtraDetails(company));
          }
        } else {
          company = companyRepository.findByInvestor_Id(aeSummary.getId());
          aeSummary.setExtraDetails(new CompanyExtraDetails(company));
        }
      } else if (aeSummary.getType() == AfricinvestEntityEnumType.FUND) {
        Fund fund = fundRepository.getById(aeSummary.getId());
        aeSummary.setExtraDetails(new FundExtraDetails(fund));
      }
    });
  }

}
