package com.africinvest.migration.partitions.bloc70;

import com.africinvest.erp.domain.formBuilder.CustomForm;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.repository.formBuilder.CustomFormRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

public class V1_346_0__updateParentModuleFieldForCustomFormTable extends BaseJavaMigration {

  private final CustomFormRepository customFormRepository = SpringUtility.getBean(CustomFormRepository.class);

  Map<SubModuleScopeEnum, CustomFormModulesEnum> map = Map.ofEntries(
      Map.entry(SubModuleScopeEnum.CONTACT_PROFILE, CustomFormModulesEnum.CONTACT),
      Map.entry(SubModuleScopeEnum.CONTACT_KYC, CustomFormModulesEnum.CONTACT),
      Map.entry(SubModuleScopeEnum.FUND_PROFILE, CustomFormModulesEnum.FUND),
      Map.entry(SubModuleScopeEnum.COMPANY_PROFILE, CustomFormModulesEnum.COMPANY),
      Map.entry(SubModuleScopeEnum.DEAL_OVERVIEW, CustomFormModulesEnum.DEAL),
      Map.entry(SubModuleScopeEnum.KEY_FIGURES, CustomFormModulesEnum.DEAL),
      Map.entry(SubModuleScopeEnum.VALUATION_AT_ENTRY, CustomFormModulesEnum.DEAL),
      Map.entry(SubModuleScopeEnum.EXIT_OUTLOOK, CustomFormModulesEnum.DEAL),
      Map.entry(SubModuleScopeEnum.INVESTOR_PROFILE, CustomFormModulesEnum.INVESTOR),
      Map.entry(SubModuleScopeEnum.INVESTOR_KYC, CustomFormModulesEnum.INVESTOR),
      Map.entry(SubModuleScopeEnum.ESG_SNAPSHOT, CustomFormModulesEnum.ESG),
      Map.entry(SubModuleScopeEnum.STAKEHOLDER_PROFILE, CustomFormModulesEnum.STAKEHOLDER),
      Map.entry(SubModuleScopeEnum.SHAREHOLDER_PROFILE, CustomFormModulesEnum.SHAREHOLDER),
      Map.entry(SubModuleScopeEnum.COMMITTEE_MEMBERSHIP_PROFILE, CustomFormModulesEnum.COMMITTEE_MEMBER),
      Map.entry(SubModuleScopeEnum.LOAN, CustomFormModulesEnum.LOAN)
  );


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<CustomForm> customForms = customFormRepository.findAll();
    customForms.forEach(customForm -> {
      if (customForm.getEntityScope() != null)
        customForm.setParentModule(map.get(customForm.getEntityScope()));
    });
  }


}
