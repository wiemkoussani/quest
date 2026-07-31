package com.africinvest.migration.partitions.bloc38;

import com.africinvest.erp.domain.envirementFieldsConfiguration.EnvironmentOverviewFieldsConfigurationEnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentFields;
import com.africinvest.erp.domain.parameter.EnvironmentOverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.parameter.EnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
import com.africinvest.erp.repository.parameter.EnvironmentOverviewFieldsRepository;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class V1_224_0__environmentFieldsConfigurationInit extends
    BaseJavaMigration {

  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsRepository.class);
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository = SpringUtility.getBean(
      EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository.class);

  private final EnvironmentFieldsRepository environmentFieldsRepository = SpringUtility.getBean(
      EnvironmentFieldsRepository.class);
  private final IUserManagementService userManagementService = SpringUtility.getBean(
      IUserManagementService.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<EnvironmentOverviewFields> environmentOverviewFieldsList = new ArrayList<>();
    EnvironmentOverviewFields environmentOverviewFields = new EnvironmentOverviewFields("Company Description", MandatoryFieldsEnum.AboutCompany_description);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("COMPANY ID", MandatoryFieldsEnum.AboutCompany_uniqueIdentifier);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("RIB", MandatoryFieldsEnum.AboutCompany_rib);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Sector (GICS)", MandatoryFieldsEnum.AboutCompany_dropDownSectors);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Company Name", MandatoryFieldsEnum.AboutCompany_name);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Short Name", MandatoryFieldsEnum.AboutCompany_shortName);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Alias", MandatoryFieldsEnum.AboutCompany_alias);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Company Logo", MandatoryFieldsEnum.AboutCompany_logo);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Parent group", MandatoryFieldsEnum.AboutCompany_parentGroup);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Main Contacts", MandatoryFieldsEnum.AboutCompany_mainContacts);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Legal Form", MandatoryFieldsEnum.AboutCompany_legalForm);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Tags", MandatoryFieldsEnum.AboutCompany_tags);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Phone", MandatoryFieldsEnum.AboutCompany_phone);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Sharepoint Link", MandatoryFieldsEnum.AboutDeal_dropboxLink);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Website", MandatoryFieldsEnum.AboutCompany_website);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Address", MandatoryFieldsEnum.AboutCompany_address);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Office in charge", MandatoryFieldsEnum.AboutCompany_office);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("City", MandatoryFieldsEnum.AboutCompany_city);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("State", MandatoryFieldsEnum.AboutCompany_state);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Zip Code", MandatoryFieldsEnum.AboutCompany_zipcode);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Country/Region", MandatoryFieldsEnum.AboutCompany_country);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Cash In (in FCY)", MandatoryFieldsEnum.AboutDeal_cashInAmount);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Cash Out (in FCY)", MandatoryFieldsEnum.AboutDeal_cashOutAmount);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Anticipated ownership(%)", MandatoryFieldsEnum.AboutCompany_anticipatedOwnership);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("As of Date", MandatoryFieldsEnum.AboutDeal_asOfDate);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Year", MandatoryFieldsEnum.AboutCompany_asOfYear);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Revenue", MandatoryFieldsEnum.AboutDeal_revenue);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("ebitda", MandatoryFieldsEnum.AboutDeal_ebitda);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Net Income", MandatoryFieldsEnum.AboutDeal_netIncome);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Net Equity", MandatoryFieldsEnum.AboutDeal_netEquity);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Net Debt", MandatoryFieldsEnum.AboutDeal_netDebt);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Total Assets", MandatoryFieldsEnum.AboutDeal_totalAssets);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Salaries", MandatoryFieldsEnum.AboutDeal_salaries);
    environmentOverviewFieldsList.add(environmentOverviewFields);


    environmentOverviewFields = new EnvironmentOverviewFields("Number of employees", MandatoryFieldsEnum.AboutDeal_numberOfEmployees);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Financial Currency", MandatoryFieldsEnum.AboutDeal_financialsCurrency);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Pre-money Valuation", MandatoryFieldsEnum.AboutDeal_premoneyEval);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Post Money Valuation", MandatoryFieldsEnum.AboutDeal_postmoneyEval);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("P/E", MandatoryFieldsEnum.AboutDeal_priceEarning);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("P/B", MandatoryFieldsEnum.AboutDeal_priceToBook);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Comments", MandatoryFieldsEnum.AboutDeal_comments);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Countries of Operation", MandatoryFieldsEnum.AboutDeal_countriesOfOperations);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("SPV", MandatoryFieldsEnum.AboutDeal_spv);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Operation Type", MandatoryFieldsEnum.AboutDeal_operationType);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Seller", MandatoryFieldsEnum.AboutDeal_sellers);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Single or Multi country investment", MandatoryFieldsEnum.AboutDeal_singleInvestment);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Allocation Criteria", MandatoryFieldsEnum.AboutDeal_allocationCriteria);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Currency", MandatoryFieldsEnum.AboutDeal_currency);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Ticket Size (In FCY)", MandatoryFieldsEnum.AboutDeal_investmentSize);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Total Transaction Size (In FCY)", MandatoryFieldsEnum.AboutDeal_initialTicket);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Investment Range", MandatoryFieldsEnum.AboutDeal_investmentRange);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Ticket Size (In LCY)", MandatoryFieldsEnum.AboutDeal_investmentSizeLcy);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Total Transaction Size (In LCY)", MandatoryFieldsEnum.AboutDeal_initialTicketLcy);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Exchange Rate", MandatoryFieldsEnum.AboutDeal_exchangeRate);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Fund in charge", MandatoryFieldsEnum.AboutDeal_investmentEntity);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Business Description", MandatoryFieldsEnum.AboutCompany_businessDescription);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Investment Thesis", MandatoryFieldsEnum.AboutDeal_investmentThesis);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Impact Thesis", MandatoryFieldsEnum.AboutDeal_impactThesis);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Use of funds", MandatoryFieldsEnum.AboutDeal_useOfFunds);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Identified risks", MandatoryFieldsEnum.AboutDeal_identifiedRisk);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    environmentOverviewFields = new EnvironmentOverviewFields("Closing Date", MandatoryFieldsEnum.AboutCompany_closingDate);
    environmentOverviewFieldsList.add(environmentOverviewFields);

    List<EnvironmentOverviewFields> savedEnvironmentOverviewFields = environmentOverviewFieldsRepository.saveAll(environmentOverviewFieldsList);
    List<EnvironmentOverviewFieldsConfigurationEnvironmentFields> configs = new ArrayList<>();

    List<EnvironmentFields> environmentFields = environmentFieldsRepository.findAll();
    EnvironmentFields environmentFields_ERP = null;
    EnvironmentFields environmentFields_COMPANY = null;

    for (EnvironmentFields env : environmentFields) {
      if (env.getEnvironment().equals(QuestAppTypeEnum.ERP)) {
        environmentFields_ERP = env;
      } else if (env.getEnvironment().equals(QuestAppTypeEnum.COMPANY)) {
        environmentFields_COMPANY = env;
      }
    }

    for (EnvironmentOverviewFields overviewFields : savedEnvironmentOverviewFields) {
      EnvironmentOverviewFieldsConfigurationEnvironmentFields environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_ERP);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);
      environmentOverviewFieldsConfigurationEnvironmentFields =
          new EnvironmentOverviewFieldsConfigurationEnvironmentFields(overviewFields, environmentFields_COMPANY);
      configs.add(environmentOverviewFieldsConfigurationEnvironmentFields);

    }
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.saveAll(configs);

  }
}
