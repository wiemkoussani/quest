package com.africinvest.migration.partitions.bloc1_5;

import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import com.africinvest.erp.dto.workflow.OverviewFieldsDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.parameter.OverviewFieldsRepository;
import com.africinvest.erp.repository.workflow.StatusRepository;
import com.africinvest.erp.service.Company.ICompanyParameterService;
import com.africinvest.erp.service.Parameter.IOverviewFieldsParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_17_0__dealStatusMigration extends BaseJavaMigration {

  private final StatusRepository statusRepository = SpringUtility.getBean(StatusRepository.class);
  private final OverviewFieldsRepository overviewFieldsRepository = SpringUtility.getBean(
      OverviewFieldsRepository.class);

  private final IParameterTypesService parameterTypesService = SpringUtility.getBean(IParameterTypesService.class);

  private final IOverviewFieldsParameterService overviewFieldsParameterService = SpringUtility.getBean(
      IOverviewFieldsParameterService.class);
  private final ICompanyParameterService companyParameterService = SpringUtility.getBean(ICompanyParameterService.class);

  @Override
  public void migrate(Context context) throws Exception {
    migrateDealStatus();
    updateAllOverviewFields();
  }

  private void migrateDealStatus() {
    List<Status> statusList = (List<Status>) statusRepository.findAll();
    statusList.forEach(s ->
    {
      if (s.getLabel().equalsIgnoreCase("In Portfolio")) {
        s.setRelatedConcreteStatus(DealStatusEnum.IN_PORTFOLIO);
      }
      if (s.getLabel().equalsIgnoreCase("Exited")) {
        s.setRelatedConcreteStatus(DealStatusEnum.EXITED);
      }
      if (s.getLabel().equalsIgnoreCase("Dead")) {
        s.setRelatedConcreteStatus(DealStatusEnum.DEAD);
      }
    });
    statusRepository.saveAll(statusList);
  }

  private List<OverviewFieldsDto> updateAllOverviewFields() {
    List<OverviewFieldsDto> result = new ArrayList<>();
    List<OverviewFields> overviewFields = overviewFieldsRepository.findAll();

    List<ParameterDto> mainTermDtos = parameterTypesService.getCollectionByType(
        ParameterTypeEnum.MAIN_TERMS);
    List<CompanyKeyDateParameterDto> companyKeyDateParameterDtos = companyParameterService.getCompanyKeyDate();
    List<ICApprovalInstrumentTypeDto> icApprovalInstrumentTypeDtos = overviewFieldsParameterService.getICApprovalInstrumentType();

    mainTermDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get()
            .setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
      }
    });
    companyKeyDateParameterDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get()
            .setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_DATES);
        overviewFields1.get().setMandatoryFieldsEnum(null);
        overviewFields1.get().setRelatedEntityEnum(null);
      }
    });
    icApprovalInstrumentTypeDtos.forEach(m -> {
      Optional<OverviewFields> overviewFields1 = overviewFields.stream()
          .filter(o -> o.getLabel().equals(m.getValue())).findFirst();
      if (overviewFields1.isPresent()) {
        overviewFields1.get()
            .setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_IC_APPROVAL);
      }
    });

    overviewFields.forEach(o -> {

      //------------------------company------------------------
      // company main information
      if (o.getLabel().equals("Company Name")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_name);
      }
      if (o.getLabel().equals("Short Name")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_shortName);
      }
      if (o.getLabel().equals("Alias")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_alias);
      }
      if (o.getLabel().equals("Parent group")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_parentGroup);
      }
      if (o.getLabel().equals("Monitoring category")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_monitoringCategory);
      }
      if (o.getLabel().equals("Company Logo")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_MAIN_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_logo);
      }

      // company region
      if (o.getLabel().equals("Address")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_address);
      }
      if (o.getLabel().equals("Countries of Operation")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_countriesOfOperations);
      }
      if (o.getLabel().equals("Country/Region")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_country);
      }
      if (o.getLabel().equals("Office in charge")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_REGION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_office);
      }
      // company other information
      if (o.getLabel().equals("Website")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_website);
      }
      if (o.getLabel().equals("Business Model Type")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_businessModelType);
      }
      if (o.getLabel().equals("Company Description")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_description);
      }
      if (o.getLabel().equals("key Stakeholders")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_stakeholders);
      }

      // company acivities
      if (o.getLabel().equals("Sector (GICS)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_sectors);
      }
      if (o.getLabel().equals("Financial/ESG Sector")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_financialESGSector);
      }
      if (o.getLabel().equals("Internal Sector")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.COMPANY_ACTIVITY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_africinvestSector);
      }

      // --------------------------deal------------------------------------------
      if (o.getLabel().equals("Fund Investment Size (In FCY)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_investmentSize);
      }
      if (o.getLabel().equals("Total Transaction Size (In FCY)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_initialTicket);
      }
      if (o.getLabel().equals("Potential Follow-on Invest.(In FCY)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_potentialFollowOnInvestment);
      }
      if (o.getLabel().equals("Currency")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_currency);
      }
      if (o.getLabel().equals("Operation Type")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_operationType);
      }
      if (o.getLabel().equals("Cash In (in FCY)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_cashInAmount);
      }
      if (o.getLabel().equals("Cash Out (in FCY)")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_cashOutAmount);
      }
      if (o.getLabel().equals("Deal Temperature")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_hotDeal);
      }
      if (o.getLabel().equals("Sub Status")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_PROFILE);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_subStatus);
      }
      // Financials at entry in (K'Lcy)
      if (o.getLabel().equals("Pre-money Valuation")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_premoneyEval);
      }
      if (o.getLabel().equals("Post Money Valuation")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_postmoneyEval);
      }
      if (o.getLabel().equals("As of Date")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_asOfDate);
      }
      if (o.getLabel().equals("Financial Currency")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_financialsCurrency);
      }
      if (o.getLabel().equals("Turnover")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_turnover);
      }
      if (o.getLabel().equals("Number of employees")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_numberOfEmployees);
      }
      if (o.getLabel().equals("Total Assets")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_totalAssets);
      }
      if (o.getLabel().equals("Net Income")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_netIncome);
      }
      if (o.getLabel().equals("Net Debt")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_KEY_FIGURES);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_netDebt);
      }
      // deal main term
      if (o.getLabel().equals("Investment Thesis")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_investmentThesis);
      }
      if (o.getLabel().equals("Sourcing Context")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sourcingContext);
      }
      if (o.getLabel().equals("Use of funds")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_useOfFunds);
      }
      if (o.getLabel().equals("Identified risks")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_identifiedRisk);
      }
      if (o.getLabel().equals("Sought transaction")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_soughtTransaction);
      }
      if (o.getLabel().equals("Business Description")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_businessDescription);
      }
      // shareholding
      if (o.getLabel().equals("Indicative Shareholding")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.COMPANY);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MAIN_TERMS);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutCompany_shareholdingText);
      }
      // deal multiples at entry
      if (o.getLabel().equals("Sales")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sales);
      }
      if (o.getLabel().equals("P/E")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_priceEarning);
      }
      if (o.getLabel().equals("P/B")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_priceToBook);
      }
      if (o.getLabel().equals("Comments")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_MULTIPLES_AT_ENTRY);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_comments);
      }
      // deal other information
      if (o.getLabel().equals("Deal Owner")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_dealOwners);
      }
      if (o.getLabel().equals("Source Type")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sourceType);
      }
      if (o.getLabel().equals("Seller")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sellers);
      }
      if (o.getLabel().equals("Source Name")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_sourceName);
      }
      if (o.getLabel().equals("Dropbox Link")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_dropboxLink);
      }
      if (o.getLabel().equals("SPV")) {
        o.setRelatedEntityEnum(OverviewFieldRelatedEntityEnum.DEAL);
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.DEAL_OTHER_INFORMATION);
        o.setMandatoryFieldsEnum(MandatoryFieldsEnum.AboutDeal_spv);
      } else if (o.getRelatedFieldSetEnum() == null) {
        o.setRelatedFieldSetEnum(OverviewFieldRelatedFieldSetEnum.OTHERS);
      }


    });
    overviewFieldsRepository.saveAll(overviewFields);
    return result;
  }
}
